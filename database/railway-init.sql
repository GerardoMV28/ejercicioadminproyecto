-- =============================================================================
-- Inicializacion idempotente de esquema MySQL 8 - Admin Proyectos DevOps
-- =============================================================================

CREATE TABLE IF NOT EXISTS `usuario` (
  `id_usuario` INT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(100) DEFAULT NULL,
  `correo_electronico` VARCHAR(100) DEFAULT NULL,
  `contrasena` VARCHAR(100) DEFAULT NULL,
  `rol` VARCHAR(100) DEFAULT NULL,
  `imagen_usuario` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `proyectos` (
  `id_proyecto` INT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(100) DEFAULT NULL,
  `descripcion` VARCHAR(255) DEFAULT NULL,
  `fecha_inicio` DATE DEFAULT NULL,
  `fecha_finalizacion` DATE DEFAULT NULL,
  `estado_proyecto` VARCHAR(100) DEFAULT NULL,
  `fondo` VARCHAR(100) DEFAULT NULL,
  PRIMARY KEY (`id_proyecto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `tareas` (
  `id_tarea` INT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(100) DEFAULT NULL,
  `descripcion` VARCHAR(255) DEFAULT NULL,
  `fecha_vencimiento` DATE DEFAULT NULL,
  `estado` VARCHAR(255) DEFAULT NULL,
  `lista` VARCHAR(255) DEFAULT NULL,
  `id_proyecto` INT DEFAULT NULL,
  PRIMARY KEY (`id_tarea`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `comentarios` (
  `id_comentario` INT NOT NULL AUTO_INCREMENT,
  `texto_comentario` VARCHAR(250) DEFAULT NULL,
  `fecha_hora` DATETIME DEFAULT NULL,
  `id_usuario` VARCHAR(100) DEFAULT NULL,
  `id_tarea` INT DEFAULT NULL,
  PRIMARY KEY (`id_comentario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `asignaciones` (
  `id_asignacion` INT NOT NULL AUTO_INCREMENT,
  `id_usuario` INT DEFAULT NULL,
  `id_tarea` INT DEFAULT NULL,
  `fecha_asignacion` DATE DEFAULT NULL,
  PRIMARY KEY (`id_asignacion`),
  KEY `asignaciones_usuario_FK` (`id_usuario`),
  KEY `asignaciones_tareas_FK` (`id_tarea`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de secuencia requerida por Hibernate 5 (@GeneratedValue AUTO) en MySQL 8
CREATE TABLE IF NOT EXISTS `hibernate_sequence` (
  `next_val` BIGINT DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `hibernate_sequence` (`next_val`)
SELECT 300 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `hibernate_sequence`);

-- Datos iniciales de demostracion academica (idempotentes)
INSERT IGNORE INTO `usuario` (`id_usuario`, `nombre`, `correo_electronico`, `contrasena`, `rol`, `imagen_usuario`)
VALUES
  (1, 'Usuario Demo DevOps', 'demo@adminproyectos.edu.mx', 'demo2026', 'Administrador', '#3B82F6'),
  (2, 'Ana Paola Ramirez', 'ana22533@cbtis75.edu.mx', '0722', 'Estudiante', '#70FAB7');

INSERT IGNORE INTO `proyectos` (`id_proyecto`, `nombre`, `descripcion`, `fecha_inicio`, `fecha_finalizacion`, `estado_proyecto`, `fondo`)
VALUES
  (197, 'Circuito DevOps Cloud', 'Implementacion integral de CI/CD, IaC, observabilidad y rendimiento.', '2026-11-01', '2026-12-07', 'En proceso', '/Images/animacion1.gif');

INSERT IGNORE INTO `tareas` (`id_tarea`, `nombre`, `descripcion`, `fecha_vencimiento`, `estado`, `lista`, `id_proyecto`)
VALUES
  (199, 'Configurar Terraform y Railway', 'Aprovisionar infraestructura cloud y monitoreo Prometheus.', '2026-12-04', 'success', 'terminado', 197);

INSERT IGNORE INTO `comentarios` (`id_comentario`, `texto_comentario`, `fecha_hora`, `id_usuario`, `id_tarea`)
VALUES
  (201, 'Pipeline CI/CD y cobertura JaCoCo validados al 100%.', '2026-12-04 12:00:00', 'Usuario Demo DevOps', 199);

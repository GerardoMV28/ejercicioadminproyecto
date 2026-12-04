package com.mx.cbtis.gestor.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.mx.cbtis.gestor.modelo.Proyectos;
import com.mx.cbtis.gestor.modelo.Tareas;
import com.mx.cbtis.gestor.modelo.Usuario;

@DataJpaTest
public class DatabaseOperationsTest {

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private ProtectosRepository proyectosRepository;

	@Autowired
	private TareasRepository tareasRepository;

	@Test
	@DisplayName("P-01: BD - INSERT / CREATE: Almacenar usuario correctamente")
	void testInsertUsuario() {
		Usuario nuevo = new Usuario(null, "Roberto Gómez", "roberto@cbtis.edu.mx", "pass999", "Docente", "#112233");
		Usuario guardado = usuarioRepository.save(nuevo);

		assertNotNull(guardado.getId_usuario(), "El ID debe ser generado automáticamente");
		assertEquals("Roberto Gómez", guardado.getNombre());
		assertEquals("roberto@cbtis.edu.mx", guardado.getCorreo_electronico());
	}

	@Test
	@DisplayName("P-02: BD - SELECT / READ: Recuperar usuario por ID existente")
	void testSelectUsuarioPorId() {
		Usuario nuevo = new Usuario(null, "Diana Torres", "diana@cbtis.edu.mx", "secret1", "Estudiante", "#445566");
		Usuario guardado = usuarioRepository.save(nuevo);

		Optional<Usuario> recuperado = usuarioRepository.findById(guardado.getId_usuario());
		assertTrue(recuperado.isPresent());
		assertEquals("Diana Torres", recuperado.get().getNombre());
	}

	@Test
	@DisplayName("P-03: BD - UPDATE: Modificar datos de un proyecto")
	void testUpdateProyecto() {
		Proyectos proyecto = new Proyectos(null, "Gestor v1", "Inicial", "2026-01-01", "2026-03-01", "Planeación", "img.png");
		Proyectos guardado = proyectosRepository.save(proyecto);

		guardado.setEstado_proyecto("Completado");
		guardado.setDescripcion("Versión final entregada");
		Proyectos actualizado = proyectosRepository.save(guardado);

		assertEquals("Completado", actualizado.getEstado_proyecto());
		assertEquals("Versión final entregada", actualizado.getDescripcion());
	}

	@Test
	@DisplayName("P-04: BD - DELETE: Eliminar un registro y comprobar ausencia")
	void testDeleteUsuario() {
		Usuario temporal = new Usuario(null, "Temporal", "temp@test.com", "000", "Invitado", "#000000");
		Usuario guardado = usuarioRepository.save(temporal);
		Integer id = guardado.getId_usuario();

		usuarioRepository.delete(guardado);
		Optional<Usuario> resultado = usuarioRepository.findById(id);

		assertFalse(resultado.isPresent(), "El usuario eliminado ya no debe existir en la BD");
	}

	@Test
	@DisplayName("P-05: BD - Custom Query: Filtrar tareas por ID de Proyecto")
	void testCustomQueryTareasPorProyecto() {
		Tareas t1 = new Tareas(null, "Diseño UI", "Figma", "2026-05-01", "TODO", "Activo", 100);
		Tareas t2 = new Tareas(null, "Backend API", "Spring Boot", "2026-05-10", "IN_PROGRESS", "Activo", 100);
		Tareas t3 = new Tareas(null, "Otro Proyecto", "Otra tarea", "2026-05-15", "TODO", "Activo", 200);

		tareasRepository.save(t1);
		tareasRepository.save(t2);
		tareasRepository.save(t3);

		List<Tareas> tareasProyecto100 = tareasRepository.findByIdProyecto(100);
		assertEquals(2, tareasProyecto100.size());
	}
}

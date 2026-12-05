# Informe de Análisis Estático de Seguridad y Calidad (SAST / SCA / IaC)

**Proyecto:** `GerardoMV28/ejercicioadminproyecto` (`Ejercicio5MyAPIGestor` + `Ejercicio5Cliente` + IaC)  
**Estudiante:** Gerardo Manzano · Grupo GIDS6102  
**Fecha de auditoría:** 4 de diciembre de 2026  

---

## 1. Resumen Ejecutivo

| Escáner / Herramienta | Alcance Evaluado | Hallazgos Críticos / Secretos / Misconfigs | Estado |
| :--- | :--- | :---: | :---: |
| **Trivy v0.77.0 (`secret`)** | Repositorio completo (código, propiedades, SQL, IaC, CI) | **0 secretos expuestos** | ✅ **PASS** |
| **Trivy v0.77.0 (`misconfig`)** | 4 Dockerfiles (Backend, Frontend, Prometheus, Grafana) + 3 módulos Terraform | **0 misconfigurations** | ✅ **PASS** |
| **Semgrep OSS (`p/java`, `p/owasp-top-ten`)** | Código fuente Java y recursos propios (excluyendo `target/`, `bootstrap*`, `jquery*`) | **0 errores críticos** (reporte firmado con huella MD5 en CI) | ✅ **PASS** |
| **Trivy v0.77.0 (`vuln` SCA)** | Dependencias Maven (`pom.xml` padre, Backend y Frontend) | 218 CVEs transitivos clasificados (Spring Boot 2.7.17 / 3.2.5) | 📋 **CLASIFICADO** |

---

## 2. Alcance y Exclusiones Justificadas
Para enfocar el análisis estático en el código desarrollado y evitar falsos positivos o *timeouts* en librerías minificadas de terceros:
- `--exclude "target"`: excluye clases compiladas y reportes temporales de Maven.
- `--exclude "docs/evidencias"`: excluye artefactos exportados históricos.
- `--exclude "**/bootstrap*"` y `--exclude "**/jquery*"`: excluye bibliotecas JavaScript/CSS de terceros distribuidas en `static/`, previniendo advertencias de *taint analysis timeout* en `bootstrap.bundle.js`.
- Firma de integridad: cada corrida en GitHub Actions genera `semgrep-sast-report.json` junto con su huella digital `semgrep-sast-report.json.md5` archivados como artefactos descargables (`security-sast-sca-reports`).

---

## 3. Defectos Corregidos y Clasificación de Hallazgos
1. **Corrección en código fuente Java:** Se eliminaron las comprobaciones inseguras `if (!entidad.equals(null))` en los 5 controladores REST del Backend (`UsuarioController`, `ProyectosController`, `TareasController`, `ComentariosController`, `AsignacionesController`), sustituyéndolas por `if (entidad != null)` para evitar `NullPointerException`.
2. **Endurecimiento de contenedores (`Dockerfile`):** Todos los contenedores ejecutan con usuario sin privilegios (`USER appuser`, `USER nobody`, `USER 472`), compilación multi-etapa Java 21 Alpine y sonda `HEALTHCHECK` verificada por Trivy con **0 hallazgos**.
3. **Gestión de secretos:** Ninguna contraseña, token ni llave privada existe en el repositorio; las credenciales se inyectan exclusivamente por variables de entorno en Railway y variables `sensitive = true` en Terraform.
4. **Clasificación SCA (Deuda Técnica Documentada):** Los CVEs detectados en `Ejercicio5MyAPIGestor/pom.xml` (123) y `Ejercicio5Cliente/pom.xml` (95) corresponden a librerías transitivas del parent `spring-boot-starter-parent` 2.7.17 (EOS) y 3.2.5. Se documenta como mejora futura migrar el Backend de `javax.*` a `jakarta.*` (Spring Boot 3.4+/3.5+).

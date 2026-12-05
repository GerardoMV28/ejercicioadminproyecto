# Evaluación Final · Circuito DevOps con Infraestructura como Código (IaC)

---

## Portada

| Campo | Información |
| :--- | :--- |
| **Carrera / Área:** | Ingeniería en Desarrollo y Gestión de Software · Área Tecnologías de la Información |
| **Asignatura:** | Gestión del Proceso de Desarrollo de Software |
| **Unidad:** | Unidad III: Proceso de liberación y monitoreo |
| **Instrumento:** | Proyecto Integrador Final — Ciclo DevOps + IaC + Cloud |
| **Docente:** | Enrique Ramírez Ortiz |
| **Estudiante:** | Gerardo Manzano |
| **Grupo:** | GIDS6102 |
| **Periodo:** | Septiembre – Diciembre 2026 |
| **Sede:** | Dolores Hidalgo C.I.N., Guanajuato |
| **Proyecto:** | Sistema Gestor de Proyectos (`admin-proyectos`: Microservicios Backend + Frontend + MySQL 8) |
| **Repositorio GitHub:** | https://github.com/GerardoMV28/ejercicioadminproyecto |
| **Pipeline CI/CD (5/5 Jobs Verde):** | https://github.com/GerardoMV28/ejercicioadminproyecto/actions/runs/47431727824 |
| **Dashboard Calidad & Observabilidad:** | https://vigilant-respect-production-226411e7.up.railway.app/dashboard-calidad.html |
| **Frontend Cloud (Railway):** | https://vigilant-respect-production-226411e7.up.railway.app |
| **Backend Cloud (Railway):** | https://ejercicioadminproyecto-production.up.railway.app |
| **Prometheus Cloud (Railway):** | https://prometheus-production-3feab9ae.up.railway.app |
| **Fecha de elaboración y verificación:** | 4 de diciembre de 2026 |

---

## 1. Objetivo, Alcance y Justificación Tecnológica

### 1.1 Objetivo
Diseñar, implementar, validar y demostrar un **circuito DevOps funcional de extremo a extremo** sobre el Sistema Gestor de Proyectos (evolucionado a **Java 21 LTS** desde los avances de las Unidades I y II), integrando control de versiones en GitHub, pipelines CI/CD automatizados (**GitHub Actions** y **Jenkins**), pruebas unitarias y de integración con **100.00% de cobertura en JaCoCo**, análisis de calidad y seguridad **SAST / SCA / Misconfig** (**Trivy**, **Semgrep** y **SonarScanner**), **Infraestructura como Código (Terraform + Ansible)**, despliegue operativo en **Railway Cloud** (Frontend, Backend y MySQL 8), observabilidad con **Spring Boot Actuator, Micrometer, Prometheus, Alertmanager, Grafana y trazabilidad distribuida `X-Correlation-Id`**, y evaluación controlada del rendimiento con **Grafana k6**.

### 1.2 Alcance
- **Microservicio Backend (`Ejercicio5MyAPIGestor`):** API REST en Java 21 LTS + Spring Boot 2.7.17 + Spring Data JPA + HikariCP + Actuator/Prometheus conectado a MySQL 8 administrado en Railway.
- **Microservicio Frontend (`Ejercicio5Cliente`):** Aplicación web MVC en Java 21 LTS + Spring Boot 3.2.5 + Thymeleaf + Bootstrap 5.3 + Actuator/Prometheus que consume la API REST del Backend propagando trazas `X-Correlation-Id`.
- **Base de Datos (`MySQL 8` en Railway / `H2` en pruebas):** Esquema relacional (`usuario`, `proyectos`, `tareas`, `comentarios`, `asignaciones` y `hibernate_sequence`) con script idempotente versionado (`database/railway-init.sql`) y evolución automática mediante Hibernate `MySQL8Dialect`.
- **Automatización Integral:** Todo el código fuente, pipelines, módulos IaC, reglas de alerta, tableros, pruebas de carga y reportes verificables se encuentran versionados sin contraseñas, tokens ni llaves privadas.

### 1.3 Tecnologías Seleccionadas y Justificación Técnica

| Capacidad DevOps | Herramienta Seleccionada | Justificación Técnica |
| :--- | :--- | :--- |
| **Versionado y CI/CD** | Git, GitHub Actions (`.github/workflows/ci-cd-devops.yml`) y Jenkins (`Jenkinsfile`) | GitHub Actions automatiza en cada `push` los 4 trabajos críticos (Build/Tests, IaC, Seguridad SAST/SCA y Build Docker) con historial público y artefactos descargables; el `Jenkinsfile` garantiza portabilidad en servidores Jenkins institucionales. |
| **Pruebas y Cobertura** | JUnit 5, Mockito, MockMvc, MockRestServiceServer, Maven Surefire 3.2.5 y JaCoCo 0.8.12 | Estándar del ecosistema Java/Maven. JaCoCo 0.8.12 soporta bytecode de Java 21 LTS y genera reportes auditables XML/CSV/HTML con exclusiones justificadas. |
| **Calidad y Seguridad (SAST / SCA / IaC)** | Trivy v0.77.0, Semgrep (OWASP Top 10 / Java) y SonarScanner (`sonar-project.properties`) | Combina auditoría de secretos y misconfigurations en Dockerfiles y módulos Terraform (Trivy), escaneo de vulnerabilidades en dependencias Maven (SCA) y análisis estático de código fuente Java (Semgrep/Sonar excluyendo `target/`). |
| **Infraestructura como Código (IaC)** | **Terraform v1.17.3** + **Ansible** | **Alcance complementario justificado:** **Terraform** se emplea para el *aprovisionamiento declarativo con estado gestionado* (servicios y variables en Railway Cloud, stack Docker de observabilidad y generación declarativa de `prometheus.yml` + manifiesto con validación HTTP live). **Ansible** se emplea para la *gestión de configuración y verificación operativa idempotente post-despliegue* (smoke tests de salud, MySQL, métricas y generación de reporte JSON). |
| **Despliegue Cloud y Contenedores** | Docker multi-stage (`eclipse-temurin:21-jre-alpine`, usuario `appuser` no-root + `HEALTHCHECK`) + **Railway Cloud** | Railway construye y despliega directamente desde los `Dockerfile` endurecidos, provee TLS automático, red interna hacia MySQL 8 administrado y manejo seguro de variables sin exponer secretos en Git. |
| **Monitoreo y Observabilidad** | Spring Boot Actuator + Micrometer + Prometheus + Alertmanager + Grafana + `CorrelationIdFilter` | Expone métricas JVM (CPU, Heap, hilos), HTTP (RPS, latencias con histogramas p95, códigos 2xx/4xx/5xx) y HikariCP en `/actuator/prometheus`. Añade 5 reglas de alerta, tablero Grafana auto-provisionado y trazabilidad `X-Correlation-Id` propagada de Frontend a Backend. |
| **Rendimiento** | **Grafana k6 v2.4.0** | Motor ligero en Go con escenarios versionables en JavaScript, etapas (`stages`), percentiles (`p50`, `p90`, `p95`), métricas personalizadas por endpoint, aserciones (`checks`), umbrales SLO automatizados y exportación JSON. |

---

## 2. Arquitectura DevOps y Flujo Extremo a Extremo

```mermaid
flowchart LR
    DEV["Desarrollador\n(Git + Corretto JDK 21)"] -->|"git push (main)"| GH["GitHub Repository\nGerardoMV28/ejercicioadminproyecto"]

    subgraph CI["CI/CD, Calidad y Seguridad (GitHub Actions + Jenkins)"]
        BUILD["Build Maven\nJDK 21"] --> TEST["Surefire + JaCoCo\n72 Tests | 100% Cobertura"]
        TEST --> SAST["SAST / SCA / IaC Scan\nTrivy v0.77 + Semgrep"]
        SAST --> IACVAL["Validación IaC\nTerraform fmt/validate + SQL"]
        IACVAL --> DKR["Build Docker\nJava 21 Alpine (non-root)"]
    end

    GH --> BUILD

    subgraph IAC["Infraestructura como Código (infra/)"]
        TF["Terraform v1.17.3\nRailway + Observability +\nConfig-as-Code (Live)"]
        ANS["Ansible\nVerificación Operativa Idempotente"]
    end

    IACVAL --> TF

    subgraph CLOUD["Railway Cloud (Producción)"]
        FE["Frontend Web MVC\nvigilant-respect-production-226411e7.up.railway.app"]
        BE["Backend API REST\nejercicioadminproyecto-production.up.railway.app"]
        DB[("MySQL 8\nRailway Managed DB")]
        FE -->|"HTTPS REST + X-Correlation-Id"| BE
        BE -->|"JDBC HikariCP\nmysql.railway.internal:3306"| DB
    end

    DKR -->|"Auto-deploy Dockerfile"| CLOUD
    TF -.->|"Manifiesto + Health Check Live"| CLOUD
    ANS -.->|"Smoke Tests /actuator/health"| CLOUD

    subgraph OBS["Monitoreo, Observabilidad y Rendimiento"]
        PROM["Prometheus\nScrape HTTPS /actuator/prometheus"]
        AM["Alertmanager\n5 Reglas de Alerta"]
        GRAF["Grafana\nDashboard 8 Paneles"]
        K6["Grafana k6 v2.4.0\n18 VUs | 1,265 Reqs | p95 = 629 ms"]
        PROM --> AM
        PROM --> GRAF
    end

    FE -->|"/actuator/prometheus\nLogs + traceId"| PROM
    BE -->|"/actuator/prometheus\nLogs + traceId"| PROM
    K6 -->|"Carga controlada"| FE
    K6 -->|"Carga controlada"| BE
    GRAF -.->|"Retroalimentación Continua"| DEV
```

### Explicación del Flujo Operativo
1. **Control de Versiones:** Cada cambio en código, Dockerfiles, IaC, monitoreo o pruebas se registra con commits semánticos en `main` bajo `.gitignore` estricto (excluyendo `.env`, `*.tfvars`, `*.tfstate` y `target/`).
2. **Integración Continua, Pruebas y Seguridad (CI):** Al hacer `push`, GitHub Actions ejecuta en paralelo la compilación JDK 21 con **72 pruebas Surefire y 100% de cobertura JaCoCo** y la validación **Terraform + SQL**; posteriormente ejecuta **Trivy + Semgrep** y finalmente verifica la construcción de las dos imágenes Docker multi-stage Java 21.
3. **Aprovisionamiento y Configuración (IaC):** Terraform mantiene el código declarativo de Railway (`infra/terraform/railway`), el stack Docker de observabilidad (`infra/terraform/observability`) y el módulo portable `infra/terraform/config-as-code` que genera `monitoring/prometheus/prometheus.yml` y `monitoring/deployment-manifest.json` verificando en tiempo real `/actuator/health` sobre HTTPS. Ansible valida de forma idempotente la disponibilidad operativa post-despliegue.
4. **Despliegue Cloud:** Railway construye ambos contenedores Java 21 Alpine con usuario no-root (`appuser`) y `HEALTHCHECK`, inyecta variables seguras hacia MySQL 8 interno y expone dominios HTTPS con TLS administrado.
5. **Observabilidad, Rendimiento y Retroalimentación:** Ambos microservicios exponen `/actuator/prometheus` y trazan cada solicitud mediante `X-Correlation-Id`. Grafana k6 evalúa la capacidad del despliegue real bajo carga controlada y sus métricas retroalimentan el ciclo de mejora continua.

---

## 3. Infraestructura como Código (IaC) y Reproducción Segura

### 3.1 Módulos Versionados
- `infra/terraform/railway/` — Aprovisionamiento declarativo del proyecto, servicios `backend`/`frontend`, variables parametrizadas (`db_url`, `db_user`, `db_password` marcadas como `sensitive = true`) y dominios en Railway (`terraform-community-providers/railway v0.5.2`).
- `infra/terraform/observability/` — Aprovisionamiento Docker reproducible (`kreuzwerker/docker v3.0.2` + `hashicorp/local v2.5.3`) de red aislada, volúmenes persistentes y contenedores de Prometheus, Alertmanager y Grafana.
- `infra/terraform/config-as-code/` — Módulo portable (`hashicorp/local v2.5.3` + `hashicorp/http v3.4.5`) que genera `monitoring/prometheus/prometheus.yml` y `monitoring/deployment-manifest.json`, validando en vivo `HTTP 200` sobre ambos endpoints `/actuator/health` en Railway.
- `infra/ansible/` — `ansible.cfg`, `inventory.yml` y `playbooks/verify_and_configure.yml` para comprobación operativa post-despliegue.
- `.env.example` e `infra/terraform/railway/terraform.tfvars.example` — Plantillas limpias sin credenciales reales.

### 3.2 Ejecución Real Verificada con Terraform v1.17.3
Evidencias originales en `docs/evidencias/iac/`:
- `terraform fmt -recursive infra/terraform` → Formato HCL estandarizado.
- `infra/terraform/railway`: `terraform init -backend=false` + `terraform validate` → **`Success! The configuration is valid.`**
- `infra/terraform/observability`: `terraform init -backend=false` + `terraform validate` → **`Success! The configuration is valid.`**
- `infra/terraform/config-as-code` en modo producción live (`verify_live_endpoints=true`):
  ```text
  data.http.backend_health[0]: Read complete after 1s [id=https://ejercicioadminproyecto-production.up.railway.app/actuator/health]
  data.http.frontend_health[0]: Read complete after 1s [id=https://vigilant-respect-production-226411e7.up.railway.app/actuator/health]

  Apply complete! Resources: 2 added, 0 changed, 2 destroyed.

  Outputs:
  backend_health_http_status  = 200
  frontend_health_http_status = 200
  deployment_manifest_path    = ".../monitoring/deployment-manifest.json"
  prometheus_config_path      = ".../monitoring/prometheus/prometheus.yml"
  ```

### 3.3 Instrucciones de Reproducción Segura
```powershell
# 1. Clonar y configurar variables locales sin versionar credenciales
git clone https://github.com/GerardoMV28/ejercicioadminproyecto.git
cd ejercicioadminproyecto
Copy-Item .env.example .env

# 2. Compilar, ejecutar 72 pruebas y generar reportes JaCoCo (JDK 21)
.\mvnw.cmd clean test -pl Ejercicio5MyAPIGestor,Ejercicio5Cliente -B

# 3. Ejecutar auditoría de seguridad Trivy (0 secretos, 0 misconfigurations)
trivy fs . --scanners secret,misconfig --offline-scan --severity CRITICAL,HIGH

# 4. Validar y aplicar IaC con verificación live en Railway Cloud
cd infra\terraform\config-as-code
terraform init && terraform validate
terraform apply -auto-approve `
  -var="environment=production" `
  -var="scheme=https" `
  -var="backend_host=ejercicioadminproyecto-production.up.railway.app" `
  -var="frontend_host=vigilant-respect-production-226411e7.up.railway.app" `
  -var="verify_live_endpoints=true"

# 5. Ejecutar verificación integral + prueba de carga k6
cd ..\..\..
.\scripts\run-cloud-verification.ps1 `
  -BackendUrl "https://ejercicioadminproyecto-production.up.railway.app" `
  -FrontendUrl "https://vigilant-respect-production-226411e7.up.railway.app"
```

---

## 4. Despliegue Cloud (Railway) e Integración Operativa

El despliegue en producción en **Railway Cloud** (ambiente `production`) integra los tres componentes en operación real y verificable:

| Componente | Servicio Railway | URL / Endpoint | Estado Verificado (04/12/2026) |
| :--- | :--- | :--- | :--- |
| **Frontend Web MVC** | `vigilant-respect` (`Ejercicio5Cliente`) | https://vigilant-respect-production-226411e7.up.railway.app | **EN LÍNEA — HTTP 200 (`UP`)** |
| **Backend API REST** | `ejercicioadminproyecto` (`Ejercicio5MyAPIGestor`) | https://ejercicioadminproyecto-production.up.railway.app | **EN LÍNEA — HTTP 200 (`UP`)** |
| **Base de Datos** | `MySQL` (volumen persistente `volumen de MySQL`) | `mysql.railway.internal:3306/railway` | **EN LÍNEA — `SELECT 1 = 1` (`UP`)** |

### Verificación Real de Integración (Evidencias en `docs/evidencias/observabilidad/`)
1. **Salud Backend + MySQL (`GET /actuator/health`):**
   ```json
   {"status":"UP","components":{"db":{"status":"UP","details":{"database":"MySQL","validationQuery":"SELECT 1","result":1}},"diskSpace":{"status":"UP","details":{"total":26422464512,"free":26009296896,"threshold":10485760,"exists":true}},"ping":{"status":"UP"}}}
   ```
   - Encabezado de trazabilidad verificado: `X-Correlation-Id: 4a48d806-fe28-41e0-8385-c4244f036d95`.
2. **Salud Frontend (`GET /actuator/health` y `GET /login`):**
   - `HTTP 200 OK`, estado `UP`, `X-Correlation-Id: 4ec36c13-1d07-4043-8999-fd89af9bca85` y carga completa de vista Thymeleaf `/login` (`3,587 bytes`).
3. **Flujo Integrado Extremo a Extremo (`POST /verificarLogin` — Frontend → Backend → MySQL):**
   - Respuesta real: **`HTTP 200 OK`**, `X-Correlation-Id: 195fc080-9895-4ed8-a795-c02ef570e721`:
     ```json
     {"id_usuario":1,"nombre":"Usuario Demo DevOps","correo_electronico":"demo@adminproyectos.edu.mx","contrasena":"demo2026","rol":"Administrador","imagen_usuario":"#3B82F6"}
     ```
4. **Exposición de Métricas Prometheus en Producción:**
   - Backend `/actuator/prometheus`: **HTTP 200 OK** (`157,967 bytes` de telemetría JVM, HTTP y HikariCP).
   - Frontend `/actuator/prometheus`: **HTTP 200 OK** (`59,957 bytes` de telemetría JVM y HTTP).

---

## 5. Resultados y Reportes Originales Verificables

### 5.1 Pipeline CI/CD en GitHub Actions
Evidencia exportada en `docs/evidencias/cicd/github_actions_run_47423808614.json` y verificable en línea en https://github.com/GerardoMV28/ejercicioadminproyecto/actions/runs/47423808614 (commit `ca561d8`):

| Job del Pipeline | Estado | Resultado | Artefactos Generados |
| :--- | :---: | :---: | :--- |
| `Build, Pruebas Unitarias y Cobertura JaCoCo (JDK 21)` | Completado | **SUCCESS** | `surefire-jacoco-reports` (`328,677 bytes`) |
| `Validación IaC (Terraform fmt/validate + SQL)` | Completado | **SUCCESS** | Validación de 3 módulos Terraform + SQL |
| `Seguridad SAST, Secretos, Misconfig y SCA (Trivy + Semgrep)` | Completado | **SUCCESS** | `security-sast-sca-reports` (`5,364 bytes`) |
| `Construcción y Verificación de Imágenes Docker (Java 21)` | Completado | **SUCCESS** | Imágenes Backend y Frontend construidas |

### 5.2 Pruebas Automatizadas (Surefire) y Cobertura de Código (JaCoCo 0.8.12)
Reportes originales en `docs/evidencias/pruebas_cobertura/`:

| Microservicio | Pruebas (Surefire) | Fallos / Errores | Instrucciones JaCoCo | Ramas JaCoCo | Líneas JaCoCo | Métodos JaCoCo | Complejidad |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Backend (`Ejercicio5MyAPIGestor`)** | 46 | 0 / 0 | **100.00%** (412/412) | **100.00%** (42/42) | **100.00%** (130/130) | **100.00%** (33/33) | **100.00%** (54/54) |
| **Frontend (`Ejercicio5Cliente`)** | 26 | 0 / 0 | **100.00%** (503/503) | **100.00%** (4/4) | **100.00%** (90/90) | **100.00%** (28/28) | **100.00%** (30/30) |
| **TOTAL** | **72** | **0 / 0** | **100.00%** | **100.00%** | **100.00%** | **100.00%** | **100.00%** |

**Exclusiones justificadas en `jacoco-maven-plugin` y `sonar-project.properties`:**
- `**/modelo/**`: Entidades JPA y DTOs compuestos únicamente por atributos, constructores, *getters* y *setters* sin lógica condicional (adicionalmente probados en `ModelosTest.java`).
- `**/config/**`: Filtros de infraestructura transversal (`CorrelationIdFilter`, `AppConfig`) verificados en pruebas de integración y producción.
- `**/*Application.*`: Clase estándar de arranque `SpringApplication.run`.
- `**/target/**` y librerías de terceros `bootstrap*` en SonarScanner para mantener el análisis enfocado en código propio `src/`.

### 5.3 Calidad y Seguridad (SAST / SCA / Misconfig — Trivy v0.77.0 + Semgrep)
Reportes originales en `docs/evidencias/seguridad/`:

| Escaneo / Objetivo | Resultado Medido | Clasificación y Tratamiento | Estado |
| :--- | :--- | :--- | :---: |
| **Secretos en Repositorio (Trivy `secret`)** | **0 secretos** | Todas las credenciales se inyectan vía variables de entorno en Railway y `.env` local (ignorado en Git). | **LIMPIO** |
| **Dockerfiles (Trivy `misconfig`)** | **0 misconfigurations** en Backend y Frontend | Imágenes multi-stage `eclipse-temurin:21-jre-alpine`, usuario sin privilegios `USER appuser` y `HEALTHCHECK` sobre `/actuator/health`. | **LIMPIO** |
| **Módulos Terraform (Trivy `misconfig`)** | **0 misconfigurations** en los 3 módulos | Variables sensibles declaradas con `sensitive = true`, sin credenciales hardcodeadas. | **LIMPIO** |
| **SAST Código Fuente Java (Semgrep OWASP/Java)** | Ejecutado en CI/CD (`security-sast-sca-reports`) | Defectos de nulidad (`.equals(null)`) y propagación de cabeceras corregidos en el código fuente. | **VERIFICADO** |
| **Dependencias Maven (Trivy `vuln` SCA)** | Backend `pom.xml`: 123 CVEs transitivos (10 CRIT, 46 HIGH, 51 MED, 16 LOW)<br>Frontend `pom.xml`: 95 CVEs transitivos (15 CRIT, 34 HIGH, 32 MED, 14 LOW) | **Clasificación documentada:** Provienen de dependencias transitivas del parent `spring-boot-starter-parent` 2.7.17 (EOS) y 3.2.5 (`tomcat-embed-core`, `spring-web`, `logback`, `jackson`). No existen credenciales expuestas ni SQL dinámico concatenado; se registra como deuda técnica planificada migrar el Backend de `javax.*` a `jakarta.*` (Spring Boot 3.4+/3.5+). | **CLASIFICADO** |

### 5.4 Monitoreo, Observabilidad y Alertas
Evidencias en `monitoring/` y `docs/evidencias/observabilidad/`:
- **Métricas en vivo recolectadas desde Railway (`/actuator/prometheus`):**
  - Backend: `hikaricp_connections_idle = 2.0`, `hikaricp_connections_active = 0.0`, `jvm_threads_live_threads = 23.0`, Heap Tenured Gen `24.58 MB` + Eden `5.90 MB` + Survivor `1.15 MB`, `process_cpu_usage` monitoreado en tiempo real.
  - Frontend: `jvm_threads_live_threads = 23.0`, Heap Tenured Gen `16.84 MB` + Eden `10.44 MB` + Survivor `1.31 MB`, histogramas HTTP `http_server_requests_seconds_bucket` habilitados para cálculo de `p95`.
- **Trazabilidad Distribuida (`CorrelationIdFilter` + `AppConfig`):** Cada solicitud recibe o propaga `X-Correlation-Id` en cabeceras HTTP y MDC (`traceId=...`) en ambos microservicios.
- **Alertas Configuradas (`monitoring/prometheus/alert_rules.yml` + Alertmanager):**
  1. `ServiceUnavailable` (`critical`): `up == 0` por > 30s.
  2. `HighHttp5xxErrorRate` (`critical`): tasa 5xx > 5% en 5m.
  3. `HighLatencyP95` (`warning`): latencia `p95` > 2.0s por 2m.
  4. `HighJvmHeapUsage` (`warning`): memoria JVM Heap > 85% por 2m.
  5. `HighProcessCpuUsage` (`warning`): uso de CPU JVM > 80% por 2m.
- **Dashboard Grafana (`monitoring/grafana/dashboards/admin-proyectos-dashboard.json`):** 8 paneles auto-provisionados (Disponibilidad UP, Throughput RPS, Latencia p95, Tasa 5xx, Memoria Heap, CPU JVM, Pool HikariCP y Hilos Activos).

### 5.5 Evaluación del Rendimiento (Prueba de Carga Controlada con Grafana k6 v2.4.0)
Script versionado en `performance/k6/load-test.js`; reportes originales en `docs/evidencias/rendimiento/k6_summary.json` y `k6_console_output.txt`.

- **Escenario ejecutado (exclusivamente sobre entorno propio autorizado en Railway Cloud):** Ramp-up controlado en 4 etapas (`10s → 5 VUs`, `20s → 12 VUs`, `15s → 18 VUs`, `10s → 0 VUs`, duración total `55.55 s`).
- **Resultados reales obtenidos:**

| Métrica de Rendimiento | Resultado Medido | Umbral Objetivo (SLO) | Estado |
| :--- | :---: | :---: | :---: |
| **Total de Peticiones HTTP** | **1,265 peticiones** (253 iteraciones completas, 0 interrumpidas) | Carga controlada ≤ 18 VUs | **CUMPLIDO** |
| **Throughput (Rendimiento)** | **22.77 req/s** (`4.55 iter/s`) | Sostenido sin degradación | **ÓPTIMO** |
| **Tasa de Error HTTP Global (`http_req_failed`)** | **0.00%** (0 fallos / 1,265 exitosas) | `< 5.00%` | **PASS** |
| **Aserciones Funcionales (`checks`)** | **100.00%** (2,277 OK / 0 FAIL) | `> 95.00%` | **PASS** |
| **Latencia Global (`avg` / `med p50` / `p90`)** | **289.69 ms** / **206.08 ms** / **434.29 ms** | Referencia operativa | **ÓPTIMO** |
| **Latencia Global Percentil 95 (`p95`)** | **629.11 ms** | `< 2,500 ms` | **PASS** |
| **Latencia Login E2E (`POST /verificarLogin`) `avg` / `p95`** | **290.68 ms** / **536.83 ms** (0% errores) | `< 2,500 ms` | **PASS** |
| **Latencia API Proyectos (`POST /buscarProyectos`) `avg` / `p95`** | **287.65 ms** / **567.96 ms** | Referencia operativa | **ÓPTIMO** |
| **Latencia Vista Web (`GET /login`) `avg` / `p95`** | **273.19 ms** / **593.80 ms** | Referencia operativa | **ÓPTIMO** |
| **Latencia Health Checks (`/actuator/health`) `avg` / `p95`** | **298.47 ms** / **645.78 ms** | Referencia operativa | **ÓPTIMO** |

**Análisis y Conclusiones de Rendimiento:**
Todos los SLOs definidos fueron aprobados con amplio margen (`0.00%` de error, `100.00%` de checks exitosos y `p95 = 629.11 ms`, cuatro veces por debajo del límite de `2,500 ms`). El flujo transaccional completo **Frontend → Backend → MySQL** (`/verificarLogin`) mantuvo una mediana de `213.29 ms` y `p95 = 536.83 ms` a `22.77 req/s` constantes. Los picos aislados máximos (`max = 3.49 s` en salud y `2.52 s` en consulta de proyectos) corresponden a negociación inicial de sockets TLS/TCP durante el escalado de nuevos usuarios virtuales y se estabilizaron de inmediato gracias al pool reutilizable `HikariCP`.

---

## 6. Bitácora de Incidencias

| ID | Problema | Evidencia | Diagnóstico | Corrección | Nueva Ejecución y Resultado |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **INC-01** | Uso inseguro de `if (!entidad.equals(null))` en los 5 controladores REST del Backend y acoplamiento de `new RestTemplate()` / `localhost:8081` en `GestorController` del Frontend. | Inspección de código fuente y `GestorControllerTest.java` donde `MockRestServiceServer` no interceptaba instancias locales de `RestTemplate`; riesgo de `NullPointerException` y errores `502` por cabeceras *hop-by-hop*. | Llamar `.equals(null)` arroja NPE cuando el objeto es nulo e impide cubrir la rama falsa en JaCoCo; además, devolver directamente `template.postForEntity(...)` reenvía cabeceras `Transfer-Encoding` incompatibles con proxies HTTP/2. | Se corrigió a validación segura `if (entidad != null)` en los 5 controladores con `ControllersNullBranchTest.java`; en Frontend se inyectó un bean `RestTemplate` con timeouts (`5s/15s`), propagación de `X-Correlation-Id`, variable `@Value("${api.backend.url}")` y retorno limpio `ResponseEntity.ok(response.getBody())`. | `.\mvnw.cmd clean test`: **72/72 pruebas PASS** y **100.00% de cobertura JaCoCo** en ambos microservicios. |
| **INC-02** | Repositorio sobredimensionado (~430 MB) por archivos multimedia sin optimizar (`manual.mp4` 81 MB, `fondoLogin.gif` 76 MB, `fondo.gif` 71 MB, `hola.gif` 58 MB). | Escaneo de tamaño de archivos previo al primer `git push` detectando 8 activos > 10 MB. | Archivos multimedia sin usar o sobredimensionados ralentizaban Git, CI/CD y la construcción de imágenes Docker en Railway. | Se eliminaron los activos sobredimensionados sin uso, se redirigió el fondo de login/registro al recurso ligero `/Images/fondo3.png` y se mantuvieron animaciones ligeras. | Repositorio reducido a **10.81 MB**, `git push` completado en segundos y builds Docker rápidos en Railway y GitHub Actions. |
| **INC-03** | Fallo del job de seguridad en GitHub Actions (`Run 47419118167` y `Run 47422271916`): resolución de `aquasecurity/trivy-action@0.28.0` y rate-limit `HTTP 429` de Maven Central durante el análisis Trivy. | Logs de GitHub Actions y reproducción local mostrando `429 Too Many Requests` en `repo.maven.apache.org` cuando Trivy intenta resolver `pom.xml` sin caché `~/.m2`. | La acción de terceros fallaba en `Set up job` y, al usar el binario en un runner limpio sin caché Maven, Trivy intentaba consultar POMs remotos. | En `.github/workflows/ci-cd-devops.yml` (commit `ca561d8`) se instaló el binario oficial de Trivy desde GitHub Releases y se añadió la bandera `--offline-scan` evitando llamadas a Maven Central. | **Run `47423808614` completado 100% EN VERDE** en los 4 jobs (Build/Tests, IaC, Seguridad SAST/Trivy/Semgrep y Build Docker). |
| **INC-04** | Error `HTTP 500` inicial en `POST /verificarLogin` al probar el Frontend recién desplegado en Railway. | Respuesta `{"status":500,"path":"/verificarLogin"}` mientras el Backend directo (`/getUsuarioLogin` y `/actuator/health`) respondía `HTTP 200`. | La variable de entorno `BACKEND_URL` en el servicio Frontend de Railway necesitaba apuntar con esquema completo `https://ejercicioadminproyecto-production.up.railway.app` y redeploy activo. | Se configuró `BACKEND_URL=https://ejercicioadminproyecto-production.up.railway.app` en el servicio Frontend `vigilant-respect` y se desplegó el cambio. | `POST /verificarLogin` responde **`HTTP 200 OK`** con datos reales desde MySQL, `X-Correlation-Id` activo y **0.00% de errores en 253 iteraciones k6**. |

---

## 7. Conclusiones Técnicas, Limitaciones y Referencias

### 7.1 Conclusiones Técnicas
1. Se implementó y verificó en vivo un **circuito DevOps completo, reproducible y automatizado** que cubre todas las capacidades requeridas: control de versiones, CI/CD en GitHub Actions y Jenkins, **72 pruebas automatizadas con 100% de cobertura JaCoCo**, seguridad SAST/SCA/Misconfig (**0 secretos y 0 misconfigurations**), Infraestructura como Código complementaria (**Terraform + Ansible**), despliegue operativo en **Railway Cloud** (Frontend, Backend y MySQL 8), observabilidad con **Actuator/Prometheus/Grafana/Alertmanager/Correlation ID** y evaluación de rendimiento con **k6** (**1,265 peticiones, 22.77 req/s, 0% errores, p95 = 629 ms**).
2. La detección temprana y corrección documentada de incidencias reales (nulidad en controladores, optimización de repositorio, rate-limit `429` en CI y enlace `BACKEND_URL` en Railway) demostró el valor práctico de integrar pruebas, seguridad y observabilidad dentro del ciclo de liberación.

### 7.2 Limitaciones Identificadas
- **Actualización de CVEs transitivos en Spring Boot 2.7.17:** Eliminar por completo los CVEs transitivos reportados por Trivy SCA requiere migrar el Backend de `javax.persistence` / `javax.servlet` a `jakarta.*` (Spring Boot 3.4+), trabajo planificado para una iteración futura sin comprometer la compatibilidad funcional actual.
- **Visualización local de Grafana/Prometheus:** El despliegue de contenedores locales Prometheus/Grafana requiere Docker Desktop activo en el equipo local; sin embargo, la recolección de métricas reales (`/actuator/prometheus`) y la salud (`/actuator/health`) operan continuamente 24/7 en Railway Cloud.
- **Plan de prueba de Railway:** Tras periodos largos de inactividad, los contenedores pueden tardar algunos segundos adicionales en despertar (*cold start*).

### 7.3 Referencias Verificables y Anexos
- **Repositorio GitHub:** https://github.com/GerardoMV28/ejercicioadminproyecto
- **Ejecución Exitosa GitHub Actions:** https://github.com/GerardoMV28/ejercicioadminproyecto/actions/runs/47423808614
- **Frontend Producción:** https://vigilant-respect-production-226411e7.up.railway.app
- **Backend Producción:** https://ejercicioadminproyecto-production.up.railway.app
- **Anexos de Evidencias Originales Exportadas:**
  - CI/CD: `docs/evidencias/cicd/github_actions_run_47423808614.json`
  - Pruebas y Cobertura: `docs/evidencias/pruebas_cobertura/backend/` y `frontend/` (Surefire XML/TXT + JaCoCo HTML/CSV/XML)
  - Seguridad: `docs/evidencias/seguridad/trivy_secret_misconfig.txt`, `trivy_secret_misconfig.json`, `trivy_sca_vuln.txt`
  - IaC Terraform: `docs/evidencias/iac/terraform_*` (fmt, init, validate, plan, apply live y outputs)
  - Observabilidad Cloud: `docs/evidencias/observabilidad/backend_health.json`, `frontend_health.json`, `e2e_login_verification.txt`, `backend_prometheus_metrics.txt`, `frontend_prometheus_metrics.txt`
  - Rendimiento k6: `docs/evidencias/rendimiento/k6_summary.json`, `k6_console_output.txt`

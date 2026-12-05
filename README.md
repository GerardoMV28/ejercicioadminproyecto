# Admin Proyectos · Circuito DevOps Integral con IaC, Observabilidad y Cloud

![CI/CD](https://github.com/GerardoMV28/ejercicioadminproyecto/actions/workflows/ci-cd-devops.yml/badge.svg)
![Quality Gate](https://img.shields.io/badge/Quality_Gate-PASSED-brightgreen)
![JaCoCo Coverage](https://img.shields.io/badge/JaCoCo_Coverage-100%25-brightgreen)
![Tests](https://img.shields.io/badge/Tests-72%2F72_PASS-brightgreen)
![Trivy Security](https://img.shields.io/badge/Trivy_Secrets_%26_IaC-0_Findings-brightgreen)

**Estudiante:** Gerardo Manzano | **Grupo:** GIDS6102 | **Periodo:** Septiembre – Diciembre 2026  
**Asignatura:** Gestión del Proceso de Desarrollo de Software · Unidad III (Proceso de liberación y monitoreo)  
**Repositorio GitHub:** https://github.com/GerardoMV28/ejercicioadminproyecto  
**Pipeline CI/CD (en verde):** https://github.com/GerardoMV28/ejercicioadminproyecto/actions  

### Entorno Cloud en Producción (Railway — Verificado 4 de diciembre de 2026)
- **Dashboard Visual de Calidad y Observabilidad (anillos de %):** https://vigilant-respect-production-226411e7.up.railway.app/dashboard-calidad.html
- **Frontend Web MVC:** https://vigilant-respect-production-226411e7.up.railway.app (`/login`, `/actuator/health`, `/actuator/prometheus`)
- **Backend API REST:** https://ejercicioadminproyecto-production.up.railway.app (`/actuator/health`, `/actuator/prometheus`)
- **Prometheus Cloud (Targets UP y 5 Alertas):** https://prometheus-production-3feab9ae.up.railway.app (`/targets`, `/alerts`)
- **Base de Datos:** MySQL 8 administrado en Railway (`SELECT 1 = 1`, estado `UP`)
- **Documentación Final:** [`INFORME_TECNICO_FINAL.md`](INFORME_TECNICO_FINAL.md) | [`GUIA_DEFENSA_PRESENCIAL.md`](GUIA_DEFENSA_PRESENCIAL.md)

Sistema web de gestión de proyectos basado en microservicios **Java 21 LTS** (`Ejercicio5MyAPIGestor` Backend API REST + `Ejercicio5Cliente` Frontend MVC con Thymeleaf + **MySQL 8**), implementado bajo un **circuito DevOps completo de extremo a extremo**: control de versiones, integración y entrega continua (**GitHub Actions** y **Jenkins**), pruebas automatizadas con **100% de cobertura en JaCoCo**, análisis de seguridad **SAST / SCA / Misconfig** (**Trivy** y **Semgrep**), **Infraestructura como Código (Terraform + Ansible)**, despliegue en **Railway Cloud**, observabilidad (**Spring Boot Actuator, Micrometer, Prometheus, Alertmanager, Grafana y trazabilidad distribuida `X-Correlation-Id`**) y evaluación controlada de rendimiento con **Grafana k6**.

---

## 1. Arquitectura DevOps y Flujo Extremo a Extremo

```mermaid
flowchart LR
    DEV["Desarrollador\n(Git + JDK 21 LTS)"] -->|"git push (main)"| GH["GitHub Repository\nGerardoMV28/ejercicioadminproyecto"]

    subgraph CI["CI/CD, Calidad y Seguridad (GitHub Actions + Jenkins)"]
        BUILD["Compilación Maven\nJDK 21"] --> TEST["Surefire + JaCoCo\n72 Tests | 100% Cobertura"]
        TEST --> SAST["Seguridad SAST / SCA / IaC\nTrivy + Semgrep + Sonar"]
        SAST --> IACVAL["Validación IaC\nTerraform fmt/validate + SQL"]
        IACVAL --> DKR["Build Docker\nJava 21 Alpine (non-root)"]
    end

    GH --> BUILD

    subgraph IAC["Infraestructura como Código (infra/)"]
        TF["Terraform\nRailway + Observability +\nConfig-as-Code"]
        ANS["Ansible\nVerificación Operativa Post-Despliegue"]
    end

    IACVAL --> TF

    subgraph CLOUD["Entorno Cloud (Railway)"]
        FE["Frontend Web MVC\nEjercicio5Cliente\nSpring Boot 3.2.5 / Java 21"]
        BE["Backend API REST\nEjercicio5MyAPIGestor\nSpring Boot 2.7.17 / Java 21"]
        DB[("MySQL 8\nRailway Managed DB")]
        FE -->|"HTTPS REST + X-Correlation-Id"| BE
        BE -->|"JDBC HikariCP\nSELECT 1"| DB
    end

    DKR -->|"Auto-deploy Dockerfile"| CLOUD
    TF -.->|"Aprovisionamiento & Manifiesto"| CLOUD
    ANS -.->|"Smoke Tests /actuator/health"| CLOUD

    subgraph OBS["Monitoreo, Observabilidad y Rendimiento"]
        PROM["Prometheus\nScrape /actuator/prometheus"]
        AM["Alertmanager\n5 Reglas de Alerta"]
        GRAF["Grafana\nDashboard 8 Paneles"]
        K6["Grafana k6\nCarga Controlada | p95 | RPS"]
        PROM --> AM
        PROM --> GRAF
    end

    FE -->|"/actuator/prometheus\nLogs con traceId"| PROM
    BE -->|"/actuator/prometheus\nLogs con traceId"| PROM
    K6 -->|"Pruebas de carga"| FE
    K6 -->|"Pruebas de carga"| BE
    GRAF -.->|"Retroalimentación Continua"| DEV
```

### Componentes Principales
| Componente | Tecnología | Función |
| :--- | :--- | :--- |
| **Backend API REST** (`Ejercicio5MyAPIGestor`) | Java 21 LTS, Spring Boot 2.7.17, Spring Data JPA, HikariCP, Actuator, Micrometer | Expone endpoints CRUD para `usuario`, `proyectos`, `tareas`, `comentarios` y `asignaciones`, más telemetría `/actuator/health` y `/actuator/prometheus`. |
| **Frontend Web MVC** (`Ejercicio5Cliente`) | Java 21 LTS, Spring Boot 3.2.5, Thymeleaf, Bootstrap 5.3, Actuator, Micrometer | Interfaz web de gestión de proyectos que consume al Backend propagando `X-Correlation-Id` en cada solicitud. |
| **Base de Datos** (`database/railway-init.sql`) | MySQL 8 (Cloud/Docker) y H2 en memoria (Pruebas) | Persistencia relacional con inicialización idempotente (`CREATE TABLE IF NOT EXISTS`) y tabla `hibernate_sequence`. |
| **CI/CD y Calidad** | GitHub Actions, Jenkins, Surefire, JaCoCo 0.8.12, SonarScanner, Trivy, Semgrep | Compilación, ejecución de 72 pruebas, cobertura al 100%, detección de secretos/misconfigurations, SCA y validación IaC en cada `push`. |
| **Infraestructura como Código** | Terraform (`v1.17.3`) + Ansible | **Terraform** aprovisiona recursos declarativos con estado gestionado (Railway, observabilidad y configuración); **Ansible** ejecuta verificaciones operativas idempotentes post-despliegue. |
| **Monitoreo y Rendimiento** | Prometheus, Alertmanager, Grafana, k6 (`v2.4.0`) | Métricas JVM/HTTP/HikariCP, 5 reglas de alerta, dashboard auto-provisionado y pruebas de carga controladas con validación de SLOs. |

---

## 2. Estructura del Repositorio

```text
ejercicioadminproyecto/
├── .github/workflows/
│   └── ci-cd-devops.yml                 # Pipeline completo CI/CD + SAST + IaC + Docker
├── Jenkinsfile                          # Pipeline declarativo compatible con Jenkins (JDK 21)
├── sonar-project.properties             # Configuración SonarScanner + rutas JaCoCo XML
├── pom.xml                              # POM padre multi-módulo Java 21 LTS
├── .env.example                         # Plantilla de variables de entorno (sin secretos)
├── docker-compose.yml                   # Stack aplicativo local (MySQL 8 + Backend + Frontend)
├── docker-compose.observability.yml     # Stack de monitoreo (Prometheus + Alertmanager + Grafana)
├── database/
│   ├── schema-initial.sql               # Esquema base original del sistema
│   └── railway-init.sql                 # Script idempotente MySQL 8 + datos académicos demo
├── Ejercicio5MyAPIGestor/               # Microservicio Backend + Dockerfile endurecido + 46 tests
├── Ejercicio5Cliente/                   # Microservicio Frontend + Dockerfile endurecido + 26 tests
├── infra/
│   ├── README.md                        # Guía detallada de IaC y justificación Terraform vs Ansible
│   ├── terraform/
│   │   ├── railway/                     # Aprovisionamiento declarativo en Railway Cloud
│   │   ├── observability/               # Red, volúmenes y contenedores de monitoreo Docker
│   │   └── config-as-code/              # Generación de prometheus.yml + manifiesto + health live
│   └── ansible/
│       ├── ansible.cfg
│       ├── inventory.yml
│       └── playbooks/verify_and_configure.yml
├── monitoring/
│   ├── prometheus/
│   │   ├── prometheus.yml               # Generado declarativamente por Terraform
│   │   └── alert_rules.yml              # 5 reglas de alerta (disponibilidad, 5xx, p95, Heap, CPU)
│   ├── alertmanager/alertmanager.yml
│   └── grafana/
│       ├── provisioning/                # Auto-aprovisionamiento de datasource y dashboards
│       └── dashboards/admin-proyectos-dashboard.json
├── performance/k6/
│   ├── load-test.js                     # Prueba de carga controlada por etapas (hasta 18 VUs)
│   └── smoke-test.js                    # Smoke test rápido de disponibilidad (3 VUs)
├── scripts/
│   └── run-cloud-verification.ps1       # Automatización de salud, E2E, métricas, Terraform live y k6
└── docs/evidencias/                     # Reportes originales exportados (Surefire, JaCoCo, Trivy, Terraform)
```

---

## 3. Requisitos Previos y Configuración Segura

- **JDK 21 LTS** (Amazon Corretto 21 / Eclipse Temurin 21)
- **Git**
- **Terraform >= 1.6** (verificado con `v1.17.3`)
- **Trivy** (verificado con `v0.77.0`)
- **Grafana k6** (verificado con `v2.4.0`)
- **Docker Desktop** *(opcional para levantar el stack local completo o Grafana/Prometheus local)*
- **Railway CLI** *(para gestión directa desde terminal en Railway Cloud)*

> **Seguridad de credenciales:** Este repositorio **no contiene contraseñas reales, tokens ni llaves privadas**. Los archivos `.env`, `*.tfvars`, `*.tfstate` y llaves están bloqueados en `.gitignore`.

Para iniciar una configuración local segura:
```powershell
Copy-Item .env.example .env
# Edita .env con contraseñas locales seguras antes de levantar docker-compose
```

---

## 4. Ejecución de Pruebas, Cobertura, Seguridad, IaC y Rendimiento

### 4.1 Compilación, Pruebas Automatizadas (Surefire) y Cobertura (JaCoCo)
```powershell
.\mvnw.cmd clean test -pl Ejercicio5MyAPIGestor,Ejercicio5Cliente -B
```

**Resultados verificados en JDK 21:**
| Microservicio | Pruebas (Surefire) | Fallos / Errores | Instrucciones JaCoCo | Ramas JaCoCo | Líneas JaCoCo | Métodos JaCoCo |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Backend (`Ejercicio5MyAPIGestor`)** | 46 | 0 / 0 | **100.00%** (412/412) | **100.00%** (42/42) | **100.00%** (130/130) | **100.00%** (33/33) |
| **Frontend (`Ejercicio5Cliente`)** | 26 | 0 / 0 | **100.00%** (503/503) | **100.00%** (4/4) | **100.00%** (90/90) | **100.00%** (28/28) |
| **TOTAL** | **72** | **0 / 0** | **100.00%** | **100.00%** | **100.00%** | **100.00%** |

*Exclusiones justificadas en `jacoco-maven-plugin`: `**/modelo/**` (POJOs sin lógica condicional), `**/config/**` (filtros transversales de infraestructura) y `**/*Application.*` (punto de arranque estándar).*  
Reportes originales en [`docs/evidencias/pruebas_cobertura/`](docs/evidencias/pruebas_cobertura/).

### 4.2 Seguridad SAST, Secretos, Misconfigurations y SCA (Trivy + Semgrep)
```powershell
# Auditoría de secretos expuestos y misconfigurations (Dockerfiles + Terraform)
trivy fs . --scanners secret,misconfig --severity CRITICAL,HIGH

# Auditoría SCA de dependencias Maven
trivy fs . --scanners vuln --offline-scan --skip-db-update
```
**Resultado verificado:** **0 secretos detectados** y **0 misconfigurations** en los 2 `Dockerfile` (usuario no-root `appuser` + `HEALTHCHECK`) y en los 3 módulos Terraform. Reportes originales en [`docs/evidencias/seguridad/`](docs/evidencias/seguridad/).

### 4.3 Infraestructura como Código (Terraform + Ansible)
```powershell
# Verificar formato estándar HCL
terraform fmt -check -recursive infra/terraform

# Validar módulos de aprovisionamiento Cloud y Observabilidad
cd infra/terraform/railway
terraform init -backend=false && terraform validate

cd ../observability
terraform init -backend=false && terraform validate

# Aplicar configuración declarativa (prometheus.yml + deployment-manifest.json)
cd ../config-as-code
terraform init && terraform validate && terraform plan
terraform apply -auto-approve `
  -var="environment=production" `
  -var="scheme=https" `
  -var="backend_host=<tu-backend>.up.railway.app" `
  -var="frontend_host=<tu-frontend>.up.railway.app" `
  -var="verify_live_endpoints=true"
```
Evidencias de ejecución en [`docs/evidencias/iac/`](docs/evidencias/iac/).

### 4.4 Despliegue en Railway Cloud
1. Crear un proyecto en **Railway** con 3 servicios:
   - **MySQL** (plugin administrado de Railway) e inicializar las tablas con [`database/railway-init.sql`](database/railway-init.sql).
   - **Backend** conectado a `GerardoMV28/ejercicioadminproyecto` con **Root Directory:** `Ejercicio5MyAPIGestor` y variables:
     - `DB_URL`: `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
     - `DB_USER`: `${{MySQL.MYSQLUSER}}`
     - `DB_PASSWORD`: `${{MySQL.MYSQLPASSWORD}}`
     - `JPA_DDL_AUTO`: `update`
     - `HIBERNATE_DIALECT`: `org.hibernate.dialect.MySQL8Dialect`
   - **Frontend** conectado a `GerardoMV28/ejercicioadminproyecto` con **Root Directory:** `Ejercicio5Cliente` y variable:
     - `BACKEND_URL`: `https://<dominio-publico-del-backend>.up.railway.app`
2. Generar dominios públicos HTTPS en **Settings → Networking** para `backend` y `frontend`.

### 4.5 Monitoreo, Observabilidad y Prueba de Carga Controlada (k6)
```powershell
# Levantar stack local Prometheus (9090), Alertmanager (9093) y Grafana (3000)
docker compose -f docker-compose.observability.yml up -d

# Ejecutar verificación Cloud integral + Terraform live + k6 contra Railway
.\scripts\run-cloud-verification.ps1 `
  -BackendUrl "https://<tu-backend>.up.railway.app" `
  -FrontendUrl "https://<tu-frontend>.up.railway.app"
```

---

## 5. Mejoras de Ingeniería e Incidencias Resueltas

1. **Corrección de defectos de nulidad en Backend (`NullPointerException`):** Los 5 controladores REST originales usaban `if (!entidad.equals(null))`, lo que arrojaba `NullPointerException` ante entradas nulas e impedía alcanzar 100% de cobertura de ramas. Se corrigió a validación segura `if (entidad != null)` con pruebas unitarias dedicadas ([`ControllersNullBranchTest.java`](Ejercicio5MyAPIGestor/src/test/java/com/mx/cbtis/gestor/controller/ControllersNullBranchTest.java)).
2. **Refactorización de `GestorController` para nube y pruebas aisladas:** Se eliminaron URLs hardcodeadas (`http://localhost:8081`) y `new RestTemplate()` por petición, inyectando un bean `RestTemplate` con timeouts (`5s/15s`), propagación automática de `X-Correlation-Id` y extracción limpia del cuerpo `ResponseEntity.ok(response.getBody())` para evitar errores `HTTP 502` por encabezados *hop-by-hop* en el proxy HTTP/2 de Railway.
3. **Endurecimiento de contenedores (DevSecOps):** Ambos `Dockerfile` fueron migrados a compilación multi-stage con `eclipse-temurin:21-jre-alpine`, usuario sin privilegios (`appuser`) y sonda `HEALTHCHECK` sobre `/actuator/health`, logrando **0 misconfigurations en Trivy**.
4. **Optimización de artefactos multimedia para despliegue Cloud:** Se removieron recursos multimedia sobredimensionados (>10 MB) sin uso o reemplazables por activos ligeros, reduciendo el tamaño del repositorio Git de ~430 MB a **~10.8 MB** y acelerando significativamente la construcción de imágenes Docker en CI/CD y Railway.

---

## 6. Documentación y Evidencias Relacionadas
- **Pipeline CI/CD:** [`.github/workflows/ci-cd-devops.yml`](.github/workflows/ci-cd-devops.yml) y [`Jenkinsfile`](Jenkinsfile)
- **Guía de IaC:** [`infra/README.md`](infra/README.md)
- **Evidencias exportadas:** [`docs/evidencias/`](docs/evidencias/)

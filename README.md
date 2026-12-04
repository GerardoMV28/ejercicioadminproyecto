# Admin Proyectos · Circuito DevOps Integral con IaC y Cloud

**Autor:** Gerardo Manzano  
**Asignatura:** Gestión del Proceso de Desarrollo de Software — Unidad III (Proceso de liberación y monitoreo)  

Sistema web de gestión de proyectos construido con microservicios **Java 21 LTS** (`Ejercicio5MyAPIGestor` Backend API REST + `Ejercicio5Cliente` Frontend MVC Thymeleaf + MySQL 8), integrado en un circuito DevOps automatizado que abarca:

- **Control de Versiones y CI/CD:** Git, GitHub Actions (`.github/workflows/ci-cd-devops.yml`) y Jenkins (`Jenkinsfile`).
- **Pruebas y Cobertura:** JUnit 5, Mockito, MockMvc, Maven Surefire y JaCoCo 0.8.12.
- **Calidad y Seguridad (SAST / SCA / Misconfig):** Trivy (secretos, Dockerfiles, Terraform y dependencias Maven), Semgrep (OWASP Top 10 / Java) y SonarScanner (`sonar-project.properties`).
- **Infraestructura como Código (IaC):** Terraform (`infra/terraform/railway`, `infra/terraform/observability`, `infra/terraform/config-as-code`) y Ansible (`infra/ansible/playbooks/verify_and_configure.yml`).
- **Despliegue Cloud:** Contenedores Docker multi-stage Java 21 (usuario no-root `appuser` + `HEALTHCHECK`) en **Railway Cloud**.
- **Monitoreo y Observabilidad:** Spring Boot Actuator, Micrometer Prometheus (`/actuator/prometheus`), trazabilidad distribuida `X-Correlation-Id`, reglas de alerta en Prometheus + Alertmanager y dashboard auto-provisionado en Grafana.
- **Evaluación del Rendimiento:** Pruebas de carga controladas y smoke tests con **Grafana k6** (`performance/k6/load-test.js`).

## Estructura del Repositorio
```text
proyecto-integrador/
├── .github/workflows/ci-cd-devops.yml   # Pipeline CI/CD + SAST + IaC + Docker
├── Jenkinsfile                          # Pipeline declarativo compatible con Jenkins
├── sonar-project.properties             # Configuracion SonarScanner
├── pom.xml                              # POM padre multi-modulo Java 21 LTS
├── Ejercicio5MyAPIGestor/               # Microservicio Backend API REST + Dockerfile
├── Ejercicio5Cliente/                   # Microservicio Frontend MVC + Dockerfile
├── database/railway-init.sql            # Inicializacion idempotente MySQL 8
├── docker-compose.yml                   # Stack aplicativo local parametrizado (.env)
├── docker-compose.observability.yml     # Stack Prometheus + Alertmanager + Grafana
├── infra/
│   ├── terraform/
│   │   ├── railway/                     # Aprovisionamiento declarativo en Railway Cloud
│   │   ├── observability/               # Aprovisionamiento Docker de monitoreo
│   │   └── config-as-code/              # Configuracion declarativa + verificacion HTTP live
│   └── ansible/                         # Verificacion operativa idempotente post-despliegue
├── monitoring/                          # Prometheus, Alertmanager y Grafana auto-provisionado
├── performance/k6/                      # Scripts de carga controlada y smoke test
├── docs/evidencias/                     # Reportes originales exportados (Surefire, JaCoCo, Trivy, Terraform, k6)
└── INFORME_TECNICO_FINAL.md             # Informe tecnico integrador completo
```

## Comandos Rápidos de Reproducción y Verificación
```powershell
# 1. Preparar variables locales sin versionar credenciales
Copy-Item .env.example .env

# 2. Compilar y ejecutar pruebas unitarias/integracion + cobertura JaCoCo (JDK 21)
.\mvnw.cmd clean test -pl Ejercicio5MyAPIGestor,Ejercicio5Cliente -B

# 3. Escaneo de seguridad SAST / Secretos / Misconfigurations (Trivy)
trivy fs . --scanners secret,misconfig --severity CRITICAL,HIGH

# 4. Validar y aplicar Infraestructura como Codigo (Terraform)
terraform fmt -check -recursive infra/terraform
cd infra/terraform/config-as-code
terraform init && terraform validate && terraform plan && terraform apply -auto-approve

# 5. Ejecutar prueba de carga controlada (k6)
k6 run -e FRONTEND_URL="https://<tu-frontend>.up.railway.app" `
       -e BACKEND_URL="https://<tu-backend>.up.railway.app" `
       performance/k6/load-test.js
```

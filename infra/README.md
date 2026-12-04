# Infraestructura como Código (IaC) — Terraform + Ansible

## Justificación del Alcance Complementario
En este proyecto se integran **Terraform** y **Ansible** porque resuelven etapas distintas y complementarias del ciclo de vida de la infraestructura:

1. **Terraform (Aprovisionamiento declarativo con estado gestionado):**
   - `infra/terraform/railway/`: Define de forma declarativa el proyecto en Railway Cloud, los servicios `backend` y `frontend` conectados al repositorio GitHub, sus variables parametrizadas (marcando secretos con `sensitive = true`) y sus dominios HTTPS.
   - `infra/terraform/observability/`: Aprovisiona de forma reproducible la red aislada, los volúmenes persistentes y los contenedores de **Prometheus**, **Alertmanager** y **Grafana** mediante el provider `kreuzwerker/docker`.
   - `infra/terraform/config-as-code/`: Módulo portable (`hashicorp/local` + `hashicorp/http`) que genera `monitoring/prometheus/prometheus.yml` y `monitoring/deployment-manifest.json` y valida en tiempo real `/actuator/health` sin depender de un daemon Docker local.

2. **Ansible (Gestión de configuración y verificación operativa idempotente):**
   - `infra/ansible/playbooks/verify_and_configure.yml`: Ejecuta comprobaciones idempotentes post-despliegue sobre ambos microservicios (`/actuator/health`, conectividad MySQL, cabeceras `X-Correlation-Id`, endpoints `/actuator/prometheus` y vista `/login`) y genera un reporte JSON trazable.

## Reproducción Rápida
```powershell
# Formatear y validar los tres módulos Terraform
terraform fmt -recursive infra/terraform

cd infra/terraform/railway
terraform init -backend=false && terraform validate

cd ../observability
terraform init -backend=false && terraform validate

cd ../config-as-code
terraform init && terraform validate && terraform plan
terraform apply -auto-approve `
  -var="environment=production" `
  -var="scheme=https" `
  -var="backend_host=<tu-backend>.up.railway.app" `
  -var="frontend_host=<tu-frontend>.up.railway.app" `
  -var="verify_live_endpoints=true"
```

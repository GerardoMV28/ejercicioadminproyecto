# Guía Rápida para Demostración y Defensa Presencial (4 de diciembre de 2026)

**Estudiante:** Gerardo Manzano | **Grupo:** GIDS6102 | **Periodo:** Septiembre – Diciembre 2026  

Esta guía contiene los pasos exactos (en orden) para demostrar en **5–7 minutos** cada criterio de la rúbrica de evaluación en vivo frente al docente.

---

## 1. Control de Versiones y Pipeline CI/CD en Verde (10%)
1. Abrir en navegador el repositorio: **https://github.com/GerardoMV28/ejercicioadminproyecto**
2. Mostrar la pestaña **Actions** y abrir la corrida verde **#47423808614**:  
   **https://github.com/GerardoMV28/ejercicioadminproyecto/actions/runs/47423808614**
3. Señalar los **4 jobs en verde** y los 2 artefactos descargables (`surefire-jacoco-reports` y `security-sast-sca-reports`):
   - Build + 72 pruebas + JaCoCo (JDK 21)
   - Validación IaC (Terraform fmt/validate + SQL)
   - Seguridad SAST/SCA/Misconfig (Trivy + Semgrep)
   - Build Docker multi-stage Java 21

---

## 2. Aplicación Cloud Integrada en Railway (8%)
1. Abrir **Frontend en producción:** https://vigilant-respect-production-226411e7.up.railway.app/login
2. Iniciar sesión con la cuenta demo verificada:
   - **Correo:** `demo@adminproyectos.edu.mx`
   - **Contraseña:** `demo2026`
3. Mostrar que redirige a `/inicio` y carga el proyecto `Circuito DevOps Cloud` desde MySQL en Railway.
4. Abrir en nuevas pestañas las verificaciones técnicas en vivo:
   - **Salud Backend + MySQL (`SELECT 1 = 1`):** https://ejercicioadminproyecto-production.up.railway.app/actuator/health
   - **Salud Frontend:** https://vigilant-respect-production-226411e7.up.railway.app/actuator/health
   - **Métricas Prometheus Backend:** https://ejercicioadminproyecto-production.up.railway.app/actuator/prometheus
   - **Métricas Prometheus Frontend:** https://vigilant-respect-production-226411e7.up.railway.app/actuator/prometheus

---

## 3. Pruebas Unitarias (72) y Cobertura 100% JaCoCo en Vivo
Ejecutar en PowerShell dentro de `C:\Users\gerar\OneDrive\Desktop\10mo\Enrique\Entrega\proyecto-integrador`:
```powershell
.\mvnw.cmd test -pl Ejercicio5MyAPIGestor,Ejercicio5Cliente -B
Start-Process "docs\evidencias\pruebas_cobertura\backend\jacoco\index.html"
Start-Process "docs\evidencias\pruebas_cobertura\frontend\jacoco\index.html"
```
*Puntos clave para explicar:* Se corrigió el defecto `.equals(null)` en los 5 controladores del Backend y se refactorizó `GestorController` con inyección de `RestTemplate`, logrando **72/72 pruebas en verde y 100% en instrucciones, ramas, líneas y métodos**.

---

## 4. Seguridad SAST / Secretos / Misconfigurations con Trivy
```powershell
trivy fs . --scanners secret,misconfig --offline-scan --severity CRITICAL,HIGH
```
*Resultado en vivo:* **0 secretos expuestos** y **0 misconfigurations** en ambos Dockerfiles (`USER appuser` + `HEALTHCHECK`) y en los 3 módulos Terraform.

---

## 5. Infraestructura como Código (Terraform + Ansible) (12%)
```powershell
terraform fmt -check -recursive infra/terraform
cd infra\terraform\config-as-code
terraform validate
terraform apply -auto-approve `
  -var="environment=production" `
  -var="scheme=https" `
  -var="backend_host=ejercicioadminproyecto-production.up.railway.app" `
  -var="frontend_host=vigilant-respect-production-226411e7.up.railway.app" `
  -var="verify_live_endpoints=true"
```
*Explicación clave (Terraform vs Ansible):* **Terraform** aprovisiona de forma declarativa con estado (Railway Cloud, observabilidad Docker y archivos de configuración/manifiesto con verificación HTTP live `200`), mientras que **Ansible** (`infra/ansible/playbooks/verify_and_configure.yml`) realiza la verificación operativa idempotente post-despliegue.

---

## 6. Monitoreo, Observabilidad y Prueba de Carga k6 (7% + 7%)
1. Mostrar reglas de alerta en `monitoring/prometheus/alert_rules.yml` (5 alertas) y el tablero Grafana en `monitoring/grafana/dashboards/admin-proyectos-dashboard.json` (8 paneles).
2. Ejecutar en vivo la prueba de humo o carga controlada con **k6**:
```powershell
cd C:\Users\gerar\OneDrive\Desktop\10mo\Enrique\Entrega\proyecto-integrador
k6 run -e FRONTEND_URL="https://vigilant-respect-production-226411e7.up.railway.app" `
       -e BACKEND_URL="https://ejercicioadminproyecto-production.up.railway.app" `
       performance/k6/smoke-test.js
```
*(Para la prueba completa de 55s con 18 VUs y reporte JSON, usar `performance/k6/load-test.js`, cuya ejecución ya verificada alcanzó **1,265 peticiones, 22.77 req/s, 0.00% errores y p95 = 629.11 ms**).*

---

## 7. Respuestas Rápidas a Preguntas Frecuentes del Docente
- **¿Por qué usaste Terraform y Ansible juntos?** Terraform gestiona el *aprovisionamiento declarativo y estado* de infraestructura y configuración; Ansible cubre la *verificación operativa idempotente* post-despliegue.
- **¿Por qué hay CVEs en el reporte SCA de Trivy?** Son dependencias transitivas de Spring Boot 2.7.17 (EOS) y 3.2.5; están documentados y clasificados como deuda técnica planificada (migración `javax.*` → `jakarta.*`), mientras que secretos y misconfigurations están en **0**.
- **¿Qué fallos reales enfrentaste y cómo los resolviste?** (1) `.equals(null)` en controladores y `RestTemplate` acoplado a `localhost`; (2) repositorio de 430 MB optimizado a 10.8 MB; (3) error `429` de Trivy en GitHub Actions resuelto con binario oficial y `--offline-scan`; (4) HTTP 500 en login hasta configurar `BACKEND_URL` con esquema `https://` en Railway.

output "prometheus_config_path" {
  description = "Ruta del archivo prometheus.yml gestionado por Terraform"
  value       = local_file.prometheus_yml.filename
}

output "deployment_manifest_path" {
  description = "Ruta del manifiesto declarativo de despliegue"
  value       = local_file.deployment_manifest.filename
}

output "backend_health_http_status" {
  description = "Codigo HTTP retornado por /actuator/health del Backend"
  value       = var.verify_live_endpoints ? data.http.backend_health[0].status_code : null
}

output "frontend_health_http_status" {
  description = "Codigo HTTP retornado por /actuator/health del Frontend"
  value       = var.verify_live_endpoints ? data.http.frontend_health[0].status_code : null
}

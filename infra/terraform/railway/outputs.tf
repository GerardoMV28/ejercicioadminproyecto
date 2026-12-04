output "project_id" {
  description = "Identificador del proyecto aprovisionado en Railway"
  value       = railway_project.admin_proyectos.id
}

output "backend_service_id" {
  description = "Identificador del microservicio Backend"
  value       = railway_service.backend.id
}

output "frontend_service_id" {
  description = "Identificador del microservicio Frontend"
  value       = railway_service.frontend.id
}

output "backend_domain" {
  description = "Dominio HTTPS generado para el Backend"
  value       = railway_service_domain.backend_domain.domain
}

output "frontend_domain" {
  description = "Dominio HTTPS generado para el Frontend"
  value       = railway_service_domain.frontend_domain.domain
}

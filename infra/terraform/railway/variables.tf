variable "project_name" {
  description = "Nombre del proyecto en Railway Cloud"
  type        = string
  default     = "admin-proyectos-devops"
}

variable "environment_name" {
  description = "Nombre del ambiente de despliegue en Railway"
  type        = string
  default     = "production"
}

variable "github_repo" {
  description = "Repositorio GitHub en formato propietario/repositorio"
  type        = string
}

variable "github_branch" {
  description = "Rama principal de despliegue continuo"
  type        = string
  default     = "main"
}

variable "db_url" {
  description = "Cadena JDBC de conexion a MySQL administrado en Railway"
  type        = string
  sensitive   = true
}

variable "db_user" {
  description = "Usuario de base de datos MySQL"
  type        = string
  sensitive   = true
}

variable "db_password" {
  description = "Contrasena de base de datos MySQL (inyectada via TF_VAR_db_password)"
  type        = string
  sensitive   = true
}

variable "backend_public_url" {
  description = "URL HTTPS publica del servicio Backend en Railway"
  type        = string
}

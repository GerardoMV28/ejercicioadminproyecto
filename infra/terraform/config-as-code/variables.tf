variable "environment" {
  description = "Ambiente objetivo (production o local)"
  type        = string
  default     = "production"
}

variable "scheme" {
  description = "Esquema HTTP/HTTPS para recoleccion de metricas"
  type        = string
  default     = "https"
}

variable "backend_host" {
  description = "Host del servicio Backend (sin protocolo)"
  type        = string
  default     = "localhost:8081"
}

variable "frontend_host" {
  description = "Host del servicio Frontend (sin protocolo)"
  type        = string
  default     = "localhost:9080"
}

variable "scrape_interval" {
  description = "Intervalo de recoleccion de metricas en Prometheus"
  type        = string
  default     = "15s"
}

variable "verify_live_endpoints" {
  description = "Habilita validacion HTTP en tiempo real sobre /actuator/health al ejecutar plan/apply"
  type        = bool
  default     = false
}

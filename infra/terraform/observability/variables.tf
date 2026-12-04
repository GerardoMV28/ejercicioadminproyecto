variable "network_name" {
  description = "Nombre de la red Docker aislada para observabilidad"
  type        = string
  default     = "admin_proyectos_obs_net"
}

variable "prometheus_port" {
  description = "Puerto local expuesto para Prometheus"
  type        = number
  default     = 9090
}

variable "alertmanager_port" {
  description = "Puerto local expuesto para Alertmanager"
  type        = number
  default     = 9093
}

variable "grafana_port" {
  description = "Puerto local expuesto para Grafana"
  type        = number
  default     = 3000
}

variable "grafana_admin_user" {
  description = "Usuario administrador de Grafana"
  type        = string
  default     = "admin"
}

variable "grafana_admin_password" {
  description = "Contrasena de administrador de Grafana (inyectar via TF_VAR_grafana_admin_password)"
  type        = string
  sensitive   = true
}

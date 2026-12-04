locals {
  monitoring_dir = abspath("${path.module}/../../../monitoring")
  backend_url    = "${var.scheme}://${var.backend_host}"
  frontend_url   = "${var.scheme}://${var.frontend_host}"

  prometheus_config = <<-EOT
    # Generado declarativamente mediante Terraform (infra/terraform/config-as-code)
    global:
      scrape_interval: ${var.scrape_interval}
      evaluation_interval: ${var.scrape_interval}
      external_labels:
        project: "admin-proyectos-devops"
        environment: "${var.environment}"

    alerting:
      alertmanagers:
        - static_configs:
            - targets:
                - "alertmanager:9093"

    rule_files:
      - "/etc/prometheus/alert_rules.yml"

    scrape_configs:
      - job_name: "prometheus"
        static_configs:
          - targets: ["localhost:9090"]

      - job_name: "admin-proyectos-backend"
        metrics_path: "/actuator/prometheus"
        scheme: "${var.scheme}"
        static_configs:
          - targets: ["${var.backend_host}"]
            labels:
              service: "backend"
              component: "Ejercicio5MyAPIGestor"

      - job_name: "admin-proyectos-frontend"
        metrics_path: "/actuator/prometheus"
        scheme: "${var.scheme}"
        static_configs:
          - targets: ["${var.frontend_host}"]
            labels:
              service: "frontend"
              component: "Ejercicio5Cliente"
  EOT

  deployment_manifest = {
    project         = "admin-proyectos-devops"
    owner           = "Gerardo Manzano"
    environment     = var.environment
    managed_by      = "terraform"
    scrape_interval = var.scrape_interval
    services = {
      backend = {
        url         = local.backend_url
        health_url  = "${local.backend_url}/actuator/health"
        metrics_url = "${local.backend_url}/actuator/prometheus"
        runtime     = "Java 21 LTS / Spring Boot 2.7.17"
      }
      frontend = {
        url         = local.frontend_url
        health_url  = "${local.frontend_url}/actuator/health"
        metrics_url = "${local.frontend_url}/actuator/prometheus"
        runtime     = "Java 21 LTS / Spring Boot 3.2.5"
      }
    }
  }
}

data "http" "backend_health" {
  count = var.verify_live_endpoints ? 1 : 0
  url   = "${local.backend_url}/actuator/health"

  request_headers = {
    Accept = "application/json"
  }
}

data "http" "frontend_health" {
  count = var.verify_live_endpoints ? 1 : 0
  url   = "${local.frontend_url}/actuator/health"

  request_headers = {
    Accept = "application/json"
  }
}

resource "local_file" "prometheus_yml" {
  filename        = "${local.monitoring_dir}/prometheus/prometheus.yml"
  content         = local.prometheus_config
  file_permission = "0644"
}

resource "local_file" "deployment_manifest" {
  filename        = "${local.monitoring_dir}/deployment-manifest.json"
  content         = jsonencode(local.deployment_manifest)
  file_permission = "0644"
}

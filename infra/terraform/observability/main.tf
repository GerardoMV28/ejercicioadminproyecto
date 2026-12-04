locals {
  monitoring_dir = abspath("${path.module}/../../../monitoring")
}

resource "docker_network" "observability" {
  name = var.network_name
}

resource "docker_volume" "prometheus_data" {
  name = "admin_proyectos_prometheus_data"
}

resource "docker_volume" "alertmanager_data" {
  name = "admin_proyectos_alertmanager_data"
}

resource "docker_volume" "grafana_data" {
  name = "admin_proyectos_grafana_data"
}

resource "docker_image" "prometheus" {
  name         = "prom/prometheus:v2.55.1"
  keep_locally = true
}

resource "docker_image" "alertmanager" {
  name         = "prom/alertmanager:v0.27.0"
  keep_locally = true
}

resource "docker_image" "grafana" {
  name         = "grafana/grafana:11.3.0"
  keep_locally = true
}

resource "docker_container" "prometheus" {
  name    = "tf-admin-proyectos-prometheus"
  image   = docker_image.prometheus.image_id
  restart = "unless-stopped"

  command = [
    "--config.file=/etc/prometheus/prometheus.yml",
    "--storage.tsdb.path=/prometheus",
    "--storage.tsdb.retention.time=15d",
    "--web.enable-lifecycle"
  ]

  ports {
    internal = 9090
    external = var.prometheus_port
  }

  volumes {
    host_path      = "${local.monitoring_dir}/prometheus/prometheus.yml"
    container_path = "/etc/prometheus/prometheus.yml"
    read_only      = true
  }

  volumes {
    host_path      = "${local.monitoring_dir}/prometheus/alert_rules.yml"
    container_path = "/etc/prometheus/alert_rules.yml"
    read_only      = true
  }

  volumes {
    volume_name    = docker_volume.prometheus_data.name
    container_path = "/prometheus"
  }

  networks_advanced {
    name = docker_network.observability.name
  }
}

resource "docker_container" "alertmanager" {
  name    = "tf-admin-proyectos-alertmanager"
  image   = docker_image.alertmanager.image_id
  restart = "unless-stopped"

  command = [
    "--config.file=/etc/alertmanager/alertmanager.yml",
    "--storage.path=/alertmanager"
  ]

  ports {
    internal = 9093
    external = var.alertmanager_port
  }

  volumes {
    host_path      = "${local.monitoring_dir}/alertmanager/alertmanager.yml"
    container_path = "/etc/alertmanager/alertmanager.yml"
    read_only      = true
  }

  volumes {
    volume_name    = docker_volume.alertmanager_data.name
    container_path = "/alertmanager"
  }

  networks_advanced {
    name = docker_network.observability.name
  }
}

resource "docker_container" "grafana" {
  name    = "tf-admin-proyectos-grafana"
  image   = docker_image.grafana.image_id
  restart = "unless-stopped"

  env = [
    "GF_SECURITY_ADMIN_USER=${var.grafana_admin_user}",
    "GF_SECURITY_ADMIN_PASSWORD=${var.grafana_admin_password}",
    "GF_USERS_ALLOW_SIGN_UP=false"
  ]

  ports {
    internal = 3000
    external = var.grafana_port
  }

  volumes {
    host_path      = "${local.monitoring_dir}/grafana/provisioning"
    container_path = "/etc/grafana/provisioning"
    read_only      = true
  }

  volumes {
    host_path      = "${local.monitoring_dir}/grafana/dashboards"
    container_path = "/var/lib/grafana/dashboards"
    read_only      = true
  }

  volumes {
    volume_name    = docker_volume.grafana_data.name
    container_path = "/var/lib/grafana"
  }

  networks_advanced {
    name = docker_network.observability.name
  }

  depends_on = [docker_container.prometheus]
}

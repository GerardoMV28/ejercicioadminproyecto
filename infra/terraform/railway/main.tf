resource "railway_project" "admin_proyectos" {
  name = var.project_name

  default_environment = {
    name = var.environment_name
  }
}

resource "railway_service" "backend" {
  name               = "backend"
  project_id         = railway_project.admin_proyectos.id
  source_repo        = var.github_repo
  source_repo_branch = var.github_branch
  root_directory     = "Ejercicio5MyAPIGestor"
}

resource "railway_service" "frontend" {
  name               = "frontend"
  project_id         = railway_project.admin_proyectos.id
  source_repo        = var.github_repo
  source_repo_branch = var.github_branch
  root_directory     = "Ejercicio5Cliente"
}

resource "railway_variable_collection" "backend_vars" {
  environment_id = railway_project.admin_proyectos.default_environment.id
  service_id     = railway_service.backend.id

  variables = [
    {
      name  = "DB_URL"
      value = var.db_url
    },
    {
      name  = "DB_USER"
      value = var.db_user
    },
    {
      name  = "DB_PASSWORD"
      value = var.db_password
    },
    {
      name  = "JPA_DDL_AUTO"
      value = "update"
    },
    {
      name  = "HIBERNATE_DIALECT"
      value = "org.hibernate.dialect.MySQL8Dialect"
    }
  ]
}

resource "railway_variable_collection" "frontend_vars" {
  environment_id = railway_project.admin_proyectos.default_environment.id
  service_id     = railway_service.frontend.id

  variables = [
    {
      name  = "BACKEND_URL"
      value = var.backend_public_url
    }
  ]
}

resource "railway_service_domain" "backend_domain" {
  environment_id = railway_project.admin_proyectos.default_environment.id
  service_id     = railway_service.backend.id
  subdomain      = "admin-proyectos-backend-gm"
}

resource "railway_service_domain" "frontend_domain" {
  environment_id = railway_project.admin_proyectos.default_environment.id
  service_id     = railway_service.frontend.id
  subdomain      = "admin-proyectos-frontend-gm"
}

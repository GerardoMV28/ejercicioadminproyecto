terraform {
  required_version = ">= 1.6.0"

  required_providers {
    railway = {
      source  = "terraform-community-providers/railway"
      version = "~> 0.5.2"
    }
  }
}

provider "railway" {
  # El token se lee automaticamente desde la variable de entorno RAILWAY_TOKEN
}

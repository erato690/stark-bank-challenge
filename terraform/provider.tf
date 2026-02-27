terraform {
  required_version = ">= 1.14.4"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.31"
    }
  }

  backend "s3" {
    # Valores serão passados via backend-config
    # terraform init -backend-config=backend-prod.hcl
  }
}

provider "aws" {
  region = var.aws_region

  default_tags {
    tags = {
      Project     = "stark-bank-challenge"
      Environment = var.environment
      ManagedBy   = "Terraform"
    }
  }
}

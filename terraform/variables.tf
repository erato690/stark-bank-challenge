variable "aws_region" {
  description = "AWS Region"
  type        = string
  default     = "us-east-1"
}

variable "environment" {
  description = "Environment name"
  type        = string
}

variable "vpc_id" {
  description = "VPC ID (existing)"
  type        = string
}

variable "private_subnet_ids" {
  description = "Private Subnet IDs for Beanstalk and Aurora"
  type        = list(string)
}

variable "public_subnet_ids" {
  description = "Public Subnet IDs for ALB"
  type        = list(string)
}

variable "db_master_username" {
  description = "Aurora master username"
  type        = string
  default     = "starkbank_admin"
}

variable "db_name" {
  description = "Database name"
  type        = string
  default     = "starkbank"
}

variable "app_version" {
  description = "Application version"
  type        = string
  default     = "1.0.0"
}

variable "starkbank_private_key_file" {
  description = "Path to Stark Bank Private Key file"
  type        = string
}

variable "starkbank_project_id" {
  description = "Stark Bank Project ID"
  type        = string
  sensitive   = true
}

variable "domain_name" {
  description = "Domain name for SSL certificate"
  type        = string
  default     = "stark-bank-challenge-api.scientiam.com.br"
}

variable "api_key" {
  description = "API Key for securing endpoints"
  type        = string
  sensitive   = true
}

locals {
  jar_path = "../build/libs/challenge-${var.app_version}.jar"
  starkbank_private_key_base64 = base64encode(file(var.starkbank_private_key_file))
}

output "beanstalk_url" {
  description = "Elastic Beanstalk environment URL"
  value       = aws_elastic_beanstalk_environment.env.endpoint_url
}

output "beanstalk_cname" {
  description = "Elastic Beanstalk CNAME"
  value       = aws_elastic_beanstalk_environment.env.cname
}

output "domain_name" {
  description = "Custom domain name"
  value       = var.domain_name
}

output "route53_nameservers" {
  description = "Route53 nameservers - Add these as NS records in Registro.br"
  value       = aws_route53_zone.subdomain.name_servers
}

output "database_endpoint" {
  description = "RDS PostgreSQL endpoint"
  value       = aws_db_instance.postgres.endpoint
  sensitive   = true
}

output "webhook_url" {
  description = "Webhook URL to register in Stark Bank"
  value       = "https://${var.domain_name}/api/v1/webhook/invoices"
}
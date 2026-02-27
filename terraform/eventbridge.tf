# EventBridge Rule - Generate Invoices every 3 hours
resource "aws_cloudwatch_event_rule" "generate_invoices" {
  name                = "${var.environment}-generate-invoices"
  description         = "Trigger invoice generation every 3 hours"
  schedule_expression = "rate(3 hours)"
}

# EventBridge API Connection
resource "aws_cloudwatch_event_connection" "generate_invoices" {
  name               = "${var.environment}-generate-invoices-connection"
  authorization_type = "API_KEY"

  auth_parameters {
    api_key {
      key   = "X-API-Key"
      value = var.api_key
    }
  }
}

# EventBridge API Destination
resource "aws_cloudwatch_event_api_destination" "generate_invoices" {
  name                = "${var.environment}-generate-invoices-destination"
  invocation_endpoint = "https://${var.domain_name}/api/v1/invoices/generate"
  http_method         = "POST"
  connection_arn      = aws_cloudwatch_event_connection.generate_invoices.arn
}

# EventBridge Target - API Destination
resource "aws_cloudwatch_event_target" "generate_invoices" {
  rule      = aws_cloudwatch_event_rule.generate_invoices.name
  target_id = "BeanstalkGenerateInvoices"
  arn       = aws_cloudwatch_event_api_destination.generate_invoices.arn
  role_arn  = aws_iam_role.eventbridge.arn
}

# IAM Role - EventBridge
resource "aws_iam_role" "eventbridge" {
  name = "${var.environment}-eventbridge-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Action = "sts:AssumeRole"
      Effect = "Allow"
      Principal = {
        Service = "events.amazonaws.com"
      }
    }]
  })
}

resource "aws_iam_role_policy" "eventbridge_invoke" {
  name = "${var.environment}-eventbridge-invoke"
  role = aws_iam_role.eventbridge.id

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect = "Allow"
      Action = [
        "events:InvokeApiDestination"
      ]
      Resource = "*"
    }]
  })
}

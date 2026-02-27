# Stark Bank Challenge - Invoice & Transfer Automation

Aplicação Spring Boot que automatiza a geração de invoices e processamento de webhooks da Stark Bank, criando transferências automáticas quando invoices são creditadas.

## 🚀 Tecnologias

- **Java 21**
- **Spring Boot 4.0.3**
- **PostgreSQL**
- **Stark Bank SDK 2.25.0**
- **MapStruct** (mapeamento de objetos)
- **Lombok** (redução de boilerplate)
- **JUnit 5 + Mockito** (testes)
- **Swagger/OpenAPI** (documentação da API)

## 📋 Desafio

O desafio consiste em:

1. **Gerar 8-12 invoices aleatórias** a cada 3 horas por 24 horas
2. **Receber webhooks** da Stark Bank quando invoices são pagas/creditadas
3. **Criar transferências automáticas** quando uma invoice é creditada, enviando o valor (menos fees) para a conta da Stark Bank

## 🏗️ Arquitetura

```
src/main/java/stark/bank/challenge/
├── config/              # Configurações (Stark Bank, Swagger, Scheduler)
├── controller/          # Endpoints REST
├── service/             # Lógica de negócio
├── repository/          # Acesso ao banco de dados
├── entity/              # Entidades JPA
├── mapper/              # Conversão de objetos (MapStruct)
└── exception/           # Exceções customizadas e handlers
```

### Camadas

- **Controller**: Recebe requisições HTTP
- **Service**: Implementa regras de negócio
- **Repository**: Persistência de dados
- **Mapper**: Conversão entre DTOs e Entidades

## 🔄 Fluxos Principais

### 1. Geração de Invoices

```
Scheduler (3h) → InvoiceService.createRandomInvoices()
                 ↓
         GenerateDataService (dados aleatórios)
                 ↓
         StarkBankService.createInvoices()
                 ↓
         Stark Bank API
                 ↓
         InvoiceRepository.save()
```

### 2. Webhook - Invoice Paid

```
Stark Bank → POST /api/v1/webhook/invoices
             ↓
     WebhookService.processInvoiceEvent()
             ↓
     Valida assinatura digital
             ↓
     Verifica se já foi processado
             ↓
     InvoiceService.handleInvoicePaid()
             ↓
     Atualiza status → PAID
     Salva: amount, fineAmount, interestAmount, discountAmount
```

### 3. Webhook - Invoice Credited

```
Stark Bank → POST /api/v1/webhook/invoices
             ↓
     WebhookService.processInvoiceEvent()
             ↓
     Valida assinatura digital
             ↓
     Verifica se já foi processado
             ↓
     InvoiceService.handleInvoiceCredited()
             ↓
     Calcula: transferAmount = amount - fee  ⚠️ REGRA CRÍTICA
             ↓
     TransferService.createTransfer()
             ↓
     StarkBankService.createTransfer()
             ↓
     Stark Bank API
             ↓
     Atualiza status → CREDITED
     Salva transferência
```

## 💡 Regras de Negócio

### Cálculo da Transferência
```java
transferAmount = invoice.amount - invoice.fee
```

### Valores da Invoice
- **nominalAmount**: Valor original da invoice (nunca muda)
- **amount**: Valor efetivamente pago (pode ser menor se houver desconto)
- **discountAmount**: Desconto aplicado
- **fineAmount**: Multa por atraso
- **interestAmount**: Juros
- **fee**: Taxa da Stark Bank

**Exemplo com desconto:**
```
nominalAmount = 59.591.143
discountAmount = 2.979.557
amount = 56.611.586  (nominalAmount - discountAmount)
```

### Prevenção de Duplicação
- Cada evento de webhook é verificado pelo `eventId`
- Se já foi processado, ignora silenciosamente
- Garante idempotência

### Validação de Webhook
- Assinatura digital validada usando a chave pública do projeto
- Rejeita webhooks com assinatura inválida

## ⚙️ Configuração

### Variáveis de Ambiente

#### Produção
```bash
STARKBANK_PROJECT_ID=seu-project-id
STARKBANK_PRIVATE_KEY=-----BEGIN EC PRIVATE KEY-----\nMHQ...
STARKBANK_ENVIRONMENT=sandbox
DATABASE_URL=jdbc:postgresql://host:5432/db
DATABASE_USERNAME=user
DATABASE_PASSWORD=pass
```

#### Local
```bash
STARKBANK_PROJECT_ID=seu-project-id
STARKBANK_PRIVATE_KEY=./private-key.pem  # ⚠️ Caminho do arquivo, não o conteúdo
```

> **⚠️ IMPORTANTE**: 
> - **Produção**: `STARKBANK_PRIVATE_KEY` deve conter o **conteúdo** da chave privada
> - **Local**: `STARKBANK_PRIVATE_KEY` deve conter o **caminho** do arquivo `.pem`

### Profiles

#### `local` (desenvolvimento)
- Scheduler ativo (gera invoices a cada 3h por 24h)
- Private key lida de arquivo
- Show SQL ativado
- Banco local

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

#### `prod` (produção)
- Scheduler desativado (usa EventBridge na AWS)
- Private key via variável de ambiente
- Show SQL desativado

```bash
java -jar app.jar --spring.profiles.active=prod
```

#### `test` (testes)
- Banco H2 em memória
- Mocks do Stark Bank

## 🚀 Como Rodar

### Pré-requisitos
- Java 21
- PostgreSQL 14+
- Conta Stark Bank (Sandbox)

### 1. Clone o repositório
```bash
git clone <repo-url>
cd stark-bank-rafael
```

### 2. Configure o banco de dados
```bash
docker run --name postgres-starkbank \
  -e POSTGRES_DB=starkbank \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:14
```

### 3. Configure as credenciais Stark Bank
```bash
export STARKBANK_PROJECT_ID="seu-project-id"
export STARKBANK_PRIVATE_KEY="./private-key.pem"
```

### 4. Execute a aplicação
```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

### 5. Acesse a documentação
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/api-docs

## 🧪 Testes

### Executar todos os testes
```bash
./gradlew test
```

### Estratégia de Testes

#### Dados Reais em JSON
Os testes usam payloads reais de webhooks salvos em `src/test/resources/webhooks/`:
- `invoice-paid-no-discount.json`
- `invoice-paid-with-discount.json`
- `invoice-credited-no-fee.json`
- `invoice-credited-with-fee.json`
- `webhook-event-paid.json`
- `webhook-event-credited-no-fee.json`

#### Mappers Reais
Usamos `@Spy` nos mappers para executar a conversão real:
```java
@Spy
private InvoiceMapper invoiceMapper = new InvoiceMapperImpl();
```

#### Cobertura
- ✅ Regras de negócio (cálculo de transferência)
- ✅ Persistência correta (PAID e CREDITED)
- ✅ Validação de dados (nominalAmount não muda)
- ✅ Tratamento de erros (invoice não encontrada)
- ✅ Cenários de webhook (duplicados, não-invoice, não mapeados)

### Testes Principais

**InvoiceServiceTest**
- Cálculo correto: `transferAmount = amount - fee`
- Persistência no status PAID (com e sem desconto)
- Persistência no status CREDITED
- NominalAmount não muda após pagamento

**TransferServiceTest**
- Valor correto passado para Stark Bank
- Persistência de transferências
- Tratamento de erros

**WebhookServiceTest**
- Eventos duplicados são ignorados
- Eventos não-invoice são ignorados
- Tipos não mapeados são tratados
- Eventos marcados como processados/com erro

## 📊 Logs

Logs estruturados com key-value pairs salvos em `./logs/`:

```
2026-02-26T18:30:49.735036+00:00  INFO --- [http-nio-8080-exec-1] s.b.c.service.InvoiceService : Processing invoice credited
invoiceId="6746953870213120" nominalAmount="74039939" amount="74039939" transferAmount="74039939"
```

### Configuração de Rolling
- Arquivo: `logs/stark-bank-challenge.log`
- Rotação: Por data e tamanho (10MB)
- Retenção: 30 dias
- Compressão: `.gz`
- Limite total: 1GB

## ⚠️ Problemas Encontrados na SDK

### 1. Cast no WebhookService
**Problema**: A SDK não faz cast correto do `event.log` para `Invoice.Log`

**Workaround**: Parse manual com Gson
```java
Gson gson = new Gson();
JsonObject jsonObject = gson.fromJson(payload, JsonObject.class);
JsonObject logJson = jsonObject.getAsJsonObject("event").getAsJsonObject("log");
Invoice.Log invoiceLog = gson.fromJson(logJson, Invoice.Log.class);
```

### 2. Settings.user no StarkBankConfig
**Problema**: `Event.parse()` usa `Settings.user` em vez do parâmetro `user`

**Workaround**: Setar `Settings.user` manualmente
```java
Project project = new Project(environment, projectId, privateKey);
com.starkbank.Settings.user = project; // ⚠️ Necessário
```

## 📝 Endpoints

### Gerar Invoices (Manual)
```bash
POST /api/v1/invoices/generate
```

### Webhook (Stark Bank)
```bash
POST /api/v1/webhook/invoices
Headers:
  Digital-Signature: <signature>
Body: <webhook-payload>
```

## 🔐 Segurança

### API Key
Todos os endpoints (exceto `/webhook` e `/actuator/health`) exigem autenticação via API Key:

```bash
curl -H "X-API-Key: sua-api-key" https://api.example.com/api/v1/invoices/generate
```

**Endpoints públicos:**
- `/webhook` - Recebe eventos da Stark Bank (validação por assinatura digital)
- `/actuator/health` - Health check do ALB
- `/swagger-ui.html` - Documentação da API
- `/api-docs` - OpenAPI spec

**Endpoints protegidos:**
- `/api/v1/invoices/*` - Requer `X-API-Key`

### Swagger UI
O Swagger possui um botão "Authorize" onde você pode inserir a API Key. Todas as requisições feitas pelo Swagger incluirão automaticamente o header `X-API-Key`.

### Validação de Webhook
- ✅ Assinatura digital validada usando a chave pública do projeto
- ✅ Rejeita webhooks com assinatura inválida
- ✅ Prevenção de replay attacks (eventos duplicados ignorados)

### Boas Práticas
- ✅ Variáveis de ambiente para credenciais
- ✅ Private key nunca commitada
- ✅ Exception handling global com ProblemDetail (RFC 7807)
- ✅ Logs estruturados (sem dados sensíveis)
- ✅ API Key armazenada em Secrets Manager (produção)

## 📈 Melhorias Futuras

- [x] Deploy na AWS (Elastic Beanstalk + RDS + EventBridge)
- [x] HTTPS com certificado SSL (ACM + Route53)
- [x] Domínio customizado
- [x] API Key para proteção de endpoints
- [ ] AWS WAF com rate limiting
- [ ] Retry automático de transferências falhadas
- [ ] Monitoramento com CloudWatch
- [ ] Alertas para erros críticos
- [ ] Cache de consultas frequentes

---

## 🚀 Deploy na AWS

### Arquitetura

```
CloudFlare (DNS) → Route53 (Hosted Zone)
                      ↓
              ACM Certificate (HTTPS)
                      ↓
         Application Load Balancer
                      ↓
         Elastic Beanstalk (Java 21)
                      ↓
              RDS PostgreSQL
                      
EventBridge (Scheduler) → ALB (gera invoices a cada 3h)
```

### Pré-requisitos

1. **AWS CLI** configurado
2. **Terraform** instalado (v1.0+)
3. **Domínio** registrado (Cloudflare ou outro)
4. **VPC** existente com subnets públicas e privadas
5. **Stark Bank** credentials (sandbox ou production)
6. **JAR** da aplicação buildado

### Configuração Inicial

#### 1. Build da aplicação
```bash
./gradlew clean bootJar
# Gera: build/libs/challenge-1.1.2.jar
```

#### 2. Configurar CAA Record no Cloudflare
Para permitir que a AWS emita certificados SSL:

1. Acesse o Cloudflare → DNS
2. Adicione um registro CAA:
   - **Type**: CAA
   - **Name**: `seu-dominio.com.br` (ou @ para root)
   - **Flags**: 0
   - **Tag**: issue
   - **Value**: `amazon.com`

#### 3. Gerar API Key
```bash
uuidgen
# Exemplo: 550e8400-e29b-41d4-a716-446655440000
```

#### 4. Configurar variáveis do Terraform
Edite `terraform/terraform.tfvars.prod`:

```hcl
environment         = "prod"
vpc_id              = "vpc-xxxxx"
private_subnet_ids  = ["subnet-xxxxx", "subnet-yyyyy"]
public_subnet_ids   = ["subnet-zzzzz", "subnet-wwwww"]
app_version         = "1.1.2"
starkbank_private_key_file = "/path/to/privateKey.pem"
starkbank_project_id = "seu-project-id"
api_key             = "uuid-gerado-acima"
```

#### 5. Configurar backend S3 (opcional)
Crie um bucket S3 para o state do Terraform:

```bash
aws s3 mb s3://seu-bucket-terraform-state --region us-east-1
```

Edite `terraform/backend-prod.hcl`:
```hcl
bucket = "seu-bucket-terraform-state"
key    = "stark-bank/terraform.tfstate"
region = "us-east-1"
```

### Deploy

#### 1. Inicializar Terraform
```bash
cd terraform
terraform init -backend-config=backend-prod.hcl
```

#### 2. Primeira execução (vai falhar - esperado!)
```bash
terraform apply -var-file=terraform.tfvars.prod
```

**⚠️ IMPORTANTE**: O primeiro `terraform apply` vai **falhar na validação do certificado ACM**. Isso é esperado!

#### 3. Configurar nameservers no Cloudflare
Após o erro, pegue os nameservers criados:

```bash
terraform output route53_nameservers
```

Exemplo de output:
```
ns-1234.awsdns-12.org
ns-5678.awsdns-34.com
ns-9012.awsdns-56.net
ns-3456.awsdns-78.co.uk
```

No Cloudflare:
1. Vá em DNS
2. Adicione 4 registros NS para o subdomínio:
   - **Type**: NS
   - **Name**: `stark-bank-challenge-api` (ou seu subdomínio)
   - **Value**: `ns-1234.awsdns-12.org` (repita para os 4 nameservers)

#### 4. Aguardar propagação DNS
```bash
# Verificar se os nameservers foram propagados
dig NS stark-bank-challenge-api.seu-dominio.com.br

# Deve retornar os nameservers da AWS
```

Aguarde 5-30 minutos para propagação completa.

#### 5. Segunda execução (sucesso!)
```bash
terraform apply -var-file=terraform.tfvars.prod
```

Agora o certificado será validado e a infraestrutura será criada com sucesso.

### Recursos Criados

- **ACM Certificate** - Certificado SSL para HTTPS
- **Route53 Hosted Zone** - Zona DNS para o subdomínio
- **RDS PostgreSQL** - Banco de dados (db.t4g.micro)
- **Elastic Beanstalk** - Aplicação Java (t3.small)
- **Application Load Balancer** - Balanceador com HTTPS
- **EventBridge Scheduler** - Gera invoices a cada 3 horas
- **Security Groups** - Controle de acesso
- **IAM Roles** - Permissões para EC2 e EventBridge
- **Secrets Manager** - Senha do banco de dados

### Verificação

#### 1. Health Check
```bash
curl https://stark-bank-challenge-api.seu-dominio.com.br/actuator/health
```

Resposta esperada:
```json
{
  "status": "UP"
}
```

#### 2. Swagger UI
Acesse: `https://stark-bank-challenge-api.seu-dominio.com.br/swagger-ui.html`

#### 3. Testar endpoint protegido
```bash
# Sem API Key - deve retornar 401
curl https://stark-bank-challenge-api.seu-dominio.com.br/api/v1/invoices/generate

# Com API Key - deve funcionar
curl -X POST \
  -H "X-API-Key: sua-api-key" \
  https://stark-bank-challenge-api.seu-dominio.com.br/api/v1/invoices/generate
```

#### 4. Verificar EventBridge
```bash
aws events list-rules --region us-east-1 --name-prefix prod-generate-invoices
```

### Logs

#### CloudWatch Logs
```bash
aws logs tail /aws/elasticbeanstalk/prod-stark-bank/var/log/eb-engine.log --follow
```

#### Logs da aplicação
```bash
aws elasticbeanstalk describe-environments \
  --environment-names prod-stark-bank \
  --query "Environments[0].CNAME" \
  --output text
```

### Custos Estimados (us-east-1)

| Recurso | Tipo | Custo/mês |
|---------|------|-----------|
| RDS PostgreSQL | db.t4g.micro | ~$15 |
| Elastic Beanstalk | t3.small | ~$15 |
| Application Load Balancer | - | ~$16 |
| Route53 Hosted Zone | - | $0.50 |
| ACM Certificate | - | Grátis |
| EventBridge | 2.160 invocações/mês | Grátis |
| **Total** | | **~$47/mês** |

### Destruir Infraestrutura

```bash
terraform destroy -var-file=terraform.tfvars.prod
```

### Troubleshooting

#### Certificado falhou (CAA_ERROR)
- Verifique se o registro CAA permite `amazon.com`
- Aguarde alguns minutos e tente novamente

#### DNS não resolve
- Verifique se os nameservers foram configurados corretamente no Cloudflare
- Aguarde propagação DNS (pode levar até 48h, geralmente 5-30min)

#### Aplicação não inicia
- Verifique logs no CloudWatch
- Confirme que o JAR foi buildado corretamente
- Verifique variáveis de ambiente no Beanstalk

#### EventBridge não dispara
- Verifique se a API Key está correta
- Confirme que o endpoint está acessível via HTTPS
- Verifique logs do EventBridge no CloudWatch

## 👤 Autor

Rafael Dias

## 📄 Licença

Este projeto foi desenvolvido como parte do desafio técnico da Stark Bank.

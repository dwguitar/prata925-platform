# Deploy AWS — Prata 925 (Sprint 12)

Guia para produção no Nordeste (latência baixa via CloudFront + sa-east-1).

## Arquitetura MVP prod

| Componente | Serviço AWS | Notas |
|------------|-------------|-------|
| API | EC2 t3.small ou ECS Fargate | Spring Boot JAR + systemd |
| PostgreSQL | RDS db.t4g.micro | Multi-AZ na escala |
| Redis | ElastiCache cache.t4g.micro | Cache catálogo + reservas |
| Mensageria | Amazon MQ (RabbitMQ) ou SQS | Migrar filas se necessário |
| Mídia | S3 + CloudFront | Imagens produtos |
| Secrets | Secrets Manager | JWT, MP, Silverbene |
| WAF | AWS WAF | Rate limit checkout/webhooks |

## Pré-requisitos

- Domínio (ex.: `loja.prata925.com.br`)
- Certificado ACM (HTTPS)
- Credenciais Mercado Pago produção
- Credenciais Silverbene API

## Variáveis de ambiente (API)

```bash
JWT_SECRET=<32+ chars>
DB_HOST=<rds-endpoint>
DB_PORT=5432
DB_NAME=prata925
DB_USER=prata925
DB_PASSWORD=<secret>
REDIS_HOST=<elasticache-endpoint>
RABBIT_HOST=<amazon-mq-endpoint>
MP_ACCESS_TOKEN=<prod>
MP_MOCK=false
SILVERBENE_API_KEY=<prod>
SILVERBENE_MOCK=false
CORS_ALLOWED_ORIGINS=https://loja.prata925.com.br,https://admin.prata925.com.br
```

## Deploy API (EC2)

```bash
cd backend
mvn -DskipTests package
scp target/prata925-platform.jar ec2-user@<ip>:/opt/prata925/
ssh ec2-user@<ip> 'sudo systemctl restart prata925'
```

## Frontend / Admin

Build estático servido via S3 + CloudFront ou Nginx na mesma EC2:

```bash
cd frontend && npm run build
cd ../admin && npm run build
# Sync dist/ para bucket ou /var/www/prata925/
```

## Go-to-market Nordeste

1. Meta/Google Ads geolocalizado RMR (CEP 50xxx–54xxx)
2. Pixel de conversão no checkout
3. Políticas LGPD publicadas na loja
4. Monitorar break-even: 29 pedidos/mês (`GET /api/v1/admin/ops/overview`)

## Rollback

- Manter último JAR em `/opt/prata925/releases/`
- `systemctl restart prata925` com versão anterior
- Flyway: migrations só forward — testar em staging antes

## Smoke pós-deploy

```bash
curl -sf https://api.loja.prata925.com.br/actuator/health
curl -sf https://api.loja.prata925.com.br/api/v1/catalog/collections
k6 run infra/k6/catalog-load.js -e BASE_URL=https://api.loja.prata925.com.br
```

# Runbook — Observabilidade Prata 925

## Endpoints

| Endpoint | Uso |
|----------|-----|
| `GET /actuator/health` | Liveness/readiness |
| `GET /actuator/prometheus` | Métricas scrape |
| `GET /api/v1/admin/ops/overview` | Dashboard ops (admin) |

## Sinais principais

### Operacional (verde)
- HTTP 5xx < 0.5%
- Fila RabbitMQ depth = 0
- Catalog sync status = `IDLE` ou `SUCCESS` recente
- Pedidos processando em < 30s p95

### Atenção (amarelo)
- 5xx entre 0.5% e 2%
- Fila > 10 mensagens por > 5 min
- Sync catálogo `RUNNING` > 15 min
- `lowStockProducts` > 5

### Crítico (vermelho)
- 5xx > 2% por 5 min
- Health down
- Webhook pagamento falhando (DLQ crescendo)
- Zero pedidos confirmados em 24h com tráfego normal

## Playbooks

### 1. Pico de 5xx
1. Verificar logs `ERROR` últimos 15 min
2. Checar conexão DB e RabbitMQ
3. Rollback deploy se correlacionado
4. Escalar instância EC2 se CPU > 80%

### 2. Sync catálogo travado
1. Admin → Catalog Sync → status
2. Se `RUNNING` stale: reiniciar worker ou POST sync novamente
3. Validar credenciais ERP/fornecedor

### 3. Pagamento não confirma
1. Admin → Pedidos → Reprocessar webhook
2. Conferir status no Mercado Pago (painel)
3. Verificar assinatura webhook e idempotency

## Logs estruturados

Campos esperados: `traceId`, `customerId`, `orderId`, `durationMs`, `status`.

## Alertas sugeridos (Prometheus/Grafana)

```promql
rate(http_server_requests_seconds_count{status=~"5.."}[5m])
  / rate(http_server_requests_seconds_count[5m]) > 0.02
```

## Contatos
- On-call: equipe platform
- Fornecedor catálogo: integração ERP
- Mercado Pago: suporte merchant

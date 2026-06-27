# Roadmap — Prata 925 Platform (12 sprints)

## Sprint 1 — Fundação
- Monorepo, OpenAPI contract-first, Spring Boot skeleton
- DynamoDB/Postgres local via Docker Compose
- CI básico (mvn verify + front builds)

## Sprint 2 — Catálogo
- Collections, products, search
- Seed de 3 coleções nordestinas
- Frontend: Home + CollectionPage + ProductPage

## Sprint 3 — Carrinho & sessão
- Guest cart (`pr_cart`) + merge no login
- Auth cookies HttpOnly (`pr_access` / `pr_refresh`)
- CartDrawer, CartPage

## Sprint 4 — Checkout
- Endereços, cotação de frete (Recife express)
- Create order + idempotency key
- CheckoutPage com fluxo endereço → frete → pagamento

## Sprint 5 — Pagamentos (mock → MP)
- PIX QR + cartão tokenizado (mock local)
- Webhook Mercado Pago stub
- Timeline de pedido

## Sprint 6 — Admin ops
- OpsDashboard (KPIs, break-even 29 pedidos/mês)
- CatalogSync trigger/status
- OrdersAdmin + reprocess webhook

## Sprint 7 — Observabilidade
- Métricas Prometheus, health checks
- Logs estruturados, alertas 5xx
- Runbook operacional

## Sprint 8 — Performance
- Cache catálogo, CDN imagens
- k6 load test (`infra/k6/catalog-load.js`)
- Lighthouse PWA ≥ 90

## Sprint 9 — Segurança
- Rate limit login/checkout
- CSP, CSRF cookies, audit admin
- Secrets via env (sem commit)

## Sprint 10 — Mensageria
- RabbitMQ: sync catálogo, e-mail transacional
- Dead-letter + retry webhook pagamento

## Sprint 11 — Mobile híbrido
- Capacitor 6 (Android/iOS)
- Deep links coleção/produto
- Push notifications (pedido enviado)

## Sprint 12 — Go-live Nordeste
- Deploy EC2 + Nginx
- Domínio, TLS, smoke produção
- Plano de contingência Black Friday

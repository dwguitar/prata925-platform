# Checklist de segurança — Prata 925

## Autenticação

- [x] JWT em cookies HttpOnly (`pr_access`, `pr_refresh`)
- [x] BCrypt para senhas
- [x] Rate limit em login/registro
- [ ] Rotação de `JWT_SECRET` em produção (Secrets Manager)

## Pagamentos (PCI)

- [x] Sem armazenamento de PAN — tokenização Mercado Pago
- [x] Webhooks idempotentes (`payment_webhook_events`)
- [ ] Validar assinatura webhook MP em produção

## API

- [x] CORS restrito por ambiente
- [x] Idempotency-Key em criação de pedido
- [x] Correlation-ID em requests
- [ ] CSP headers no Nginx/CloudFront

## Dados (LGPD)

- [ ] Política de privacidade publicada
- [ ] Endpoint exportação/exclusão de conta (backlog)
- [ ] DPA com fornecedores (Silverbene)

## CI/CD

- [x] Dependabot
- [x] OWASP Dependency-Check (informativo)
- [x] Semgrep (Java + TypeScript)
- [x] `npm audit` no CI

## OWASP Top 10 e-commerce

- [x] Injection — JDBC parametrizado
- [x] Broken Auth — cookies + refresh
- [x] Sensitive Data — HTTPS prod
- [x] SSRF — WebClient URLs fixas por config
- [ ] Pen test antes go-live (Sprint 11)

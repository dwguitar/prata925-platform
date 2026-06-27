# Prata 925 Platform

Monorepo da loja **Prata 925** — joias em prata 925 com identidade nordestina.

| Camada | Stack |
|--------|--------|
| Backend | Java 21, Spring Boot 3, Maven (`backend/`) |
| Loja (PWA) | React 19, Vite, Tailwind v4 (`frontend/` — :5173) |
| Admin | React 19, Vite, Tailwind v4 (`admin/` — :5174) |
| API | OpenAPI em `backend/src/main/resources/api/openapi.yaml` |

## Quick start

### 0. Infra local (PostgreSQL, Redis, RabbitMQ, MinIO, Prometheus, Grafana)

```bash
cd infra
docker compose up -d
```

| Serviço | URL |
|---------|-----|
| PostgreSQL | `localhost:5433` (db/user/pass: prata925) |
| Redis | `localhost:6379` |
| RabbitMQ UI | http://localhost:15672 (prata925/prata925) |
| MinIO | http://localhost:9001 (prata925/prata925secret) |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (admin/admin) |

### 1. Backend

```bash
cd backend
mvn spring-boot:run
```

API em `http://localhost:8080`. Cookies: `pr_access` / `pr_refresh` (auth), `pr_cart` (carrinho guest).

### 2. Loja (PWA)

```bash
cd frontend
npm install
npm run dev
```

Abre em `http://localhost:5173`. Proxy Vite encaminha `/api` → `:8080`.

### 3. Admin

```bash
cd admin
npm install
npm run dev
```

Abre em `http://localhost:5174`. Login padrão: `admin@prata925.local` / `admin123`.

### Build de produção

```bash
cd frontend && npm run build
cd ../admin && npm run build
cd ../backend && mvn verify
```

### Capacitor (Sprint 11 — mobile híbrido)

```bash
cd frontend
npm run build
npm run cap:add:android   # primeira vez
npm run cap:sync
npm run cap:android
```

## Estrutura

```
backend/          API Spring Boot
frontend/         Loja PWA + Capacitor
admin/            Dashboard operacional
backend/src/main/resources/api/   Contrato OpenAPI (fonte da verdade)
docs/             Roadmap, ADRs, runbooks
infra/k6/         Testes de carga
.github/          CI + Dependabot
```

## Coleções

- `nordestina-chic`
- `mar-conexao`
- `fe-tradicao`

## Documentação

- [Roadmap (12 sprints)](docs/ROADMAP.md)
- [ADR-001 Monolith modular](docs/ADR/001-monolith-modular.md)
- [Runbook observabilidade](docs/RUNBOOK-OBSERVABILIDADE.md)
- [Deploy AWS](infra/aws/DEPLOY.md)
- [Checklist segurança](docs/SECURITY-CHECKLIST.md)

## Testes de carga

```bash
k6 run infra/k6/catalog-load.js -e BASE_URL=http://localhost:8080
```

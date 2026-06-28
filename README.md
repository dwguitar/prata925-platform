# Prata 925 Platform

Monorepo da loja **Prata 925** — joias em prata 925 com identidade nordestina.

| Camada | Stack |
|--------|--------|
| Backend | Java 21, Spring Boot 3, Maven (`backend/`) |
| Loja (PWA) | React 19, Vite, Tailwind v4 (`frontend/` — :5173) |
| Admin | React 19, Vite, Tailwind v4 (`admin/` — :5174) |
| API | OpenAPI em `backend/src/main/resources/api/openapi.yaml` |

## Quick start

### Opção A — Stack completa (Docker)

```bash
docker compose up -d --build
```

| Serviço | URL |
|---------|-----|
| Loja (PWA) | http://localhost:8081 |
| Admin | http://localhost:8082 |
| API | http://localhost:8080 |
| Swagger | http://localhost:8080/swagger-ui.html |
| RabbitMQ UI | http://localhost:15672 (prata925/prata925) |
| MinIO | http://localhost:9001 |
| Grafana | http://localhost:3000 (admin/admin) |

Login admin: `admin@prata925.local` / `admin123`

### Opção B — Dev local (infra em Docker + apps nativas)

#### 0. Infra local (PostgreSQL, Redis, RabbitMQ, MinIO, Prometheus, Grafana)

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

#### 1. Backend

```bash
cd backend
mvn spring-boot:run
```

Perfil `local` (via Maven): sobe infra em `infra/docker-compose.yml` automaticamente.

**IDE / run a partir da raiz do repo:** use perfil `local` e working directory `prata925-platform`, ou defina:

```text
SPRING_PROFILES_ACTIVE=local
SPRING_DOCKER_COMPOSE_FILE=infra/docker-compose.yml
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
backend/          API Spring Boot (+ Dockerfile)
frontend/         Loja PWA + Capacitor (+ Dockerfile + nginx)
admin/            Dashboard operacional (+ Dockerfile + nginx)
docker-compose.yml Stack completa (raiz)
infra/            Compose só infra + Prometheus/Grafana
docs/             Roadmap, ADRs, runbooks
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

# ADR-001: Monolith modular

## Status
Aceito — Sprint 1

## Contexto
A Prata 925 precisa lançar rápido uma loja regional (Recife/Nordeste) com catálogo, checkout e admin ops, com equipe pequena e orçamento enxuto.

## Decisão
Adotar **monolith modular** em Spring Boot com camadas hexagonais (`domain` / `application` / `infrastructure`), frontends separados (PWA + admin) consumindo a mesma API REST.

## Consequências

### Positivas
- Deploy único do backend simplifica operação inicial
- Contrato OpenAPI compartilhado entre loja e admin
- Frontends independentes permitem cadência diferente (PWA vs dashboard)
- Migração futura para serviços (pagamentos, catálogo) via ports/adapters

### Negativas
- Escalabilidade horizontal exige extrair módulos quando tráfego crescer
- Build CI mais longo com backend + 2 SPAs

## Alternativas consideradas
1. **Microserviços desde o dia 1** — rejeitado por overhead operacional
2. **Backend-for-Frontend (BFF) por app** — adiado; proxy Vite suficiente em dev

## Revisão
Reavaliar na Sprint 8 se GMV ou filas RabbitMQ justificarem split de checkout/pagamentos.

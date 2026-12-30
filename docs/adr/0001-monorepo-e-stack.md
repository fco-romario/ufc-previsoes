# ADR 0001 · Monorepo com Spring Boot e Angular

- **Status:** aceita · 30/12/2026

## Contexto
Sistema pequeno, uma pessoa mantendo, backend e frontend evoluindo juntos.

## Decisão
- Um repositório com `backend/`, `frontend/` e `docs/`.
- Backend: **Java 21 + Spring Boot 4.2.1** (versão estável atual no Spring Initializr em 30/12/2026).
- Frontend: **Angular 22.3** (versão `latest` no npm em 30/12/2026), componentes standalone e signals.
- Node 22 (via nvm, sem trocar a versão global da máquina).

## Consequências
- Uma mudança de contrato altera back e front no mesmo commit.
- Java 21 é LTS; Spring Boot 4 exige Java 17+.

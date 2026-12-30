# ADR 0002 · H2 em desenvolvimento, PostgreSQL em produção, Flyway

- **Status:** aceita · 30/12/2026

## Contexto
O sistema precisa guardar eventos, lutas, previsões congeladas e resultados por anos.
O Docker não está rodando na máquina de desenvolvimento.

## Decisão
- Desenvolvimento e testes: **H2** em arquivo (`./data`) no dev e em memória nos testes, em modo de compatibilidade PostgreSQL.
- Produção: **PostgreSQL** (perfil `prod`, configurado por variáveis de ambiente).
- Schema só por **Flyway** (`db/migration`). `ddl-auto=validate`.

## Consequências
- As migrações usam SQL compatível com os dois bancos.
- Rodar com PostgreSQL de verdade só acontece no `docker-compose` (Fase 7).

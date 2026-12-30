# ADR 0005 · Sincronização agendada dentro do backend

- **Status:** aceita · 30/12/2026

## Decisão
- `@Scheduled` do Spring no próprio backend: calendário/card/lutadores/previsões a cada 6 h;
  resultados e congelamento a cada 10 min. Intervalos em `application.yml`.
- Também há `POST /api/sync` para rodar na hora.
- Cliente HTTP: `RestClient` do Spring, timeout de 10 s, limite simples de 4 requisições/s.

## Consequências
- Com mais de uma instância do backend, a sincronização rodaria em dobro. Para escalar, usar ShedLock ou um job externo (fora do MVP).

---
paths: ["backend/**"]
---
# Regras do backend

- Pacotes direto na raiz `com.ufcprevisoes`: `controllers`, `services`, `repositories`, `entities`, `dtos`, `mappers`, `exceptions`, `config`, `sources` (conectores de dados), `prediction` (modelo e mercados). Não criar `shared/`.
- Controller só recebe, valida e delega. Regra de negócio fica em service. Nunca expor entidade: sempre DTO (`record`).
- Conectores externos implementam `FightDataSource`. Nenhum service chama HTTP direto.
- Schema só por migração Flyway nova (`V<n>__descricao.sql`). Nunca editar migração já commitada.
- Previsão com `frozenAt` preenchido é imutável.
- Erros: lançar exceção de `exceptions/` e deixar o `GlobalExceptionHandler` devolver `ProblemDetail`, com mensagem em português.
- Datas em `Instant` (UTC). Conversão para horário de Brasília só no frontend.

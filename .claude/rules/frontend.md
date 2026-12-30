---
paths: ["frontend/**"]
---
# Regras do frontend

- Componentes standalone, `ChangeDetectionStrategy.OnPush`, `inject()` em vez de construtor.
- Estado em signals (`signal`, `computed`). Sem NgRx.
- Control flow novo: `@if`, `@for` (com `track`), `@switch`.
- Estrutura: `core/` (serviços, modelos), `features/<tela>/`, `shared/` (componentes reutilizados).
- Visual: copiar classes e variáveis de cor do protótipo (`docs/referencia/`). Não adicionar biblioteca de UI.
- Textos em português. Datas exibidas no horário de Brasília (`America/Sao_Paulo`).
- Mercados vêm prontos da API: o front não recalcula probabilidades.

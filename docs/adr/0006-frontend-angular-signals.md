# ADR 0006 · Frontend Angular standalone com signals, mesmo visual do protótipo

- **Status:** aceita · 30/12/2026

## Decisão
- Componentes standalone, novo control flow (`@if`, `@for`), estado em signals.
- CSS próprio, copiado do protótipo (variáveis de cor, cartões, abas, selos). Sem biblioteca de UI.
- "Minhas apostas" no `localStorage`, com chave por evento.
- Os mercados chegam prontos da API; o front só exibe, filtra e monta o cupom.

## Consequências
- Visual idêntico ao protótipo aprovado pelo usuário.
- Sem dependências extras de UI para manter atualizadas.

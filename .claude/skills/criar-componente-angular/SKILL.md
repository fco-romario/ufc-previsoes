---
name: criar-componente-angular
description: Cria um componente Angular standalone seguindo o visual do protótipo. Use quando pedirem uma tela, cartão, painel ou componente novo no frontend.
---
# Criar componente Angular

1. Confira em `docs/specs/05-telas.md` o que o componente mostra e seus estados (carregando, vazio, erro).
2. Gere em `features/<tela>/` ou `shared/` (standalone, OnPush, `inject()`).
3. Estado com signals; dados da API via `ApiService`.
4. Estilo: reutilize as classes globais copiadas do protótipo antes de criar CSS novo.
5. Teste a lógica (sem DOM quando possível).
6. Rode `npm test` e abra a tela no navegador (porta 4300) para usar de verdade.

---
name: criar-endpoint
description: Cria um endpoint REST completo no backend (contrato, DTO, service, controller, testes). Use quando pedirem um endpoint novo ou uma rota nova da API.
---
# Criar endpoint

1. Atualize `docs/specs/04-api.yaml` com rota, parâmetros, respostas e erros. Mostre a mudança.
2. Crie os DTOs como `record` em `dtos/` (entrada com Bean Validation).
3. Regra de negócio em `services/`, com teste unitário (JUnit 5 + Mockito).
4. Controller em `controllers/`, só delegando. Erros via exceções de `exceptions/`.
5. Teste de integração `*IT` com MockMvc cobrindo sucesso, 400 e 404 quando couber.
6. Rode `mvn verify` e chame o endpoint de verdade (`curl`).
7. Atualize `docs/PROGRESSO.md`.

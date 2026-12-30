# Progresso

Roteiro da skill `config-project-fullstack`, adaptado para o sistema de previsões do UFC.
Executado em modo contínuo (sem pausa entre passos) a pedido do usuário em 30/12/2026.

Legenda: `[x]` feito e verificado · `[~]` feito, mas não verificado por completo · `[ ]` pendente · `[-]` pulado

## Fase 0 · Fundamentos
- [x] 0.1 Modelo de trabalho com IA (explicado na conversa)
- [x] 0.2 Peças de configuração da IA (explicado na conversa)

## Fase 1 · Especificação (30/12/2026)
- [x] 1.1 Visão: `docs/specs/01-visao.md`
- [x] 1.2 Requisitos funcionais: `docs/specs/02-requisitos.md` (RF-01 a RF-11, 28 critérios de aceite)
- [x] 1.3 Requisitos não funcionais: mesmo arquivo (RNF-01 a RNF-11)
- [x] 1.4 Domínio: `docs/specs/03-dominio.md`
- [x] 1.5 Contrato da API: `docs/specs/04-api.yaml`
- [x] 1.6 Telas: `docs/specs/05-telas.md`
- [x] 1.7 ADRs 0001 a 0006: `docs/adr/`
- [x] 1.8 Tasks: `docs/specs/06-tasks.md`

Decisões tomadas pelo usuário-padrão (modo contínuo):
- Fonte única e gratuita: API pública (não documentada) da ESPN. Os formatos foram conferidos ao vivo antes da spec. O ufc.com.br ficou de fora: não tem API e exigiria raspar HTML.
- Modelo v1: regressão logística com pesos manuais + odds da DraftKings (via ESPN) quando existem (65% odds, 35% estatística). Motivo: as odds de mercado são o melhor preditor gratuito disponível.

## Fase 2 · Ambiente e repositório
- [x] 2.1 Pré-requisitos: Java 21, Maven 3.9.16, Node 22 via PATH (o Node global é 10 e não foi alterado), Docker 29 instalado, daemon parado
- [x] 2.2 Repositório, `.gitignore`, `.editorconfig`, `.gitattributes`, README
- [x] 2.3 Fluxo de Git: Conventional Commits em português, commits locais, sem push

## Fase 3 · IA no projeto
- [x] 3.1 `CLAUDE.md` da raiz
- [-] 3.2 `CLAUDE.md` por módulo: pulado; as rules com `paths` já separam backend e frontend
- [x] 3.3 Rules: `.claude/rules/` (backend, frontend, testes, git)
- [x] 3.4 Skills: `criar-endpoint`, `criar-componente-angular`
- [x] 3.5 Permissões e hook de formatação (`.claude/settings.json`, `.claude/hooks/format.js`)
- [x] 3.6 Subagent `revisor` (opcional, criado)

## Fase 4 · Backend
- [x] 4.1 Projeto Spring Boot 4.2.1 + Java 21
- [x] 4.2 Pacotes conforme `.claude/rules/backend.md`
- [x] 4.3 Migrações `V1__init.sql`, `V2__add_predicted_code.sql` e entidades
- [x] 4.4 Repositories
- [x] 4.5 DTOs (records)
- [x] 4.6 Services: modelo, mercados, textos, sincronização, congelamento, avaliação + testes
- [x] 4.7 Controllers + testes de integração (`ApiIT`, `SyncServiceIT`, `SyncDisabledIT`)
- [x] 4.8 `GlobalExceptionHandler` com Problem Details em português
- [x] 4.9 CORS (só a origem do front) e Swagger em `/swagger-ui.html`
- [x] 4.10 Revisão: código comparado com spec, ADRs e rules. Achado e corrigido: estatística da ESPN com linhas zeradas diluía as médias (teste `linhasZeradasNaoDiluemAsMedias`); `@Transactional` saiu do controller e foi para o service

Verificação: `mvn verify` com 48 testes, 0 falhas (surefire + failsafe). Rodado contra a ESPN real:
4 eventos, 49 lutas, 98 lutadores e 49 previsões sincronizados.

## Fase 5 · Frontend
- [x] 5.1 Angular 22.3 (standalone, zoneless, SCSS, strict)
- [x] 5.2 Porta 4300, proxy `/api` → 8080, Prettier
- [x] 5.3 Modelos e `ApiService`
- [x] 5.4 Estado com signals: `BetSlipStore` (cupom salvo por evento no navegador)
- [x] 5.5 Telas: Eventos, Evento, Desempenho
- [-] 5.6 Formulário: não se aplica (o sistema não tem cadastro; os dados vêm da ESPN)
- [x] 5.7 Estados: carregando, vazio, erro com "Tentar de novo", 404 "Evento não encontrado"
- [x] 5.8 Estilo copiado do protótipo (`src/styles.scss`)
- [x] 5.9 Testes: 18 (Vitest), lógica do cupom e das melhores escolhas sem DOM, `ApiService` com `HttpTestingController`
- [x] 5.10 Revisão contra spec e rules. Divergência registrada na spec: a aba Estatísticas usa os números da ESPN (por luta) no lugar das médias por minuto do ufc.com.br

## Fase 6 · Integração e qualidade
- [~] 6.1 Teste ponta a ponta manual (Chrome headless dirigido por CDP, com capturas). Verificado: lista de eventos, destaque, abrir análise, 14 lutas, índice, abas, "+ Apostar", troca no mesmo mercado, aviso de mesma luta, recarregar mantém o cupom, limpar, filtros e "mais próximas", 404, desempenho vazio, botão flutuante em 800 px, nenhum erro no console.
  **Não visto na tela:** luta encerrada com faixa de resultado e selos "Acertou/Errou" (CA-07.3) e tabela de desempenho com dados (CA-10.1). Ainda não houve evento encerrado; a lógica está coberta pelos testes do backend (`SyncServiceIT.registraResultadoEAvaliaAcertos`). Conferir depois de 16/01/2027.
- [-] 6.2 E2E automatizado: opcional, não feito
- [x] 6.3 Formatação: `prettier --check` sem pendências
- [x] 6.4 Revisão de segurança: sem segredos no repositório (senha do banco via `.env`, ignorado); CORS restrito; console H2 e Swagger desligados em produção; `POST /api/sync` desligado em produção (RNF-11, teste `SyncDisabledIT`); User-Agent genérico para a ESPN; containers sem root

## Fase 7 · Entrega
- [~] 7.1 Containers: `backend/Dockerfile`, `frontend/Dockerfile` + `nginx.conf`, `docker-compose.yml` com PostgreSQL. Só a sintaxe do compose foi validada: **o daemon do Docker estava parado, as imagens nunca foram construídas e a migração nunca rodou num PostgreSQL de verdade**
- [~] 7.2 CI: `.github/workflows/ci.yml` (backend `mvn verify`; frontend prettier, testes e build). **Não verificado:** o repositório não tem remoto
- [x] 7.3 README atualizado
- [x] 7.4 Retrospectiva: `docs/retrospectiva.md`

## Critérios de aceite (28)
Cobertos por teste automatizado ou pelo uso no navegador: 26. Pendentes de evento real: CA-07.3 e CA-10.1 (com dados).

## Estado atual e próximos passos (atualizado em 30/12/2026)
- Commits locais na `main`. **Ainda sem remoto:** criar `github.com/fco-romario/ufc-previsoes` vazio (sem README) e então `git remote add origin ...` + `git push -u origin main`. O `gh` não está instalado nesta máquina.
- Publicação online: pendente; depende de o usuário escolher a hospedagem (Render, Railway, Fly.io...).
- Depois de 16/01/2027: conferir CA-07.3 e CA-10.1 com o evento encerrado.
- Docker: validar `docker compose up --build` quando o daemon estiver ligado.
- Para testar localmente com pouca memória: backend com `mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx384m"`; frontend com `npm run build` e um servidor estático com proxy de `/api` (o `ng serve` caiu por falta de memória).

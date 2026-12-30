# UFC Previsões

Sistema que busca sozinho os próximos eventos do UFC, gera previsões por tipo de aposta,
congela a previsão quando o evento começa, registra os resultados e mede a taxa de acerto.

> As chances são estimativas de um modelo estatístico. Não são garantia de resultado. Aposte com responsabilidade.

- Especificação: [`docs/specs/`](docs/specs/) · Decisões: [`docs/adr/`](docs/adr/) · Progresso: [`docs/PROGRESSO.md`](docs/PROGRESSO.md)
- Protótipo de referência (visual e funcionalidade): [`docs/referencia/prototipo-ufc-dallas-2027.html`](docs/referencia/prototipo-ufc-dallas-2027.html)

## Pré-requisitos

| Ferramenta | Versão usada | Observação |
|---|---|---|
| JDK | 21 | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| Node | 22 | Angular 22 não roda no Node 10. Com nvm-windows, rode os comandos do front com o Node 22 no PATH (ver abaixo), sem trocar a versão global |
| Git | 2.4x+ | nome e e-mail configurados |
| Docker | opcional | só para `docker compose` com PostgreSQL |

Portas: backend **8080**, frontend **4300** (a 4200 costuma estar ocupada por outros projetos).

## Como rodar

Backend (H2 em arquivo, sincroniza com a ESPN ao subir):
```bash
cd backend
mvn spring-boot:run
```
- API: http://localhost:8080/api/events
- Swagger: http://localhost:8080/swagger-ui.html
- Sincronizar agora: `curl -X POST http://localhost:8080/api/sync`

Frontend:
```bash
cd frontend
# Git Bash, sem mudar o Node global:
export PATH="$APPDATA/nvm/v22.23.1:$PATH"
npm install
npm start          # http://localhost:4300 (proxy /api -> 8080)
```

Tudo em containers (PostgreSQL + backend + frontend em http://localhost:8081):
```bash
cp .env.example .env    # troque a senha do banco
docker compose up --build
```
> Os arquivos Docker e a CI (`.github/workflows/ci.yml`) ainda não foram executados de verdade: veja `docs/PROGRESSO.md`.

Em produção (perfil `prod`) o Swagger, o console H2 e o `POST /api/sync` ficam desligados; a sincronização roda só pelo agendador.

## Testes
```bash
cd backend && mvn verify                 # 48 testes (unitários + *IT no Failsafe)
cd frontend && npm test -- --watch=false  # 18 testes (Vitest)
```
Com pouca memória livre, limite a heap dos testes: `mvn verify -DargLine="-Xmx384m"`.

## Contribuição

- Branches: `main` sempre estável; trabalho em `feat/<assunto>` ou `fix/<assunto>`.
- Commits: Conventional Commits em português. Ex.: `feat(sync): congela previsões quando o evento começa`.
- Commits pequenos, um assunto por commit. PR quando houver repositório remoto.
- Mudou comportamento? Atualize a spec em `docs/specs/` antes do código.

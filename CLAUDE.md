# UFC Previsões

Busca os próximos eventos do UFC na ESPN, gera previsões por tipo de aposta, congela a previsão
no início do evento, registra resultados e mede a taxa de acerto.

## Stack
- `backend/`: Java 21, Spring Boot 4.2.1, JPA, Flyway, H2 (dev/test), PostgreSQL (prod).
- `frontend/`: Angular 22, standalone, signals, SCSS próprio.
- `docs/specs/`: fonte da verdade (SDD). `docs/adr/`: decisões. `docs/PROGRESSO.md`: andamento.

## Comandos
- Backend: `cd backend && mvn verify` (testes) · `mvn spring-boot:run` (porta 8080).
- Frontend (Git Bash): `export PATH="$APPDATA/nvm/v22.23.1:$PATH"` antes de `npm test` / `npm start` (porta 4300).
  Nunca trocar a versão global do Node (`nvm use`): outros projetos da máquina dependem dela.
- Máquina com pouca memória livre: se a JVM dos testes cair, use `mvn verify -DargLine="-Xmx384m"`.
  Se o `ng serve` cair, rode `npm run build` e sirva `dist/frontend/browser` com proxy de `/api`.

## Regras de trabalho
- No início de cada sessão, leia `docs/PROGRESSO.md` (seção "Estado atual e próximos passos") para saber onde o trabalho parou. Ao terminar uma etapa, atualize essa seção.
- Spec antes do código: comportamento novo ou diferente → atualizar `docs/specs/` primeiro.
- Visual e funcionalidade seguem `docs/referencia/prototipo-ufc-dallas-2027.html`.
- Toda mudança vem com teste. Testes do backend não usam rede: JSON real da ESPN em `backend/src/test/resources/espn/`.
- Regras detalhadas em `.claude/rules/`. Procedimentos em `.claude/skills/`.
- Interface e mensagens em português do Brasil; código, tabelas e API em inglês.

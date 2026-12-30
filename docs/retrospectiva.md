# Retrospectiva (30/12/2026)

## O que funcionou
- **Olhar os dados reais antes da spec.** Os endpoints da ESPN foram consultados ao vivo e os JSON salvos em `backend/src/test/resources/espn/`. Os testes do conector rodam sem rede e a spec não inventou campos.
- **Mercados prontos na API.** O front só exibe; não há duas implementações da mesma conta para divergir.
- **Relógio injetável (`Clock`).** O teste de congelamento avança o tempo sem esperar o evento.
- **Usar a tela de verdade.** O passeio no navegador pegou detalhes que os testes não pegam (ex.: o `<aside>` do cupom precisava ser filho direto da grade).

## O que deu problema
- **Médias erradas da ESPN.** A tabela de estatísticas traz linhas zeradas para lutas sem dados; a média caía pela metade. Só apareceu ao conferir as previsões reais (Kazama com 1,3 golpe por luta). Corrigido com teste.
- **Banco H2 compartilhado entre contextos de teste.** Duas classes `@SpringBootTest` com contextos diferentes usavam o mesmo banco em memória. Resolvido com nome aleatório por contexto.
- **Pouca memória na máquina (~0,6 a 0,9 GB livres).** O `ng serve` e a JVM dos testes chegaram a cair por falta de memória. Contorno: servir a build e limitar a heap dos testes (`-DargLine="-Xmx384m"`).

## Mudanças no contexto da IA
- `CLAUDE.md`: novo item sobre pouca memória (testes com heap limitada e build servida no lugar do `ng serve`).
- `.claude/rules/testes.md` já exigia "bug corrigido = teste que reproduz"; a regra foi aplicada na correção das médias.

## Próximos passos sugeridos
1. Depois de 16/01/2027, abrir o evento encerrado e conferir faixa de resultado, selos "Acertou/Errou" e a tela de Desempenho.
2. Subir o Docker e rodar `docker compose up --build` para validar PostgreSQL e as imagens.
3. Criar o repositório remoto para a CI rodar.
4. Com algumas dezenas de lutas avaliadas, recalibrar os pesos do modelo (v2) usando a própria taxa de acerto.

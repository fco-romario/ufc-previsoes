# 02 · Requisitos

## Requisitos funcionais

### RF-01 · Sincronizar próximos eventos
Como dono do sistema, quero que os próximos eventos do UFC sejam buscados sozinhos, para não cadastrar nada à mão.

- **CA-01.1** Dado que a ESPN lista eventos futuros no calendário, quando a sincronização roda, então os próximos 4 eventos são salvos com nome, data, local e status.
- **CA-01.2** Dado um evento já salvo, quando a sincronização roda de novo, então ele é atualizado e não duplicado (chave: id da ESPN).
- **CA-01.3** Dado que a ESPN está fora do ar, quando a sincronização roda, então o erro é registrado no log e os dados salvos continuam intactos.

### RF-02 · Sincronizar card e lutadores
- **CA-02.1** Dado um evento futuro, quando a sincronização roda, então todas as lutas do card são salvas com os dois lutadores, categoria de peso, número de rounds e ordem no card.
- **CA-02.2** Dado um lutador do card, quando a sincronização roda, então são salvos: nome, apelido, país, foto, cartel, idade, altura, envergadura, base, vitórias e derrotas por nocaute e por finalização, médias de golpes, quedas e finalizações por luta e o resultado das últimas 3 lutas.
- **CA-02.3** Dado que uma luta saiu do card na ESPN, quando a sincronização roda, então ela é marcada como cancelada e deixa de aparecer na tela.

### RF-03 · Gerar previsão
- **CA-03.1** Dado uma luta com os dois lutadores sincronizados, quando a sincronização termina, então existe uma previsão com a chance de cada lutador vencer por nocaute, finalização e decisão (soma = 100%) e a distribuição do round de término.
- **CA-03.2** Dado uma previsão, quando ela é exibida, então os mercados vencedor, método, total de rounds (1.5 e 2.5; e 3.5 e 4.5 em lutas de 5 rounds), decisão e round da vitória são calculados a partir dela, sem contradição entre si.
- **CA-03.3** Dado que a ESPN tem odds para a luta, quando a previsão é gerada, então a chance de vitória combina o modelo com as odds (ADR 0004).
- **CA-03.4** Dado uma previsão, quando ela é exibida, então cada tipo de aposta tem uma avaliação em texto gerada a partir dos dados.

### RF-04 · Congelar previsão
- **CA-04.1** Dado um evento cuja hora de início já passou, quando a sincronização roda, então todas as previsões do evento ficam congeladas, com data e hora.
- **CA-04.2** Dado uma previsão congelada, quando a sincronização roda, então ela não é recalculada.

### RF-05 · Registrar resultado
- **CA-05.1** Dado uma luta encerrada na ESPN, quando a sincronização de resultados roda, então são salvos vencedor (ou empate/sem resultado), método (nocaute, finalização, decisão, outro), round e tempo.
- **CA-05.2** Dado que todas as lutas de um evento terminaram, então o evento fica com status "encerrado".

### RF-06 · Avaliar acerto
- **CA-06.1** Dado uma luta com resultado e previsão congelada, então cada mercado é avaliado como acerto ou erro usando a opção mais provável da previsão.
- **CA-06.2** Dado uma luta sem previsão congelada (ex.: cadastrada depois do início), então ela não entra na taxa de acerto.
- **CA-06.3** Dado empate ou "sem resultado", então os mercados de vencedor, método e round da vitória não são avaliados; total de rounds e decisão são avaliados.

### RF-07 · Tela do evento
- **CA-07.1** Dado um evento, quando abro a tela, então vejo as lutas separadas por card principal e preliminares, com foto, nome, cartel e país de cada lutador, igual ao protótipo.
- **CA-07.2** Dado uma luta, quando clico numa aba (Vencedor, Método de vitória, Total de rounds, Vai para a decisão?, Round da vitória, Estatísticas), então vejo as opções com chance, odd justa e avaliação.
- **CA-07.3** Dado uma luta encerrada, então vejo o resultado e, em cada mercado, se a previsão acertou.

### RF-08 · Minhas apostas
- **CA-08.1** Dado uma opção, quando clico em "+ Apostar", então ela aparece na lista da direita com miniatura, tipo, opção, chance e odd justa.
- **CA-08.2** Dado uma opção já na lista, quando escolho outra do mesmo tipo e mesma luta, então ela substitui a anterior; clicando de novo na mesma, ela sai.
- **CA-08.3** Dado que recarrego a página, então a lista continua lá (salva no navegador, por evento).

### RF-09 · Melhores escolhas
- **CA-09.1** Dado um evento, então a lista da esquerda mostra só as opções com 75% ou mais, a mais segura de cada luta (filtro "Todos") ou de cada luta por tipo.
- **CA-09.2** Dado um filtro de tipo sem nenhuma opção de 75%, então aparece o aviso e as 3 mais próximas, marcadas como tal.

### RF-10 · Desempenho
- **CA-10.1** Dado previsões avaliadas, quando abro "Desempenho", então vejo, por tipo de aposta, quantas previsões foram avaliadas, quantas acertaram e a porcentagem.
- **CA-10.2** Dado que não há nenhuma luta avaliada, então vejo um aviso de que ainda não há dados.

### RF-11 · Lista de eventos
- **CA-11.1** Quando abro o sistema, então vejo os próximos eventos e os encerrados, com data e local; o próximo evento fica em destaque.

## Requisitos não funcionais

| Id | Requisito |
|---|---|
| RNF-01 | Idioma da interface e das mensagens de erro: português do Brasil. Código, tabelas e API em inglês. |
| RNF-02 | Sincronização de calendário a cada 6 horas; de resultados a cada 10 minutos. Os intervalos ficam em configuração. |
| RNF-03 | Requisições à ESPN com timeout de 10 s, no máximo 4 por segundo, e identificação genérica (sem dados pessoais). |
| RNF-04 | Falha numa fonte de dados nunca apaga dados salvos. |
| RNF-05 | Erros da API no formato Problem Details (RFC 9457). |
| RNF-06 | Tela do evento carrega em até 2 s com o backend local. |
| RNF-07 | Navegadores: Chrome, Edge e Firefox atuais. Layout responsivo nas larguras do protótipo (1250 px e 1000 px). |
| RNF-08 | Banco: H2 em desenvolvimento e testes; PostgreSQL em produção. Schema só por migração Flyway. |
| RNF-09 | Sem segredos no repositório. |
| RNF-10 | Aviso visível de que as chances são estimativas e de jogo responsável. |
| RNF-11 | Em produção o endpoint de sincronização manual (`POST /api/sync`) fica desligado: só o agendador sincroniza, para ninguém de fora disparar centenas de chamadas à ESPN. |

## Definition of Done
Uma tarefa está pronta quando:
1. segue a spec (ou a spec foi atualizada antes);
2. tem testes e eles passam (`mvn verify` / `ng test`);
3. foi usada de verdade (endpoint chamado ou tela aberta);
4. `docs/PROGRESSO.md` foi atualizado.

# 06 · Plano de implementação

Cada tarefa aponta para os requisitos que atende. Ordem = ordem de execução.

## Backend
| # | Tarefa | Requisitos |
|---|---|---|
| B1 | Gerar projeto Spring Boot 4.2.1 (Web, Validation, JPA, H2, PostgreSQL, Flyway, Actuator) + springdoc | ADR 0001 |
| B2 | Migração `V1__init.sql` (event, fighter, fight, prediction, prediction_evaluation) e entidades JPA | 03-dominio |
| B3 | Repositories | 03-dominio |
| B4 | Conector ESPN: `FightDataSource`, `EspnClient` (RestClient, timeout, limite), parsers + testes com JSON real salvo | RF-01, RF-02, RF-05, ADR 0003 |
| B5 | `PredictionModel` v1 + testes (soma 100%, simetria, odds) | RF-03, ADR 0004 |
| B6 | `MarketCalculator` (mercados derivados) + testes com os números do protótipo | RF-03 CA-03.2 |
| B7 | `ReasonGenerator` (avaliações em texto) + testes | RF-03 CA-03.4 |
| B8 | `SyncService` (calendário, card, lutadores, previsões, congelamento, resultados) + testes | RF-01, RF-02, RF-04, RF-05 |
| B9 | `EvaluationService` (acerto por mercado) + testes | RF-06 |
| B10 | Agendamento (`@Scheduled`) configurável | RNF-02, ADR 0005 |
| B11 | DTOs, mappers e controllers (`/api/events`, `/api/events/{id}`, `/api/performance`, `/api/sync`) + testes de integração | 04-api |
| B12 | Erros Problem Details, CORS, Swagger | RNF-05 |

## Frontend
| # | Tarefa | Requisitos |
|---|---|---|
| F1 | Gerar projeto Angular 22 (standalone, routing, SCSS, strict), proxy `/api`, porta 4300 | ADR 0006 |
| F2 | Models e `ApiService` | 04-api |
| F3 | Estilos globais copiados do protótipo | 05-telas |
| F4 | Tela Eventos | RF-11 |
| F5 | Tela Evento: cartões, abas, resumo, estatísticas, resultado e acertos | RF-07 |
| F6 | Minhas apostas (store com signals + localStorage) | RF-08 |
| F7 | Melhores escolhas | RF-09 |
| F8 | Tela Desempenho | RF-10 |
| F9 | Testes (service, store de apostas, melhores escolhas, componentes) | DoD |

## Integração e entrega
| # | Tarefa |
|---|---|
| I1 | Subir back + front e percorrer os critérios de aceite com dados reais da ESPN |
| I2 | Dockerfiles + `docker-compose.yml` com PostgreSQL |
| I3 | GitHub Actions (build e testes) |
| I4 | README, PROGRESSO, retrospectiva |

# ADR 0003 · Fonte de dados: API pública da ESPN, atrás de um conector

- **Status:** aceita · 30/12/2026

## Contexto
O usuário pediu fontes gratuitas. Opções avaliadas:

| Fonte | Custo | Prós | Contras |
|---|---|---|---|
| API não documentada da ESPN | grátis, sem chave | JSON; calendário, card, resultado com método, round e tempo; perfil, cartel por método e estatísticas por luta | pode mudar sem aviso |
| ufc.com.br (HTML) | grátis | estatísticas por minuto | raspagem de HTML frágil; páginas com dados contraditórios (vimos no protótipo) |
| ufcstats.com | grátis | base histórica completa | bloqueia acesso automático (Cloudflare) |
| API-Sports / SportsData.io | pago | estável | descartado: o usuário pediu grátis |
| Google | — | — | sem API pública para resultados; raspar viola os termos |

Endpoints conferidos em 30/12/2026:
- `site.api.espn.com/apis/site/v2/sports/mma/ufc/scoreboard` (calendário e evento atual) e `?dates=AAAAMMDD`
- `sports.core.api.espn.com/v2/sports/mma/leagues/ufc/events/{e}/competitions/{c}` (ordem no card, segmento)
- `.../competitions/{c}/status` (resultado: `kotko`, `submission`, `decision`...)
- `.../competitions/{c}/odds` (odds, quando publicadas)
- `site.web.api.espn.com/apis/common/v3/sports/mma/athletes/{id}` (perfil e cartel por método) e `/stats` (estatísticas por luta)
- `sports.core.api.espn.com/v2/sports/mma/athletes/{id}/eventlog` (histórico de lutas)

## Decisão
Usar só a ESPN na v1, atrás da interface `FightDataSource`. Qualquer outra fonte entra como
nova implementação dessa interface, sem mexer em serviços, banco ou telas.

## Consequências
- Testes usam respostas reais da ESPN salvas em `src/test/resources/espn/` (sem rede).
- Se a ESPN mudar o formato, só o conector quebra; os dados salvos continuam.
- As estatísticas são por luta (não por minuto como no ufc.com.br).

# ADR 0004 · Modelo de previsão v1: estatístico + odds de mercado

- **Status:** aceita · 30/12/2026

## Contexto
O usuário pediu a opção gratuita com maior precisão. Opções:

| Opção | Precisão esperada | Custo | Observação |
|---|---|---|---|
| Fórmula estatística | moderada | grátis | transparente; precisa calibrar |
| Odds de mercado | a mais alta entre fontes públicas | grátis quando a ESPN publica | já embutem lesões, campo de treino, notícias |
| Machine learning | alta, se houver histórico grande | grátis, mas exige base histórica | não temos a base: ufcstats bloqueia; ESPN exigiria milhares de chamadas |
| LLM via API | similar à fórmula | pago por evento | descartado: o usuário pediu grátis |

## Decisão
**Modelo v1 = regressão logística com pesos definidos à mão + mistura com as odds.**

1. Chance de vitória pelo modelo: `pA = 1 / (1 + e^(−s))`, com `s` = soma ponderada das diferenças entre A e B:
   taxa de vitórias suavizada (peso 2,0), forma nas 3 últimas (0,6), idade (0,3 por 5 anos), envergadura (0,15 por 10 cm),
   resistência a nocaute (1,0), poder × queixo do rival (1,5), finalização × defesa do rival (1,5),
   golpes por luta (0,3 por 20 golpes), precisão (1,0), quedas por luta (0,15), experiência (0,3 × ln).
   Resultado limitado a 8%–92%.
2. Com odds: `pA = 0,65 × odds + 0,35 × modelo` (odds sem a margem da casa).
3. Método: 60% pelo jeito que o lutador vence + 40% pelo jeito que o rival perde, com prioris do UFC
   (KO 32%, finalização 19%, decisão 49%) e ajuste por categoria (pesado mais nocaute, mosca e feminino menos).
4. Round de término: distribuição base por número de rounds, antecipada para categorias pesadas.

## Consequências
- Tudo é calculado no backend (`PredictionModel`), com versão (`v1`) salva em cada previsão.
- A tela de desempenho mede a precisão real; com dados acumulados, os pesos serão recalibrados (v2) ou um modelo de ML será treinado.
- As avaliações em texto são geradas por regras a partir dos mesmos números (sem LLM).

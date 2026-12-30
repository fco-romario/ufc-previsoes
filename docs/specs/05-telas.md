# 05 · Telas e fluxos

Referência visual: `docs/referencia/prototipo-ufc-dallas-2027.html`. Mesmas cores (tema escuro),
fontes, tamanhos, cartões, abas, barras e selos. O que muda é só a origem dos dados (API).

## Layout geral
```
┌───────────── topo: "UFC Previsões"  [Eventos] [Desempenho] ─────────────┐
│ lateral esquerda │          conteúdo (máx. 1100 px)         │ lateral direita │
│ (só na tela do   │                                          │ (só na tela do  │
│  evento)         │                                          │  evento)        │
└──────────────────┴──────────────────────────────────────────┴─────────────────┘
```
Quebras iguais ao protótipo: ≥ 1250 px três colunas; 1000–1249 px melhores escolhas no topo
e minhas apostas à direita; < 1000 px uma coluna e botão flutuante "Minhas apostas".

## Tela 1 · Eventos (`/eventos`, rota inicial)
- Cartão de destaque do **próximo evento**: nome, data/hora em horário de Brasília, local, luta principal, nº de lutas, botão "Ver análise".
- Lista "Próximos eventos" e lista "Eventos encerrados" (nome, data, local, status).
- Estados: carregando ("Carregando eventos..."), vazio ("Nenhum evento encontrado. A sincronização roda a cada 6 horas."), erro ("Não foi possível carregar os eventos." + botão "Tentar de novo").

## Tela 2 · Evento (`/eventos/:id`)
Igual ao protótipo:
- Cabeçalho: nome, data, local, horários (Brasília), aviso de estimativas, glossário recolhível, índice de lutas (chips).
- Seções "Card principal" e "Preliminares".
- Cartão da luta: categoria, nº de rounds, ordem; foto (56 px, borda vermelha A / azul B), nome, cartel, apelido, país; tabela resumo com a opção mais provável de cada tipo, selo "mais segura" e botão "+ Apostar"; abas Vencedor · Método de vitória · Total de rounds · Vai para a decisão? · Round da vitória · Estatísticas.
- Aba Estatísticas: dados da ESPN (cartel, idade, altura, envergadura, base, vitórias e derrotas por método, golpes significativos e quedas por luta, precisão, knockdowns, tentativas de finalização, nº de lutas com estatística) e as últimas 3 lutas. Difere do protótipo, que usava médias por minuto do ufc.com.br.
- Cada aba: título com selo de confiança, explicação, tabela de opções (opção, barra, chance, odd justa, botão), avaliação em texto.
- Luta encerrada: faixa com o resultado ("Garcia venceu por nocaute no 2º round, 2:42") e, em cada mercado, selo "Acertou" (verde) ou "Errou" (vermelho) na opção prevista.
- Previsão congelada: selo "Previsão congelada em dd/mm hh:mm".
- Lateral esquerda: Melhores escolhas (critério 75%, filtros, "mais próximas do critério").
- Lateral direita: Minhas apostas (agrupada por luta, miniaturas 30 px, remover, chance combinada, odd justa da múltipla, aviso de mesma luta, limpar). Salva no navegador por evento.
- Estados: carregando, erro (404 → "Evento não encontrado" + link para eventos), luta sem previsão ("Previsão indisponível: faltam dados dos lutadores").

## Tela 3 · Desempenho (`/desempenho`)
- Número de lutas avaliadas.
- Tabela por tipo de aposta: avaliadas, acertos, taxa de acerto (barra).
- Texto explicando a regra (opção mais provável de cada mercado, previsão congelada antes da luta).
- Estado vazio: "Ainda não há lutas encerradas com previsão congelada."

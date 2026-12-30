# 01 · Visão do produto

## Problema
Quem acompanha o UFC e aposta precisa juntar estatísticas de várias fontes, estimar sozinho
as chances de cada luta e não tem como saber, depois, se as próprias análises acertam.

O protótipo `docs/referencia/prototipo-ufc-dallas-2027.html` resolveu a análise de **um** evento,
com dados coletados à mão. Este sistema automatiza o processo para **todos os próximos eventos**
e mede a taxa de acerto das previsões.

## Público
Uma pessoa (o dono do sistema) que analisa lutas do UFC para apostar. Sem login nesta versão.

## O que o sistema faz (escopo do MVP)
1. **Busca automática** dos próximos eventos do UFC, do card de cada evento e dos dados dos lutadores.
2. **Previsão automática** de cada luta, por tipo de aposta (vencedor, método, total de rounds,
   vai para a decisão, round da vitória), com avaliação em texto.
3. **Congela** a previsão quando o evento começa. Previsão congelada nunca muda.
4. **Resultado automático**: marca a luta como encerrada com vencedor, método, round e tempo.
5. **Taxa de acerto**: compara a previsão congelada com o resultado, por tipo de aposta.
6. **Tela do evento** igual ao protótipo: abas por tipo de aposta, melhores escolhas (esquerda),
   minhas apostas (direita), estatísticas e fotos.
7. **Tela de desempenho**: taxa de acerto geral e por tipo de aposta.

## Fora de escopo (nesta versão)
- Login, vários usuários, apostas com dinheiro, integração com casas de aposta.
- Salvar "minhas apostas" no servidor (fica no navegador, como no protótipo).
- Treinar modelo de machine learning (o modelo v1 é estatístico; ver ADR 0004).
- Outros eventos de MMA além do UFC.
- Publicação em nuvem com domínio próprio (o projeto fica pronto para container; ver Fase 7).

## Métrica de sucesso
- Os próximos eventos aparecem sem nenhuma ação manual.
- 100% das lutas encerradas recebem resultado em até 30 minutos depois do fim do evento.
- A tela de desempenho mostra a taxa de acerto por tipo de aposta.

## Fontes de dados
Gratuitas e sem chave de API: API pública não documentada da ESPN (ver ADR 0003).

/** Rola até a luta (os links do índice, do cupom e das melhores escolhas usam isso). */
export function scrollToFight(fightId: number, event?: Event): void {
  event?.preventDefault();
  document
    .getElementById(`luta-${fightId}`)
    ?.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

package com.ufcprevisoes.sources;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Fonte de dados de eventos, lutas e lutadores (ADR 0003).
 * A v1 tem só a implementação da ESPN; outra fonte entra como nova implementação.
 */
public interface FightDataSource {

    /** Próximos eventos do calendário, a partir de {@code from}, em ordem de data. */
    List<SourceEventRef> upcomingEvents(Instant from, int limit);

    /** Evento completo (card, status e resultados). Vazio se a fonte não encontrar o evento. */
    Optional<SourceEvent> event(String externalId, Instant approxStart);

    /** Dados do lutador (perfil, cartel, estatísticas e últimas lutas). */
    Optional<SourceFighter> fighter(String externalId);
}

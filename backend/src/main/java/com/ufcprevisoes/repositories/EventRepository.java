package com.ufcprevisoes.repositories;

import com.ufcprevisoes.entities.Event;
import com.ufcprevisoes.entities.EventStatus;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {

    Optional<Event> findByExternalId(String externalId);

    List<Event> findByStatusInOrderByStartsAtAsc(Collection<EventStatus> statuses);

    List<Event> findByStatusOrderByStartsAtDesc(EventStatus status);

    /** Eventos que já começaram (ou começam em breve) e ainda não foram encerrados. */
    List<Event> findByStatusInAndStartsAtBefore(Collection<EventStatus> statuses, Instant before);
}

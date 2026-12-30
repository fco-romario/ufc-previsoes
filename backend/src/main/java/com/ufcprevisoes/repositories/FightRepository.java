package com.ufcprevisoes.repositories;

import com.ufcprevisoes.entities.Event;
import com.ufcprevisoes.entities.Fight;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FightRepository extends JpaRepository<Fight, Long> {

    Optional<Fight> findByExternalId(String externalId);

    List<Fight> findByEventOrderByBoutOrderAsc(Event event);
}

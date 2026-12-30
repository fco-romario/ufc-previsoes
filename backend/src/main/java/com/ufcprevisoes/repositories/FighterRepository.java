package com.ufcprevisoes.repositories;

import com.ufcprevisoes.entities.Fighter;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FighterRepository extends JpaRepository<Fighter, Long> {

    Optional<Fighter> findByExternalId(String externalId);
}

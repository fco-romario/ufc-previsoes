package com.ufcprevisoes.repositories;

import com.ufcprevisoes.entities.Fight;
import com.ufcprevisoes.entities.Prediction;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    Optional<Prediction> findByFight(Fight fight);

    List<Prediction> findByFightIn(Collection<Fight> fights);
}

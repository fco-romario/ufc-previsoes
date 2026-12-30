package com.ufcprevisoes.repositories;

import com.ufcprevisoes.entities.Fight;
import com.ufcprevisoes.entities.PredictionEvaluation;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PredictionEvaluationRepository extends JpaRepository<PredictionEvaluation, Long> {

    List<PredictionEvaluation> findByFightIn(Collection<Fight> fights);

    boolean existsByFight(Fight fight);

    @Query("select count(distinct e.fight) from PredictionEvaluation e")
    long countEvaluatedFights();
}

package com.ufcprevisoes.mappers;

import com.ufcprevisoes.dtos.FighterDto;
import com.ufcprevisoes.dtos.RecentResultDto;
import com.ufcprevisoes.entities.Fighter;
import com.ufcprevisoes.prediction.FighterInput;
import com.ufcprevisoes.sources.RecentResult;
import com.ufcprevisoes.sources.SourceFighter;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Component
public class FighterMapper {

    private static final TypeReference<List<RecentResult>> RECENT = new TypeReference<>() {
    };

    private final ObjectMapper mapper;

    public FighterMapper(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    /** Copia os dados da fonte para a entidade. */
    public void apply(SourceFighter s, Fighter f, Instant now) {
        f.setName(s.name());
        f.setNickname(s.nickname());
        f.setCountry(s.country());
        f.setPhotoUrl(s.photoUrl());
        f.setStance(s.stance());
        f.setWeightClass(s.weightClass());
        f.setAge(s.age());
        f.setHeightCm(s.heightCm());
        f.setReachCm(s.reachCm());
        f.setWins(s.wins());
        f.setLosses(s.losses());
        f.setDraws(s.draws());
        f.setKoWins(s.koWins());
        f.setKoLosses(s.koLosses());
        f.setSubWins(s.subWins());
        f.setSubLosses(s.subLosses());
        f.setFightsWithStats(s.fightsWithStats());
        f.setSigStrikesLandedPerFight(s.sigStrikesLandedPerFight());
        f.setSigStrikeAccuracy(s.sigStrikeAccuracy());
        f.setKnockdownsPerFight(s.knockdownsPerFight());
        f.setTakedownsPerFight(s.takedownsPerFight());
        f.setTakedownAccuracy(s.takedownAccuracy());
        f.setSubAttemptsPerFight(s.subAttemptsPerFight());
        f.setRecentResults(mapper.writeValueAsString(s.recentResults() == null ? List.of() : s.recentResults()));
        f.setSyncedAt(now);
    }

    public List<RecentResult> recentResults(Fighter f) {
        if (f.getRecentResults() == null || f.getRecentResults().isBlank()) {
            return List.of();
        }
        try {
            return mapper.readValue(f.getRecentResults(), RECENT);
        } catch (JacksonException e) {
            return List.of();
        }
    }

    public FighterInput toInput(Fighter f) {
        return new FighterInput(f.getName(), f.getAge(), f.getReachCm(), f.getWins(), f.getLosses(), f.getDraws(),
                f.getKoWins(), f.getKoLosses(), f.getSubWins(), f.getSubLosses(), f.getFightsWithStats(),
                f.getSigStrikesLandedPerFight(), f.getSigStrikeAccuracy(), f.getTakedownsPerFight(),
                f.getSubAttemptsPerFight(), recentResults(f).stream().map(RecentResult::result).toList());
    }

    public FighterDto toDto(Fighter f) {
        return new FighterDto(f.getId(), f.getName(), f.getNickname(), f.getCountry(), f.getPhotoUrl(), f.getStance(),
                f.getAge(), f.getHeightCm(), f.getReachCm(), f.getWins(), f.getLosses(), f.getDraws(), f.getKoWins(),
                f.getSubWins(), f.getDecisionWins(), f.getKoLosses(), f.getSubLosses(), f.getFightsWithStats(),
                f.getSigStrikesLandedPerFight(), f.getSigStrikeAccuracy(), f.getKnockdownsPerFight(),
                f.getTakedownsPerFight(), f.getTakedownAccuracy(), f.getSubAttemptsPerFight(),
                recentResults(f).stream().map(r -> new RecentResultDto(r.result(), r.opponent(), r.method(), r.date()))
                        .toList());
    }
}

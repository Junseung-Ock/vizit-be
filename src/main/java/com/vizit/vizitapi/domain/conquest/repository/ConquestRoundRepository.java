package com.vizit.vizitapi.domain.conquest.repository;

import com.vizit.vizitapi.domain.conquest.entity.ConquestRound;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConquestRoundRepository extends JpaRepository<ConquestRound, Long> {

    Optional<ConquestRound> findByMapIdAndCompletedAtIsNull(Long mapId);

    int countByMapId(Long mapId);
}

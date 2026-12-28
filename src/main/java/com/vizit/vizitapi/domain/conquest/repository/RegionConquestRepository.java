package com.vizit.vizitapi.domain.conquest.repository;

import com.vizit.vizitapi.domain.conquest.entity.RegionConquest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegionConquestRepository extends JpaRepository<RegionConquest, Long> {

    boolean existsByRoundIdAndRegionCode(Long roundId, String regionCode);

    int countByRoundId(Long roundId);

    void deleteAllByRoundId(Long roundId);
}

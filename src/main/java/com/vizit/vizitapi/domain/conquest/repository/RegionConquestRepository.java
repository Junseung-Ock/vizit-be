package com.vizit.vizitapi.domain.conquest.repository;

import com.vizit.vizitapi.domain.conquest.entity.RegionConquest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RegionConquestRepository extends JpaRepository<RegionConquest, Long> {

    boolean existsByRoundIdAndRegionCode(Long roundId, String regionCode);

    int countByRoundId(Long roundId);

    void deleteAllByRoundId(Long roundId);

    @Query("SELECT rc.roundId, COUNT(rc) FROM RegionConquest rc WHERE rc.roundId IN :roundIds GROUP BY rc.roundId")
    List<Object[]> countGroupByRoundId(@Param("roundIds") List<Long> roundIds);
}

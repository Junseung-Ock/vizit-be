package com.vizit.vizitapi.domain.map.repository;

import com.vizit.vizitapi.domain.map.entity.MapMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MapMemberRepository extends JpaRepository<MapMember, Long> {

    List<MapMember> findByUserId(Long userId);

    List<MapMember> findByMapId(Long mapId);

    Optional<MapMember> findByMapIdAndUserId(Long mapId, Long userId);

    boolean existsByMapIdAndUserId(Long mapId, Long userId);

    int countByMapId(Long mapId);

    @Query("SELECT m.mapId, COUNT(m) FROM MapMember m WHERE m.mapId IN :mapIds GROUP BY m.mapId")
    List<Object[]> countGroupByMapId(@Param("mapIds") List<Long> mapIds);
}

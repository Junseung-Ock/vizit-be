package com.vizit.vizitapi.domain.map.repository;

import com.vizit.vizitapi.domain.map.entity.MapMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MapMemberRepository extends JpaRepository<MapMember, Long> {

    List<MapMember> findByUserId(Long userId);

    List<MapMember> findByMapId(Long mapId);

    Optional<MapMember> findByMapIdAndUserId(Long mapId, Long userId);

    boolean existsByMapIdAndUserId(Long mapId, Long userId);

    int countByMapId(Long mapId);
}

package com.vizit.vizitapi.domain.map.repository;

import com.vizit.vizitapi.domain.map.entity.MapPlace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MapPlaceRepository extends JpaRepository<MapPlace, Long> {

    List<MapPlace> findByMapId(Long mapId);

    boolean existsByMapIdAndKakaoPlaceId(Long mapId, String kakaoPlaceId);
}

package com.vizit.vizitapi.domain.map.repository;

import com.vizit.vizitapi.domain.map.entity.TravelMap;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TravelMapRepository extends JpaRepository<TravelMap, Long> {
}

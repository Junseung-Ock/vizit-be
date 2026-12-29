package com.vizit.vizitapi.domain.map.dto;

import com.vizit.vizitapi.domain.map.entity.ConquestUnit;
import com.vizit.vizitapi.domain.map.entity.MapStatus;
import com.vizit.vizitapi.domain.map.entity.TravelMap;

import java.time.LocalDateTime;

public record MapResponse(
        Long id,
        String name,
        MapStatus status,
        ConquestUnit conquestUnit,
        int memberCount,
        int conqueredRegionCount,
        int totalRegionCount,
        LocalDateTime createdAt
) {
    public static MapResponse of(TravelMap map, int memberCount, int conqueredRegionCount, int totalRegionCount) {
        return new MapResponse(
                map.getId(),
                map.getName(),
                map.getStatus(),
                map.getConquestUnit(),
                memberCount,
                conqueredRegionCount,
                totalRegionCount,
                map.getCreatedAt()
        );
    }
}

package com.vizit.vizitapi.domain.map.dto;

import com.vizit.vizitapi.domain.map.entity.ConquestUnit;
import com.vizit.vizitapi.domain.map.entity.MapStatus;
import com.vizit.vizitapi.domain.map.entity.TravelMap;

import java.time.LocalDateTime;
import java.util.List;

public record MapDetailResponse(
        Long id,
        String name,
        MapStatus status,
        ConquestUnit conquestUnit,
        List<MapMemberResponse> members,
        int conqueredRegionCount,
        int totalRegionCount,
        LocalDateTime createdAt
) {
    public static MapDetailResponse of(TravelMap map, List<MapMemberResponse> members,
                                       int conqueredRegionCount, int totalRegionCount) {
        return new MapDetailResponse(
                map.getId(),
                map.getName(),
                map.getStatus(),
                map.getConquestUnit(),
                members,
                conqueredRegionCount,
                totalRegionCount,
                map.getCreatedAt()
        );
    }
}

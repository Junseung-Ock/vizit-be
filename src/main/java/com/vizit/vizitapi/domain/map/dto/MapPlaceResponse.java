package com.vizit.vizitapi.domain.map.dto;

import com.vizit.vizitapi.domain.map.entity.MapPlace;

import java.time.LocalDateTime;

public record MapPlaceResponse(
        Long id,
        String kakaoPlaceId,
        String name,
        Double x,
        Double y,
        String category,
        String roadAddress,
        Long savedByUserId,
        LocalDateTime createdAt
) {
    public static MapPlaceResponse from(MapPlace place) {
        return new MapPlaceResponse(
                place.getId(),
                place.getKakaoPlaceId(),
                place.getName(),
                place.getX(),
                place.getY(),
                place.getCategory(),
                place.getRoadAddress(),
                place.getSavedByUserId(),
                place.getCreatedAt()
        );
    }
}

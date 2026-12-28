package com.vizit.vizitapi.domain.place.dto;

import com.vizit.vizitapi.infra.kakao.dto.KakaoPlaceSearchResponse;

import java.util.List;

public record PlaceSearchResponse(
        List<PlaceItem> places,
        boolean isEnd,
        int totalCount
) {
    public record PlaceItem(
            String kakaoPlaceId,
            String name,
            String address,
            String roadAddress,
            String categoryName,
            String phone,
            double x,
            double y,
            String placeUrl,
            String distance
    ) {}

    public static PlaceSearchResponse from(KakaoPlaceSearchResponse kakaoResponse) {
        List<PlaceItem> places = kakaoResponse.documents().stream()
                .map(doc -> new PlaceItem(
                        doc.id(),
                        doc.placeName(),
                        doc.addressName(),
                        doc.roadAddressName(),
                        doc.categoryName(),
                        doc.phone(),
                        doc.x() != null ? Double.parseDouble(doc.x()) : 0,
                        doc.y() != null ? Double.parseDouble(doc.y()) : 0,
                        doc.placeUrl(),
                        doc.distance()
                ))
                .toList();
        return new PlaceSearchResponse(
                places,
                kakaoResponse.meta().isEnd(),
                kakaoResponse.meta().totalCount()
        );
    }
}

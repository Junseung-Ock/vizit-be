package com.vizit.vizitapi.domain.place.service;

import com.vizit.vizitapi.domain.place.dto.PlaceSearchResponse;
import com.vizit.vizitapi.infra.kakao.KakaoLocalClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PlaceSearchService {

    private final KakaoLocalClient kakaoLocalClient;

    public PlaceSearchResponse search(String query, Double x, Double y, int page, int size) {
        return PlaceSearchResponse.from(
                kakaoLocalClient.searchByKeyword(query, x, y, page, size)
        );
    }
}

package com.vizit.vizitapi.infra.kakao;

import com.vizit.vizitapi.global.exception.CustomException;
import com.vizit.vizitapi.global.exception.ErrorCode;
import com.vizit.vizitapi.infra.kakao.dto.KakaoPlaceSearchResponse;
import com.vizit.vizitapi.infra.kakao.dto.KakaoRegionResponse;
import com.vizit.vizitapi.infra.kakao.dto.RegionCodeResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

@Slf4j
@Component
public class KakaoLocalClient {

    private static final String KEYWORD_SEARCH_PATH = "/v2/local/search/keyword.json";
    private static final String COORD_TO_REGION_PATH = "/v2/local/geo/coord2regioncode.json";

    private final RestClient restClient;
    private final String restKey;

    public KakaoLocalClient(
            RestClient.Builder builder,
            @Value("${kakao.api.local-base-url}") String baseUrl,
            @Value("${kakao.api.rest-key}") String restKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = builder
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
        this.restKey = restKey;
    }

    public KakaoPlaceSearchResponse searchByKeyword(String query, Double x, Double y, int page, int size) {
        try {
            KakaoPlaceSearchResponse response = restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path(KEYWORD_SEARCH_PATH)
                                .queryParam("query", query)
                                .queryParam("page", page)
                                .queryParam("size", size);
                        if (x != null && y != null) {
                            uriBuilder.queryParam("x", x).queryParam("y", y).queryParam("sort", "distance");
                        }
                        return uriBuilder.build();
                    })
                    .header("Authorization", "KakaoAK " + restKey)
                    .retrieve()
                    .body(KakaoPlaceSearchResponse.class);

            if (response == null) {
                throw new CustomException(ErrorCode.PLACE_KAKAO_SEARCH_FAILED);
            }
            return response;
        } catch (HttpClientErrorException e) {
            log.error("카카오 장소 검색 API 클라이언트 오류: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new CustomException(ErrorCode.PLACE_KAKAO_SEARCH_FAILED, e);
        } catch (RestClientException e) {
            log.error("카카오 장소 검색 API 호출 오류", e);
            throw new CustomException(ErrorCode.PLACE_KAKAO_SEARCH_FAILED, e);
        }
    }

    public RegionCodeResult coordToRegionCode(double x, double y) {
        try {
            KakaoRegionResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path(COORD_TO_REGION_PATH)
                            .queryParam("x", x)
                            .queryParam("y", y)
                            .build())
                    .header("Authorization", "KakaoAK " + restKey)
                    .retrieve()
                    .body(KakaoRegionResponse.class);

            if (response == null || response.documents() == null) {
                throw new CustomException(ErrorCode.PLACE_GEOCODING_FAILED);
            }
            String legalCode = response.documents().stream()
                    .filter(doc -> "B".equals(doc.regionType()))
                    .map(KakaoRegionResponse.Document::code)
                    .findFirst()
                    .orElseThrow(() -> new CustomException(ErrorCode.PLACE_GEOCODING_FAILED));
            return RegionCodeResult.from(legalCode);
        } catch (HttpClientErrorException e) {
            log.error("카카오 역지오코딩 API 클라이언트 오류: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new CustomException(ErrorCode.PLACE_GEOCODING_FAILED, e);
        } catch (RestClientException e) {
            log.error("카카오 역지오코딩 API 호출 오류", e);
            throw new CustomException(ErrorCode.PLACE_GEOCODING_FAILED, e);
        }
    }
}

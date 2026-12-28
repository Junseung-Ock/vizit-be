package com.vizit.vizitapi.infra.kakao.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record KakaoRegionResponse(
        List<Document> documents
) {
    public record Document(
            @JsonProperty("region_type") String regionType,
            String code,
            @JsonProperty("address_name") String addressName,
            @JsonProperty("region_1depth_name") String region1depthName,
            @JsonProperty("region_2depth_name") String region2depthName,
            @JsonProperty("region_3depth_name") String region3depthName,
            double x,
            double y
    ) {}
}

package com.vizit.vizitapi.domain.map.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SaveMapPlaceRequest(
        @NotBlank String kakaoPlaceId,
        @NotBlank String name,
        @NotNull Double x,
        @NotNull Double y,
        String category,
        String roadAddress
) {}

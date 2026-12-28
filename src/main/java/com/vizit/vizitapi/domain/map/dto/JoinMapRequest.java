package com.vizit.vizitapi.domain.map.dto;

import jakarta.validation.constraints.NotBlank;

public record JoinMapRequest(
        @NotBlank String token
) {}

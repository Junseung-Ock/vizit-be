package com.vizit.vizitapi.domain.map.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateMapRequest(
        @NotBlank String name
) {}

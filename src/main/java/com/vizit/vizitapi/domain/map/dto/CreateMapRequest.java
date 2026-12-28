package com.vizit.vizitapi.domain.map.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMapRequest(
        @NotBlank @Size(max = 50) String name
) {}

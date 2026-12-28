package com.vizit.vizitapi.domain.map.dto;

import com.vizit.vizitapi.domain.map.entity.ConquestUnit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateMapRequest(
        @NotBlank @Size(max = 50) String name,
        @NotNull ConquestUnit conquestUnit
) {}

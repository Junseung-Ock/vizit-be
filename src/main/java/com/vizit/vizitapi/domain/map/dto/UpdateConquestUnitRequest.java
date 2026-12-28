package com.vizit.vizitapi.domain.map.dto;

import com.vizit.vizitapi.domain.map.entity.ConquestUnit;
import jakarta.validation.constraints.NotNull;

public record UpdateConquestUnitRequest(
        @NotNull ConquestUnit conquestUnit
) {}

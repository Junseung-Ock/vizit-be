package com.vizit.vizitapi.domain.map.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ConquestUnit {
    SIDO(16),
    SIGUNGU(269),
    DONG(5067);

    private final int totalRegionCount;
}

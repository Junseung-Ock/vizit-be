package com.vizit.vizitapi.domain.map.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ConquestUnit {
    // 행정안전부 법정동 코드 기준 (legal-district.txt 적재 데이터 검증값, 2024년 기준)
    SIDO(16),
    SIGUNGU(269),
    DONG(5067);

    private final int totalRegionCount;
}

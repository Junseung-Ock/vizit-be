package com.vizit.vizitapi.infra.kakao.dto;

public record RegionCodeResult(
        String sidoCode,
        String sigunguCode,
        String dongCode,
        String fullCode
) {
    public static RegionCodeResult from(String legalCode) {
        return new RegionCodeResult(
                legalCode.substring(0, 2),
                legalCode.substring(0, 5),
                legalCode.substring(0, 8),
                legalCode
        );
    }
}

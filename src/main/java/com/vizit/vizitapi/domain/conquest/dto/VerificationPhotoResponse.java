package com.vizit.vizitapi.domain.conquest.dto;

import com.vizit.vizitapi.domain.conquest.entity.VerificationPhoto;

public record VerificationPhotoResponse(
        Long id,
        double x,
        double y,
        String regionCode,
        boolean newConquest,
        int conqueredRegionCount,
        int totalRegionCount,
        boolean roundCompleted,
        int currentRoundNumber
) {
    public static VerificationPhotoResponse of(
            VerificationPhoto photo,
            boolean newConquest,
            int conqueredRegionCount,
            int totalRegionCount,
            boolean roundCompleted,
            int currentRoundNumber) {
        return new VerificationPhotoResponse(
                photo.getId(),
                photo.getX(),
                photo.getY(),
                photo.getRegionCode(),
                newConquest,
                conqueredRegionCount,
                totalRegionCount,
                roundCompleted,
                currentRoundNumber
        );
    }
}

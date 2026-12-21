package com.vizit.vizitapi.domain.user.dto;

import com.vizit.vizitapi.domain.user.entity.User;

public record UserResponse(
        Long id,
        String nickname,
        String profileImageUrl,
        boolean rankingAgreed,
        int roundCount
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getNickname(),
                user.getProfileImageUrl(),
                user.isRankingAgreed(),
                user.getRoundCount()
        );
    }
}

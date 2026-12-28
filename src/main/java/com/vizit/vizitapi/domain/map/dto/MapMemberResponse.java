package com.vizit.vizitapi.domain.map.dto;

import com.vizit.vizitapi.domain.map.entity.MapMember;
import com.vizit.vizitapi.domain.map.entity.MapMemberRole;
import com.vizit.vizitapi.domain.user.entity.User;

public record MapMemberResponse(
        Long userId,
        String nickname,
        String profileImageUrl,
        MapMemberRole role
) {
    public static MapMemberResponse of(MapMember member, User user) {
        return new MapMemberResponse(
                user.getId(),
                user.getNickname(),
                user.getProfileImageUrl(),
                member.getRole()
        );
    }
}

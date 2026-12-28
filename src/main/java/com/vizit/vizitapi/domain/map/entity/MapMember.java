package com.vizit.vizitapi.domain.map.entity;

import com.vizit.vizitapi.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "map_members",
        uniqueConstraints = @UniqueConstraint(columnNames = {"map_id", "user_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MapMember extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "map_id", nullable = false)
    private Long mapId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MapMemberRole role;

    public static MapMember of(Long mapId, Long userId, MapMemberRole role) {
        MapMember member = new MapMember();
        member.mapId = mapId;
        member.userId = userId;
        member.role = role;
        return member;
    }
}

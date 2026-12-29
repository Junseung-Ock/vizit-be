package com.vizit.vizitapi.domain.conquest.entity;

import com.vizit.vizitapi.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "region_conquests",
        uniqueConstraints = @UniqueConstraint(columnNames = {"round_id", "region_code"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RegionConquest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long roundId;

    @Column(nullable = false)
    private Long mapId;

    @Column(nullable = false, length = 8)
    private String regionCode;

    public static RegionConquest of(Long roundId, Long mapId, String regionCode) {
        RegionConquest conquest = new RegionConquest();
        conquest.roundId = roundId;
        conquest.mapId = mapId;
        conquest.regionCode = regionCode;
        return conquest;
    }
}

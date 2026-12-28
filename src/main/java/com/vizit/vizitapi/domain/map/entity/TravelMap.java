package com.vizit.vizitapi.domain.map.entity;

import com.vizit.vizitapi.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "travel_maps")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TravelMap extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false)
    private Long createdByUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MapStatus status;

    public static TravelMap create(String name, Long createdByUserId) {
        TravelMap map = new TravelMap();
        map.name = name;
        map.createdByUserId = createdByUserId;
        map.status = MapStatus.ACTIVE;
        return map;
    }

    public void complete() {
        this.status = MapStatus.COMPLETED;
    }
}

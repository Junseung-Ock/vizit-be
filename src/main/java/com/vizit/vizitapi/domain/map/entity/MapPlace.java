package com.vizit.vizitapi.domain.map.entity;

import com.vizit.vizitapi.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "map_places",
        uniqueConstraints = @UniqueConstraint(columnNames = {"map_id", "kakao_place_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MapPlace extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "map_id", nullable = false)
    private Long mapId;

    @Column(nullable = false)
    private Long savedByUserId;

    @Column(name = "kakao_place_id", nullable = false)
    private String kakaoPlaceId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double x;

    @Column(nullable = false)
    private Double y;

    private String category;

    private String roadAddress;

    public static MapPlace create(Long mapId, Long savedByUserId, String kakaoPlaceId,
                                  String name, Double x, Double y,
                                  String category, String roadAddress) {
        MapPlace place = new MapPlace();
        place.mapId = mapId;
        place.savedByUserId = savedByUserId;
        place.kakaoPlaceId = kakaoPlaceId;
        place.name = name;
        place.x = x;
        place.y = y;
        place.category = category;
        place.roadAddress = roadAddress;
        return place;
    }
}

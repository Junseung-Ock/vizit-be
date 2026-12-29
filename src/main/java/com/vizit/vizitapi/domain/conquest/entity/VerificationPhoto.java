package com.vizit.vizitapi.domain.conquest.entity;

import com.vizit.vizitapi.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "verification_photos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VerificationPhoto extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long mapId;

    @Column(nullable = false)
    private Long userId;

    // S3 URL — null until S3 upload is implemented
    @Column
    private String photoUrl;

    @Column(nullable = false)
    private double x;

    @Column(nullable = false)
    private double y;

    @Column(nullable = false, length = 8)
    private String regionCode;

    public static VerificationPhoto of(Long mapId, Long userId, double x, double y, String regionCode) {
        VerificationPhoto photo = new VerificationPhoto();
        photo.mapId = mapId;
        photo.userId = userId;
        photo.x = x;
        photo.y = y;
        photo.regionCode = regionCode;
        return photo;
    }
}

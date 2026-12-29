package com.vizit.vizitapi.domain.conquest.entity;

import com.vizit.vizitapi.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "conquest_rounds",
        uniqueConstraints = @UniqueConstraint(columnNames = {"map_id", "round_number"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ConquestRound extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long mapId;

    @Column(nullable = false)
    private int roundNumber;

    @Column
    private LocalDateTime completedAt;

    public static ConquestRound start(Long mapId, int roundNumber) {
        ConquestRound round = new ConquestRound();
        round.mapId = mapId;
        round.roundNumber = roundNumber;
        return round;
    }

    public void complete() {
        this.completedAt = LocalDateTime.now();
    }

    public boolean isCompleted() {
        return completedAt != null;
    }
}

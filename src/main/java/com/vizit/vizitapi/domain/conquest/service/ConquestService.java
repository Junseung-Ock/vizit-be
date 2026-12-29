package com.vizit.vizitapi.domain.conquest.service;

import com.vizit.vizitapi.domain.conquest.dto.VerificationPhotoResponse;
import com.vizit.vizitapi.domain.conquest.entity.ConquestRound;
import com.vizit.vizitapi.domain.conquest.entity.RegionConquest;
import com.vizit.vizitapi.domain.conquest.entity.VerificationPhoto;
import com.vizit.vizitapi.domain.conquest.repository.ConquestRoundRepository;
import com.vizit.vizitapi.domain.conquest.repository.RegionConquestRepository;
import com.vizit.vizitapi.domain.conquest.repository.VerificationPhotoRepository;
import com.vizit.vizitapi.domain.map.entity.ConquestUnit;
import com.vizit.vizitapi.domain.map.entity.TravelMap;
import com.vizit.vizitapi.domain.map.repository.MapMemberRepository;
import com.vizit.vizitapi.domain.map.repository.TravelMapRepository;
import com.vizit.vizitapi.global.exception.CustomException;
import com.vizit.vizitapi.global.exception.ErrorCode;
import com.vizit.vizitapi.infra.kakao.KakaoLocalClient;
import com.vizit.vizitapi.infra.kakao.dto.RegionCodeResult;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConquestService {

    private final TravelMapRepository travelMapRepository;
    private final MapMemberRepository mapMemberRepository;
    private final ConquestRoundRepository conquestRoundRepository;
    private final RegionConquestRepository regionConquestRepository;
    private final VerificationPhotoRepository verificationPhotoRepository;
    private final KakaoLocalClient kakaoLocalClient;

    @Transactional
    public VerificationPhotoResponse uploadVerificationPhoto(Long userId, Long mapId, double x, double y) {
        if (!mapMemberRepository.existsByMapIdAndUserId(mapId, userId)) {
            throw new CustomException(ErrorCode.MAP_ACCESS_DENIED);
        }

        TravelMap map = travelMapRepository.findById(mapId)
                .orElseThrow(() -> new CustomException(ErrorCode.MAP_NOT_FOUND));

        RegionCodeResult regionCodeResult = kakaoLocalClient.coordToRegionCode(x, y);
        String regionCode = resolveRegionCode(regionCodeResult, map.getConquestUnit());

        VerificationPhoto photo = verificationPhotoRepository.save(
                VerificationPhoto.of(mapId, userId, x, y, regionCode));

        ConquestRound round = getOrCreateActiveRound(mapId);

        boolean newConquest = !regionConquestRepository.existsByRoundIdAndRegionCode(round.getId(), regionCode);
        if (newConquest) {
            try {
                // saveAndFlush로 즉시 flush해 예외가 try-catch 안에서 발생하도록 보장
                // (save만 사용하면 이후 countByRoundId flush 시점에 예외가 발생해 catch가 동작하지 않음)
                regionConquestRepository.saveAndFlush(RegionConquest.of(round.getId(), mapId, regionCode));
            } catch (DataIntegrityViolationException e) {
                if (e.getCause() instanceof ConstraintViolationException) {
                    newConquest = false;
                } else {
                    throw e;
                }
            }
        }

        int conqueredCount = regionConquestRepository.countByRoundId(round.getId());
        int totalCount = getTotalRegionCount(map.getConquestUnit());

        boolean roundCompleted = conqueredCount >= totalCount;
        if (roundCompleted && !round.isCompleted()) {
            round.complete();
        }

        return VerificationPhotoResponse.of(photo, newConquest, conqueredCount, totalCount, roundCompleted, round.getRoundNumber());
    }

    private ConquestRound getOrCreateActiveRound(Long mapId) {
        return conquestRoundRepository.findByMapIdAndCompletedAtIsNull(mapId)
                .orElseGet(() -> {
                    int nextRound = conquestRoundRepository.countByMapId(mapId) + 1;
                    return conquestRoundRepository.save(ConquestRound.start(mapId, nextRound));
                });
    }

    private String resolveRegionCode(RegionCodeResult result, ConquestUnit unit) {
        return switch (unit) {
            case SIDO -> result.sidoCode();
            case SIGUNGU -> result.sigunguCode();
            case DONG -> result.dongCode();
        };
    }

    public int getTotalRegionCount(ConquestUnit unit) {
        return unit.getTotalRegionCount();
    }
}

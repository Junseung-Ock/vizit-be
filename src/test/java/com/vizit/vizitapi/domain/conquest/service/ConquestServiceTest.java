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
import com.vizit.vizitapi.domain.region.repository.LegalDistrictRepository;
import com.vizit.vizitapi.global.exception.CustomException;
import com.vizit.vizitapi.global.exception.ErrorCode;
import com.vizit.vizitapi.infra.kakao.KakaoLocalClient;
import com.vizit.vizitapi.infra.kakao.dto.RegionCodeResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConquestServiceTest {

    @Mock private TravelMapRepository travelMapRepository;
    @Mock private MapMemberRepository mapMemberRepository;
    @Mock private ConquestRoundRepository conquestRoundRepository;
    @Mock private RegionConquestRepository regionConquestRepository;
    @Mock private VerificationPhotoRepository verificationPhotoRepository;
    @Mock private LegalDistrictRepository legalDistrictRepository;
    @Mock private KakaoLocalClient kakaoLocalClient;

    @InjectMocks private ConquestService conquestService;

    private static final double X = 126.977;
    private static final double Y = 37.566;
    private static final RegionCodeResult REGION_CODE =
            new RegionCodeResult("11", "11010", "11010101", "1101010100");

    private TravelMap mapWithUnit(Long id, ConquestUnit unit) {
        TravelMap map = TravelMap.create("test", 1L, unit);
        ReflectionTestUtils.setField(map, "id", id);
        return map;
    }

    private ConquestRound roundWithId(Long mapId, int number, Long id) {
        ConquestRound round = ConquestRound.start(mapId, number);
        ReflectionTestUtils.setField(round, "id", id);
        return round;
    }

    private VerificationPhoto savedPhoto(Long mapId, Long userId, String regionCode) {
        VerificationPhoto photo = VerificationPhoto.of(mapId, userId, X, Y, regionCode);
        ReflectionTestUtils.setField(photo, "id", 100L);
        return photo;
    }

    // ── 멤버 검증 ──────────────────────────────────────────────────────────────

    @Test
    void 비멤버가_업로드를_시도하면_ACCESS_DENIED() {
        when(mapMemberRepository.existsByMapIdAndUserId(1L, 99L)).thenReturn(false);

        assertThatThrownBy(() -> conquestService.uploadVerificationPhoto(99L, 1L, X, Y))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.MAP_ACCESS_DENIED);
    }

    // ── 새 정복 ───────────────────────────────────────────────────────────────

    @Test
    void 새_지역_업로드하면_RegionConquest가_저장되고_newConquest_true() {
        TravelMap map = mapWithUnit(1L, ConquestUnit.SIGUNGU);
        ConquestRound round = roundWithId(1L, 1, 10L);

        when(mapMemberRepository.existsByMapIdAndUserId(1L, 2L)).thenReturn(true);
        when(travelMapRepository.findById(1L)).thenReturn(Optional.of(map));
        when(kakaoLocalClient.coordToRegionCode(X, Y)).thenReturn(REGION_CODE);
        when(verificationPhotoRepository.save(any())).thenReturn(savedPhoto(1L, 2L, "11010"));
        when(conquestRoundRepository.findByMapIdAndCompletedAtIsNull(1L)).thenReturn(Optional.of(round));
        when(regionConquestRepository.existsByRoundIdAndRegionCode(10L, "11010")).thenReturn(false);
        when(regionConquestRepository.countByRoundId(10L)).thenReturn(1);
        when(legalDistrictRepository.countDistinctSigunguCode()).thenReturn(260L);

        VerificationPhotoResponse response = conquestService.uploadVerificationPhoto(2L, 1L, X, Y);

        assertThat(response.newConquest()).isTrue();
        assertThat(response.conqueredRegionCount()).isEqualTo(1);
        assertThat(response.totalRegionCount()).isEqualTo(260);
        assertThat(response.roundCompleted()).isFalse();
        verify(regionConquestRepository).save(any(RegionConquest.class));
    }

    // ── 중복 정복 ─────────────────────────────────────────────────────────────

    @Test
    void 이미_정복한_지역이면_newConquest_false이고_저장하지_않는다() {
        TravelMap map = mapWithUnit(1L, ConquestUnit.SIGUNGU);
        ConquestRound round = roundWithId(1L, 1, 10L);

        when(mapMemberRepository.existsByMapIdAndUserId(1L, 2L)).thenReturn(true);
        when(travelMapRepository.findById(1L)).thenReturn(Optional.of(map));
        when(kakaoLocalClient.coordToRegionCode(X, Y)).thenReturn(REGION_CODE);
        when(verificationPhotoRepository.save(any())).thenReturn(savedPhoto(1L, 2L, "11010"));
        when(conquestRoundRepository.findByMapIdAndCompletedAtIsNull(1L)).thenReturn(Optional.of(round));
        when(regionConquestRepository.existsByRoundIdAndRegionCode(10L, "11010")).thenReturn(true);
        when(regionConquestRepository.countByRoundId(10L)).thenReturn(5);
        when(legalDistrictRepository.countDistinctSigunguCode()).thenReturn(260L);

        VerificationPhotoResponse response = conquestService.uploadVerificationPhoto(2L, 1L, X, Y);

        assertThat(response.newConquest()).isFalse();
        verify(regionConquestRepository, never()).save(any(RegionConquest.class));
    }

    // ── 회차 완료 ─────────────────────────────────────────────────────────────

    @Test
    void 마지막_지역_정복_시_회차가_완료된다() {
        TravelMap map = mapWithUnit(1L, ConquestUnit.SIDO);
        ConquestRound round = roundWithId(1L, 1, 10L);

        when(mapMemberRepository.existsByMapIdAndUserId(1L, 1L)).thenReturn(true);
        when(travelMapRepository.findById(1L)).thenReturn(Optional.of(map));
        when(kakaoLocalClient.coordToRegionCode(X, Y)).thenReturn(REGION_CODE);
        when(verificationPhotoRepository.save(any())).thenReturn(savedPhoto(1L, 1L, "11"));
        when(conquestRoundRepository.findByMapIdAndCompletedAtIsNull(1L)).thenReturn(Optional.of(round));
        when(regionConquestRepository.existsByRoundIdAndRegionCode(10L, "11")).thenReturn(false);
        when(regionConquestRepository.countByRoundId(10L)).thenReturn(17);
        when(legalDistrictRepository.countDistinctSidoCode()).thenReturn(17L);

        VerificationPhotoResponse response = conquestService.uploadVerificationPhoto(1L, 1L, X, Y);

        assertThat(response.roundCompleted()).isTrue();
        assertThat(round.isCompleted()).isTrue();
    }

    // ── 신규 회차 생성 ────────────────────────────────────────────────────────

    @Test
    void 활성_회차가_없으면_새_회차를_생성해서_사용한다() {
        TravelMap map = mapWithUnit(1L, ConquestUnit.SIGUNGU);
        // 기존 완료된 회차가 2개 → 다음 회차는 3
        ConquestRound newRound = roundWithId(1L, 3, 20L);

        when(mapMemberRepository.existsByMapIdAndUserId(1L, 1L)).thenReturn(true);
        when(travelMapRepository.findById(1L)).thenReturn(Optional.of(map));
        when(kakaoLocalClient.coordToRegionCode(X, Y)).thenReturn(REGION_CODE);
        when(verificationPhotoRepository.save(any())).thenReturn(savedPhoto(1L, 1L, "11010"));
        when(conquestRoundRepository.findByMapIdAndCompletedAtIsNull(1L)).thenReturn(Optional.empty());
        when(conquestRoundRepository.countByMapId(1L)).thenReturn(2);
        when(conquestRoundRepository.save(any(ConquestRound.class))).thenReturn(newRound);
        when(regionConquestRepository.existsByRoundIdAndRegionCode(20L, "11010")).thenReturn(false);
        when(regionConquestRepository.countByRoundId(20L)).thenReturn(1);
        when(legalDistrictRepository.countDistinctSigunguCode()).thenReturn(260L);

        VerificationPhotoResponse response = conquestService.uploadVerificationPhoto(1L, 1L, X, Y);

        assertThat(response.currentRoundNumber()).isEqualTo(3);
        verify(conquestRoundRepository).save(argThat(r -> r.getRoundNumber() == 3));
    }
}

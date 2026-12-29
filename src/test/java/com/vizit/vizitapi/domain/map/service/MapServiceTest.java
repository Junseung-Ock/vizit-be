package com.vizit.vizitapi.domain.map.service;

import com.vizit.vizitapi.domain.map.dto.JoinMapRequest;
import com.vizit.vizitapi.domain.map.dto.MapInviteLinkResponse;
import com.vizit.vizitapi.domain.map.dto.MapResponse;
import com.vizit.vizitapi.domain.map.dto.UpdateConquestUnitRequest;
import com.vizit.vizitapi.domain.map.entity.ConquestUnit;
import com.vizit.vizitapi.domain.map.entity.MapMember;
import com.vizit.vizitapi.domain.map.entity.MapMemberRole;
import com.vizit.vizitapi.domain.map.entity.TravelMap;
import com.vizit.vizitapi.domain.conquest.entity.ConquestRound;
import com.vizit.vizitapi.domain.conquest.repository.ConquestRoundRepository;
import com.vizit.vizitapi.domain.conquest.repository.RegionConquestRepository;
import com.vizit.vizitapi.domain.map.repository.MapMemberRepository;
import com.vizit.vizitapi.domain.map.repository.TravelMapRepository;
import com.vizit.vizitapi.domain.user.repository.UserRepository;
import com.vizit.vizitapi.global.exception.CustomException;
import com.vizit.vizitapi.global.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapServiceTest {

    @Mock private TravelMapRepository travelMapRepository;
    @Mock private MapMemberRepository mapMemberRepository;
    @Mock private UserRepository userRepository;
    @Mock private StringRedisTemplate redisTemplate;
    @Mock private ValueOperations<String, String> valueOperations;
    @Mock private ConquestRoundRepository conquestRoundRepository;
    @Mock private RegionConquestRepository regionConquestRepository;

    @InjectMocks private MapService mapService;

    @BeforeEach
    void setUp() {
        lenient().when(conquestRoundRepository.findByMapIdAndCompletedAtIsNull(anyLong()))
                .thenReturn(Optional.empty());
    }

    private TravelMap mapWithId(Long id) {
        TravelMap map = TravelMap.create("test map", 1L, ConquestUnit.SIGUNGU);
        ReflectionTestUtils.setField(map, "id", id);
        return map;
    }

    // ── createInviteLink ──────────────────────────────────────────────────────

    @Test
    void OWNER가_초대링크를_생성하면_UUID_토큰이_반환된다() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mapMemberRepository.findByMapIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(MapMember.of(1L, 1L, MapMemberRole.OWNER)));
        doNothing().when(valueOperations).set(anyString(), anyString(), any());

        MapInviteLinkResponse response = mapService.createInviteLink(1L, 1L);

        assertThat(response.token()).isNotBlank();
        verify(valueOperations).set(eq("map:invite:" + response.token()), eq("1"), eq(Duration.ofHours(48)));
    }

    @Test
    void MEMBER가_초대링크_생성을_시도하면_ACCESS_DENIED() {
        when(mapMemberRepository.findByMapIdAndUserId(1L, 2L))
                .thenReturn(Optional.of(MapMember.of(1L, 2L, MapMemberRole.MEMBER)));

        assertThatThrownBy(() -> mapService.createInviteLink(2L, 1L))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.MAP_ACCESS_DENIED);
    }

    @Test
    void 비멤버가_초대링크_생성을_시도하면_ACCESS_DENIED() {
        when(mapMemberRepository.findByMapIdAndUserId(1L, 99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> mapService.createInviteLink(99L, 1L))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.MAP_ACCESS_DENIED);
    }

    // ── joinByInviteLink ──────────────────────────────────────────────────────

    @Test
    void 유효한_토큰으로_참여하면_멤버가_추가된다() {
        TravelMap map = mapWithId(1L);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("map:invite:valid-token")).thenReturn("1");
        when(mapMemberRepository.existsByMapIdAndUserId(1L, 2L)).thenReturn(false);
        when(travelMapRepository.findById(1L)).thenReturn(Optional.of(map));
        when(mapMemberRepository.save(any())).thenReturn(null);
        when(mapMemberRepository.countByMapId(1L)).thenReturn(2);

        MapResponse response = mapService.joinByInviteLink(2L, new JoinMapRequest("valid-token"));

        assertThat(response.memberCount()).isEqualTo(2);
        verify(mapMemberRepository).save(any(MapMember.class));
    }

    @Test
    void 잘못된_토큰으로_참여하면_INVITE_NOT_FOUND() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);

        assertThatThrownBy(() -> mapService.joinByInviteLink(2L, new JoinMapRequest("bad-token")))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.MAP_INVITE_NOT_FOUND);
    }

    @Test
    void 이미_멤버인_유저가_참여하면_MEMBER_ALREADY_EXISTS() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("map:invite:token")).thenReturn("1");
        when(mapMemberRepository.existsByMapIdAndUserId(1L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> mapService.joinByInviteLink(2L, new JoinMapRequest("token")))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.MAP_MEMBER_ALREADY_EXISTS);
    }

    // ── joinByInviteLink (정복 현황) ──────────────────────────────────────────

    @Test
    void 초대링크_참여_시_활성_회차의_정복_현황이_응답에_반영된다() {
        TravelMap map = mapWithId(1L);
        ConquestRound round = ConquestRound.start(1L, 1);
        ReflectionTestUtils.setField(round, "id", 10L);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("map:invite:valid-token")).thenReturn("1");
        when(mapMemberRepository.existsByMapIdAndUserId(1L, 2L)).thenReturn(false);
        when(travelMapRepository.findById(1L)).thenReturn(Optional.of(map));
        when(mapMemberRepository.save(any())).thenReturn(null);
        when(mapMemberRepository.countByMapId(1L)).thenReturn(2);
        when(conquestRoundRepository.findByMapIdAndCompletedAtIsNull(1L)).thenReturn(Optional.of(round));
        when(regionConquestRepository.countByRoundId(10L)).thenReturn(3);

        MapResponse response = mapService.joinByInviteLink(2L, new JoinMapRequest("valid-token"));

        assertThat(response.conqueredRegionCount()).isEqualTo(3);
        assertThat(response.totalRegionCount()).isEqualTo(ConquestUnit.SIGUNGU.getTotalRegionCount());
    }

    // ── updateConquestUnit ────────────────────────────────────────────────────

    @Test
    void OWNER가_conquestUnit을_변경하면_엔티티와_응답에_반영된다() {
        TravelMap map = mapWithId(1L);
        when(mapMemberRepository.findByMapIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(MapMember.of(1L, 1L, MapMemberRole.OWNER)));
        when(travelMapRepository.findById(1L)).thenReturn(Optional.of(map));
        when(mapMemberRepository.countByMapId(1L)).thenReturn(1);

        MapResponse response = mapService.updateConquestUnit(1L, 1L, new UpdateConquestUnitRequest(ConquestUnit.DONG));

        assertThat(map.getConquestUnit()).isEqualTo(ConquestUnit.DONG);
        assertThat(response.conquestUnit()).isEqualTo(ConquestUnit.DONG);
    }

    @Test
    void conquestUnit_변경_시_활성_회차의_RegionConquest가_삭제된다() {
        TravelMap map = mapWithId(1L); // ConquestUnit.SIGUNGU
        ConquestRound round = ConquestRound.start(1L, 1);
        ReflectionTestUtils.setField(round, "id", 10L);

        when(mapMemberRepository.findByMapIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(MapMember.of(1L, 1L, MapMemberRole.OWNER)));
        when(travelMapRepository.findById(1L)).thenReturn(Optional.of(map));
        when(mapMemberRepository.countByMapId(1L)).thenReturn(1);
        when(conquestRoundRepository.findByMapIdAndCompletedAtIsNull(1L)).thenReturn(Optional.of(round));

        mapService.updateConquestUnit(1L, 1L, new UpdateConquestUnitRequest(ConquestUnit.DONG));

        verify(regionConquestRepository).deleteAllByRoundId(10L);
    }

    @Test
    void 활성_회차가_있어도_같은_conquestUnit으로_변경하면_RegionConquest를_삭제하지_않는다() {
        TravelMap map = mapWithId(1L); // ConquestUnit.SIGUNGU
        ConquestRound round = ConquestRound.start(1L, 1);
        ReflectionTestUtils.setField(round, "id", 10L);

        when(mapMemberRepository.findByMapIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(MapMember.of(1L, 1L, MapMemberRole.OWNER)));
        when(travelMapRepository.findById(1L)).thenReturn(Optional.of(map));
        when(mapMemberRepository.countByMapId(1L)).thenReturn(1);
        when(conquestRoundRepository.findByMapIdAndCompletedAtIsNull(1L)).thenReturn(Optional.of(round));
        when(regionConquestRepository.countByRoundId(10L)).thenReturn(5);

        MapResponse response = mapService.updateConquestUnit(1L, 1L, new UpdateConquestUnitRequest(ConquestUnit.SIGUNGU));

        verify(regionConquestRepository, never()).deleteAllByRoundId(any());
        assertThat(response.conqueredRegionCount()).isEqualTo(5);
    }

    @Test
    void MEMBER가_conquestUnit_변경을_시도하면_ACCESS_DENIED() {
        when(mapMemberRepository.findByMapIdAndUserId(1L, 2L))
                .thenReturn(Optional.of(MapMember.of(1L, 2L, MapMemberRole.MEMBER)));

        assertThatThrownBy(() -> mapService.updateConquestUnit(2L, 1L, new UpdateConquestUnitRequest(ConquestUnit.DONG)))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.MAP_ACCESS_DENIED);
    }

    @Test
    void 비멤버가_conquestUnit_변경을_시도하면_ACCESS_DENIED() {
        when(mapMemberRepository.findByMapIdAndUserId(1L, 99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> mapService.updateConquestUnit(99L, 1L, new UpdateConquestUnitRequest(ConquestUnit.DONG)))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.MAP_ACCESS_DENIED);
    }

    // ── leaveMap ──────────────────────────────────────────────────────────────

    @Test
    void MEMBER가_지도를_나가면_성공한다() {
        MapMember membership = MapMember.of(1L, 2L, MapMemberRole.MEMBER);
        when(mapMemberRepository.findByMapIdAndUserId(1L, 2L)).thenReturn(Optional.of(membership));

        mapService.leaveMap(2L, 1L);

        verify(mapMemberRepository).delete(membership);
    }

    @Test
    void OWNER가_나가기를_시도하면_OWNER_CANNOT_LEAVE() {
        when(mapMemberRepository.findByMapIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(MapMember.of(1L, 1L, MapMemberRole.OWNER)));

        assertThatThrownBy(() -> mapService.leaveMap(1L, 1L))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.MAP_OWNER_CANNOT_LEAVE);
    }

    @Test
    void 비멤버가_나가기를_시도하면_ACCESS_DENIED() {
        when(mapMemberRepository.findByMapIdAndUserId(1L, 99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> mapService.leaveMap(99L, 1L))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.MAP_ACCESS_DENIED);
    }
}

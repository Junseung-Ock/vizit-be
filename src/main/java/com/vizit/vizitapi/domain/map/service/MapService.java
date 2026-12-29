package com.vizit.vizitapi.domain.map.service;

import com.vizit.vizitapi.domain.conquest.entity.ConquestRound;
import com.vizit.vizitapi.domain.conquest.repository.ConquestRoundRepository;
import com.vizit.vizitapi.domain.conquest.repository.RegionConquestRepository;
import com.vizit.vizitapi.domain.map.dto.*;
import com.vizit.vizitapi.domain.map.entity.ConquestUnit;
import com.vizit.vizitapi.domain.map.entity.MapMember;
import com.vizit.vizitapi.domain.map.entity.MapMemberRole;
import com.vizit.vizitapi.domain.map.entity.TravelMap;
import com.vizit.vizitapi.domain.map.repository.MapMemberRepository;
import com.vizit.vizitapi.domain.map.repository.TravelMapRepository;
import com.vizit.vizitapi.domain.user.entity.User;
import com.vizit.vizitapi.domain.user.repository.UserRepository;
import com.vizit.vizitapi.global.exception.CustomException;
import com.vizit.vizitapi.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MapService {

    private static final String INVITE_KEY_PREFIX = "map:invite:";
    private static final Duration INVITE_TTL = Duration.ofHours(48);

    private final TravelMapRepository travelMapRepository;
    private final MapMemberRepository mapMemberRepository;
    private final UserRepository userRepository;
    private final StringRedisTemplate redisTemplate;
    private final ConquestRoundRepository conquestRoundRepository;
    private final RegionConquestRepository regionConquestRepository;

    @Transactional
    public MapResponse createMap(Long userId, CreateMapRequest request) {
        TravelMap map = travelMapRepository.save(TravelMap.create(request.name(), userId, request.conquestUnit()));
        mapMemberRepository.save(MapMember.of(map.getId(), userId, MapMemberRole.OWNER));
        int totalCount = getTotalRegionCount(request.conquestUnit());
        return MapResponse.of(map, 1, 0, totalCount);
    }

    @Transactional
    public MapResponse updateConquestUnit(Long userId, Long mapId, UpdateConquestUnitRequest request) {
        MapMember member = mapMemberRepository.findByMapIdAndUserId(mapId, userId)
                .orElseThrow(() -> new CustomException(ErrorCode.MAP_ACCESS_DENIED));
        if (member.getRole() != MapMemberRole.OWNER) {
            throw new CustomException(ErrorCode.MAP_ACCESS_DENIED);
        }
        TravelMap map = travelMapRepository.findById(mapId)
                .orElseThrow(() -> new CustomException(ErrorCode.MAP_NOT_FOUND));
        ConquestUnit previousUnit = map.getConquestUnit();
        map.updateConquestUnit(request.conquestUnit());

        if (previousUnit != request.conquestUnit()) {
            conquestRoundRepository.findByMapIdAndCompletedAtIsNull(mapId)
                    .ifPresent(round -> regionConquestRepository.deleteAllByRoundId(round.getId()));
        }

        int memberCount = mapMemberRepository.countByMapId(mapId);
        int[] counts = getConquestCounts(mapId, request.conquestUnit());
        return MapResponse.of(map, memberCount, counts[0], counts[1]);
    }

    public List<MapResponse> getMyMaps(Long userId) {
        List<MapMember> memberships = mapMemberRepository.findByUserId(userId);
        if (memberships.isEmpty()) return List.of();

        List<Long> mapIds = memberships.stream().map(MapMember::getMapId).toList();

        Map<Long, TravelMap> mapById = travelMapRepository.findAllById(mapIds).stream()
                .collect(Collectors.toMap(TravelMap::getId, m -> m));

        Map<Long, Integer> memberCountByMapId = mapMemberRepository.countGroupByMapId(mapIds).stream()
                .collect(Collectors.toMap(row -> (Long) row[0], row -> ((Long) row[1]).intValue()));

        Map<Long, ConquestRound> activeRoundByMapId = conquestRoundRepository
                .findAllByMapIdInAndCompletedAtIsNull(mapIds).stream()
                .collect(Collectors.toMap(ConquestRound::getMapId, r -> r));

        List<Long> roundIds = activeRoundByMapId.values().stream().map(ConquestRound::getId).toList();
        Map<Long, Integer> conqueredCountByRoundId = roundIds.isEmpty()
                ? Map.of()
                : regionConquestRepository.countGroupByRoundId(roundIds).stream()
                        .collect(Collectors.toMap(row -> (Long) row[0], row -> ((Long) row[1]).intValue()));

        return memberships.stream()
                .map(membership -> {
                    TravelMap map = mapById.get(membership.getMapId());
                    if (map == null) throw new CustomException(ErrorCode.MAP_NOT_FOUND);
                    int memberCount = memberCountByMapId.getOrDefault(map.getId(), 0);
                    int totalCount = map.getConquestUnit().getTotalRegionCount();
                    ConquestRound activeRound = activeRoundByMapId.get(map.getId());
                    int conqueredCount = activeRound != null
                            ? conqueredCountByRoundId.getOrDefault(activeRound.getId(), 0)
                            : 0;
                    return MapResponse.of(map, memberCount, conqueredCount, totalCount);
                })
                .toList();
    }

    public MapDetailResponse getMap(Long userId, Long mapId) {
        validateMember(userId, mapId);
        TravelMap map = travelMapRepository.findById(mapId)
                .orElseThrow(() -> new CustomException(ErrorCode.MAP_NOT_FOUND));
        List<MapMemberResponse> members = mapMemberRepository.findByMapId(mapId).stream()
                .map(m -> {
                    User user = userRepository.findById(m.getUserId())
                            .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
                    return MapMemberResponse.of(m, user);
                })
                .toList();
        int[] counts = getConquestCounts(mapId, map.getConquestUnit());
        return MapDetailResponse.of(map, members, counts[0], counts[1]);
    }

    @Transactional
    public MapInviteLinkResponse createInviteLink(Long userId, Long mapId) {
        MapMember requester = mapMemberRepository.findByMapIdAndUserId(mapId, userId)
                .orElseThrow(() -> new CustomException(ErrorCode.MAP_ACCESS_DENIED));
        if (requester.getRole() != MapMemberRole.OWNER) {
            throw new CustomException(ErrorCode.MAP_ACCESS_DENIED);
        }
        String token = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(INVITE_KEY_PREFIX + token, String.valueOf(mapId), INVITE_TTL);
        return new MapInviteLinkResponse(token);
    }

    @Transactional
    public MapResponse joinByInviteLink(Long userId, JoinMapRequest request) {
        String key = INVITE_KEY_PREFIX + request.token();
        String mapIdStr = redisTemplate.opsForValue().get(key);
        if (mapIdStr == null) {
            throw new CustomException(ErrorCode.MAP_INVITE_NOT_FOUND);
        }
        Long mapId = Long.parseLong(mapIdStr);
        if (mapMemberRepository.existsByMapIdAndUserId(mapId, userId)) {
            throw new CustomException(ErrorCode.MAP_MEMBER_ALREADY_EXISTS);
        }
        TravelMap map = travelMapRepository.findById(mapId)
                .orElseThrow(() -> new CustomException(ErrorCode.MAP_NOT_FOUND));
        try {
            mapMemberRepository.save(MapMember.of(mapId, userId, MapMemberRole.MEMBER));
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException) {
                throw new CustomException(ErrorCode.MAP_MEMBER_ALREADY_EXISTS);
            }
            throw e;
        }
        int memberCount = mapMemberRepository.countByMapId(mapId);
        int[] counts = getConquestCounts(mapId, map.getConquestUnit());
        return MapResponse.of(map, memberCount, counts[0], counts[1]);
    }

    @Transactional
    public void leaveMap(Long userId, Long mapId) {
        MapMember membership = mapMemberRepository.findByMapIdAndUserId(mapId, userId)
                .orElseThrow(() -> new CustomException(ErrorCode.MAP_ACCESS_DENIED));
        if (membership.getRole() == MapMemberRole.OWNER) {
            throw new CustomException(ErrorCode.MAP_OWNER_CANNOT_LEAVE);
        }
        mapMemberRepository.delete(membership);
    }

    private void validateMember(Long userId, Long mapId) {
        if (!mapMemberRepository.existsByMapIdAndUserId(mapId, userId)) {
            throw new CustomException(ErrorCode.MAP_ACCESS_DENIED);
        }
    }

    private int[] getConquestCounts(Long mapId, ConquestUnit unit) {
        int totalCount = getTotalRegionCount(unit);
        int conqueredCount = conquestRoundRepository.findByMapIdAndCompletedAtIsNull(mapId)
                .map(round -> regionConquestRepository.countByRoundId(round.getId()))
                .orElse(0);
        return new int[]{conqueredCount, totalCount};
    }

    private int getTotalRegionCount(ConquestUnit unit) {
        return unit.getTotalRegionCount();
    }
}

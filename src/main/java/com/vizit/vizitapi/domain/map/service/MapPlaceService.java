package com.vizit.vizitapi.domain.map.service;

import com.vizit.vizitapi.domain.map.dto.MapPlaceResponse;
import com.vizit.vizitapi.domain.map.dto.SaveMapPlaceRequest;
import com.vizit.vizitapi.domain.map.entity.MapPlace;
import com.vizit.vizitapi.domain.map.repository.MapMemberRepository;
import com.vizit.vizitapi.domain.map.repository.MapPlaceRepository;
import com.vizit.vizitapi.global.exception.CustomException;
import com.vizit.vizitapi.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MapPlaceService {

    private final MapPlaceRepository mapPlaceRepository;
    private final MapMemberRepository mapMemberRepository;

    @Transactional
    public MapPlaceResponse savePlace(Long userId, Long mapId, SaveMapPlaceRequest request) {
        validateMember(userId, mapId);
        if (mapPlaceRepository.existsByMapIdAndKakaoPlaceId(mapId, request.kakaoPlaceId())) {
            throw new CustomException(ErrorCode.MAP_PLACE_ALREADY_EXISTS);
        }
        MapPlace place = MapPlace.create(mapId, userId, request.kakaoPlaceId(),
                request.name(), request.x(), request.y(), request.category(), request.roadAddress());
        try {
            return MapPlaceResponse.from(mapPlaceRepository.save(place));
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException) {
                throw new CustomException(ErrorCode.MAP_PLACE_ALREADY_EXISTS);
            }
            throw e;
        }
    }

    public List<MapPlaceResponse> getPlaces(Long userId, Long mapId) {
        validateMember(userId, mapId);
        return mapPlaceRepository.findByMapId(mapId).stream()
                .map(MapPlaceResponse::from)
                .toList();
    }

    @Transactional
    public void deletePlace(Long userId, Long mapId, Long placeId) {
        validateMember(userId, mapId);
        MapPlace place = mapPlaceRepository.findById(placeId)
                .orElseThrow(() -> new CustomException(ErrorCode.MAP_PLACE_NOT_FOUND));
        if (!place.getMapId().equals(mapId)) {
            throw new CustomException(ErrorCode.MAP_PLACE_NOT_FOUND);
        }
        mapPlaceRepository.delete(place);
    }

    private void validateMember(Long userId, Long mapId) {
        if (!mapMemberRepository.existsByMapIdAndUserId(mapId, userId)) {
            throw new CustomException(ErrorCode.MAP_ACCESS_DENIED);
        }
    }
}

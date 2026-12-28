package com.vizit.vizitapi.domain.map.controller;

import com.vizit.vizitapi.domain.map.dto.MapPlaceResponse;
import com.vizit.vizitapi.domain.map.dto.SaveMapPlaceRequest;
import com.vizit.vizitapi.domain.map.service.MapPlaceService;
import com.vizit.vizitapi.global.response.ApiResponse;
import com.vizit.vizitapi.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/maps/{mapId}/places")
@RequiredArgsConstructor
public class MapPlaceController {

    private final MapPlaceService mapPlaceService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MapPlaceResponse> savePlace(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long mapId,
            @RequestBody @Valid SaveMapPlaceRequest request) {
        return ApiResponse.ok(mapPlaceService.savePlace(userDetails.getUserId(), mapId, request));
    }

    @GetMapping
    public ApiResponse<List<MapPlaceResponse>> getPlaces(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long mapId) {
        return ApiResponse.ok(mapPlaceService.getPlaces(userDetails.getUserId(), mapId));
    }

    @DeleteMapping("/{placeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlace(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long mapId,
            @PathVariable Long placeId) {
        mapPlaceService.deletePlace(userDetails.getUserId(), mapId, placeId);
    }
}

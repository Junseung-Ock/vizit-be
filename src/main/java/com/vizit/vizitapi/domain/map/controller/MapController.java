package com.vizit.vizitapi.domain.map.controller;

import com.vizit.vizitapi.domain.map.dto.*;
import com.vizit.vizitapi.domain.map.service.MapService;
import com.vizit.vizitapi.global.response.ApiResponse;
import com.vizit.vizitapi.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/maps")
@RequiredArgsConstructor
public class MapController {

    private final MapService mapService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MapResponse> createMap(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid CreateMapRequest request) {
        return ApiResponse.ok(mapService.createMap(userDetails.getUserId(), request));
    }

    @GetMapping
    public ApiResponse<List<MapResponse>> getMyMaps(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ApiResponse.ok(mapService.getMyMaps(userDetails.getUserId()));
    }

    @GetMapping("/{mapId}")
    public ApiResponse<MapDetailResponse> getMap(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long mapId) {
        return ApiResponse.ok(mapService.getMap(userDetails.getUserId(), mapId));
    }

    @PostMapping("/{mapId}/invite-link")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MapInviteLinkResponse> createInviteLink(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long mapId) {
        return ApiResponse.ok(mapService.createInviteLink(userDetails.getUserId(), mapId));
    }

    @PostMapping("/join")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MapResponse> joinByInviteLink(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid JoinMapRequest request) {
        return ApiResponse.ok(mapService.joinByInviteLink(userDetails.getUserId(), request));
    }

    @PatchMapping("/{mapId}/conquest-unit")
    public ApiResponse<MapResponse> updateConquestUnit(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long mapId,
            @RequestBody @Valid UpdateConquestUnitRequest request) {
        return ApiResponse.ok(mapService.updateConquestUnit(userDetails.getUserId(), mapId, request));
    }

    @DeleteMapping("/{mapId}/members")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveMap(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long mapId) {
        mapService.leaveMap(userDetails.getUserId(), mapId);
    }
}

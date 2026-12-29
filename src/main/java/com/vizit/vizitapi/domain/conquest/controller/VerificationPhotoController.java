package com.vizit.vizitapi.domain.conquest.controller;

import com.vizit.vizitapi.domain.conquest.dto.VerificationPhotoResponse;
import com.vizit.vizitapi.domain.conquest.service.ConquestService;
import com.vizit.vizitapi.global.response.ApiResponse;
import com.vizit.vizitapi.global.security.CustomUserDetails;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/maps")
@RequiredArgsConstructor
@Validated
public class VerificationPhotoController {

    private final ConquestService conquestService;

    @PostMapping("/{mapId}/verification-photos")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<VerificationPhotoResponse> uploadVerificationPhoto(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long mapId,
            @RequestParam @NotNull Double x,
            @RequestParam @NotNull Double y) {
        return ApiResponse.ok(conquestService.uploadVerificationPhoto(
                userDetails.getUserId(), mapId, x, y));
    }
}

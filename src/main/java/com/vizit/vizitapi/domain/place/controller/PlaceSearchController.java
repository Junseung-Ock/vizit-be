package com.vizit.vizitapi.domain.place.controller;

import com.vizit.vizitapi.domain.place.dto.PlaceSearchResponse;
import com.vizit.vizitapi.domain.place.service.PlaceSearchService;
import com.vizit.vizitapi.global.response.ApiResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/places")
@RequiredArgsConstructor
@Validated
public class PlaceSearchController {

    private final PlaceSearchService placeSearchService;

    @GetMapping("/search")
    public ApiResponse<PlaceSearchResponse> search(
            @RequestParam @NotBlank String query,
            @RequestParam(required = false) Double x,
            @RequestParam(required = false) Double y,
            @RequestParam(defaultValue = "1") @Min(1) @Max(45) int page,
            @RequestParam(defaultValue = "15") @Min(1) @Max(15) int size) {
        return ApiResponse.ok(placeSearchService.search(query, x, y, page, size));
    }
}

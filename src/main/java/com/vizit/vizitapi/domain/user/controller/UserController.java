package com.vizit.vizitapi.domain.user.controller;

import com.vizit.vizitapi.domain.user.dto.UpdateUserRequest;
import com.vizit.vizitapi.domain.user.dto.UserResponse;
import com.vizit.vizitapi.domain.user.service.UserService;
import com.vizit.vizitapi.global.response.ApiResponse;
import com.vizit.vizitapi.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserResponse> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ApiResponse.ok(userService.getMyProfile(userDetails.getUserId()));
    }

    @PatchMapping("/me")
    public ApiResponse<UserResponse> updateMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid UpdateUserRequest request) {
        return ApiResponse.ok(userService.updateMyProfile(userDetails.getUserId(), request));
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        userService.deleteUser(userDetails.getUserId());
    }
}

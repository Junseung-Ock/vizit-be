package com.vizit.vizitapi.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // User
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "유저를 찾을 수 없습니다."),

    // Auth
    AUTH_INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다."),
    AUTH_KAKAO_API_FAILED(HttpStatus.BAD_GATEWAY, "카카오 API 호출에 실패했습니다."),

    // Place
    PLACE_KAKAO_SEARCH_FAILED(HttpStatus.BAD_GATEWAY, "카카오 장소 검색에 실패했습니다."),
    PLACE_GEOCODING_FAILED(HttpStatus.BAD_GATEWAY, "좌표 기반 행정구역 조회에 실패했습니다."),

    // Map
    MAP_NOT_FOUND(HttpStatus.NOT_FOUND, "지도를 찾을 수 없습니다."),
    MAP_ACCESS_DENIED(HttpStatus.FORBIDDEN, "지도에 접근 권한이 없습니다."),
    MAP_MEMBER_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 지도에 속한 멤버입니다."),
    MAP_OWNER_CANNOT_LEAVE(HttpStatus.BAD_REQUEST, "지도 소유자는 나갈 수 없습니다."),
    MAP_PLACE_NOT_FOUND(HttpStatus.NOT_FOUND, "장소를 찾을 수 없습니다."),
    MAP_PLACE_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 지도에 저장된 장소입니다."),
    MAP_INVITE_NOT_FOUND(HttpStatus.NOT_FOUND, "유효하지 않거나 만료된 초대 링크입니다."),

    // Common
    COMMON_INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String message;
}

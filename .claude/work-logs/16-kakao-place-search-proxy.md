# #16 kakao-place-search-proxy

- **브랜치**: feature/16-kakao-place-search-proxy
- **작업일**: 2026-12-28

## 작업 내용

클라이언트가 카카오 장소 검색 API를 직접 호출하지 않고 서버를 통해 프록시하도록 구현했다.
API 키 노출을 방지하고, 향후 Place 엔티티 캐싱 등 서버 로직과 연계하기 위한 기반을 마련했다.
리뷰 반영으로 `@RequestParam` 검증 실패 시 500이 아닌 400을 반환하도록 수정하고, 좌표 제공 시 거리순 정렬을 명시했다.

## 변경된 파일

- `domain/place/controller/PlaceSearchController.java` — `GET /api/v1/places/search` 엔드포인트, `@Validated` + `@RequestParam` 검증
- `domain/place/service/PlaceSearchService.java` — KakaoLocalClient 호출 후 PlaceSearchResponse로 변환
- `domain/place/dto/PlaceSearchResponse.java` — 카카오 응답을 클라이언트용 형식으로 변환하는 record (PlaceItem 포함)
- `global/exception/GlobalExceptionHandler.java` — ConstraintViolationException 핸들러 추가 (HTTP 400)
- `global/exception/ErrorCode.java` — `PLACE_KAKAO_SEARCH_FAILED` 추가 (502 Bad Gateway)
- `infra/kakao/KakaoLocalClient.java` — 카카오 Local API 호출, 타임아웃 설정 (connect 3s / read 5s), 좌표 있을 때 `sort=distance` 적용
- `infra/kakao/dto/KakaoPlaceSearchResponse.java` — 카카오 응답 역직렬화용 record
- `resources/application.yml` — `kakao.api.local-base-url`, `kakao.api.rest-key` 환경 변수 설정 추가
- `test/resources/application-test.yml` — 테스트용 카카오 API 더미 키 추가

## 주요 결정 사항

- **검증 예외 처리 분리**: `@RequestBody`의 `@Valid` 실패는 `MethodArgumentNotValidException`, `@RequestParam`의 `@Validated` 실패는 `ConstraintViolationException`으로 다른 예외가 발생한다. 기존 핸들러가 후자를 커버하지 않아 500으로 처리되던 것을 400으로 수정했다.
- **거리순 정렬**: 카카오 API는 `sort` 미지정 시 `accuracy`(정확도순) 기본값. 좌표가 있을 때만 `sort=distance`를 명시하고, 좌표 없는 요청은 기본 정렬 유지.
- **카카오 API 오류**: `HttpClientErrorException`은 별도로 잡아 로그에 status/body를 남기고, 그 외 `RestClientException`은 묶어서 처리. 모두 `PLACE_KAKAO_SEARCH_FAILED` (502)로 변환.
- **page/size 범위**: 카카오 API 제한에 맞춰 page는 1~45, size는 1~15로 제한.

## 다음 작업 시 참고할 점

- 현재 Place 도메인은 카카오 응답을 그대로 프록시한다. 향후 Place 엔티티에 캐싱할 때 `PlaceSearchService`에서 kakaoPlaceId로 조회/저장 로직을 추가하면 된다.
- `KakaoLocalClient`는 역지오코딩 등 다른 카카오 Local API 추가 시 같은 클라이언트를 재사용한다.

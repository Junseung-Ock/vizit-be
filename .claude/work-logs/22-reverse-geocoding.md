# #22 reverse-geocoding

- **브랜치**: feature/22-reverse-geocoding
- **작업일**: 2026-12-28

## 작업 내용
> 카카오 Coord to Region Code API를 호출해 좌표(위경도)를 법정동 코드로 변환하는 역지오코딩 기능을 구현했다.
> 이후 `VerificationPhoto`(GPS 인증사진) 서비스에서 사진 촬영 위치의 시도/시군구/읍면동 코드를 추출하는 데 사용된다.

## 변경된 파일
- `infra/kakao/dto/KakaoRegionResponse.java` — 카카오 `/v2/local/geo/coord2regioncode.json` 응답 DTO. `region_type`(B/H), `code`(10자리 법정동 코드) 등 포함
- `infra/kakao/dto/RegionCodeResult.java` — 10자리 법정동 코드를 시도(0,2)/시군구(0,5)/읍면동(0,8)/전체(0,10) 단위로 분리한 결과 record
- `infra/kakao/KakaoLocalClient.java` — `coordToRegionCode(double x, double y)` 메서드 추가. `region_type=B` 문서만 필터링해 `RegionCodeResult` 반환
- `global/exception/ErrorCode.java` — `PLACE_GEOCODING_FAILED(502)` 추가
- `test/.../KakaoLocalClientTest.java` — 단위 테스트 4건 추가 (Mockito RestClient chain mock)

## 주요 결정 사항

**법정동 코드는 항상 10자리**
- 행정안전부 법정동 코드 표준: 뒤를 `0`으로 패딩해 항상 10자리 고정
- 카카오 API도 `region_type=B` 문서의 `code` 필드를 항상 10자리로 반환 (curl로 직접 확인)
- `substring(0,2)`, `(0,5)`, `(0,8)` substring은 항상 안전

**B타입(법정동)만 사용, H타입(행정동) 제외**
- 카카오 API는 B(법정동)와 H(행정동) 두 종류의 문서를 반환
- 정복 단위가 법정동 코드 기반이므로 `region_type=B`만 필터링
- B타입 없을 시 `PLACE_GEOCODING_FAILED(502)` throw

**MockRestServiceServer 미적용**
- `KakaoLocalClient` 생성자에서 `builder.requestFactory(factory)`를 호출해 `MockRestServiceServer` 설정을 덮어씀
- JSON 역직렬화·URL 경로·헤더 검증 테스트는 프로덕션 코드 수정 없이 불가
- 비즈니스 로직(B타입 필터, 코드 추출, 에러 처리)은 Mockito chain mock으로 커버

**에러 코드 → HTTP 상태코드**
- `PLACE_GEOCODING_FAILED` → 502 (카카오 API 호출 실패 또는 B타입 문서 없음)

## 다음 작업 시 참고할 점
- `KakaoLocalClient.coordToRegionCode(x, y)` → `RegionCodeResult` 반환
- `VerificationPhoto` 저장 시 `conquestUnit`(SIDO/SIGUNGU/DONG)에 따라 `sidoCode` / `sigunguCode` / `dongCode` 중 하나를 선택해 정복 트리거에 사용
- `conquestUnit` 필드는 `TravelMap`에 추가 예정 (별도 이슈)

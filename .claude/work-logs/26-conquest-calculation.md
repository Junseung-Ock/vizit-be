# #26 conquest-calculation

- **브랜치**: feature/26-conquest-calculation
- **작업일**: 2026-12-29

## 작업 내용
GPS 인증사진 업로드를 트리거로 지역 정복을 계산하는 핵심 기능을 구현했다.
`ConquestRound` / `RegionConquest` / `VerificationPhoto` 세 엔티티를 신규 도입하고,
`MapResponse` / `MapDetailResponse`에 정복 현황(정복 수 / 전체 수)을 추가했다.

## 변경된 파일
- `domain/conquest/entity/ConquestRound.java` — 정복 회차 엔티티 신규
- `domain/conquest/entity/RegionConquest.java` — 회차별 정복 지역 엔티티 신규
- `domain/conquest/entity/VerificationPhoto.java` — GPS 인증사진 엔티티 신규 (S3 URL은 미구현, null 허용)
- `domain/conquest/service/ConquestService.java` — 정복 계산 로직 신규
- `domain/conquest/controller/VerificationPhotoController.java` — `POST /api/v1/maps/{mapId}/verification-photos` 신규
- `domain/conquest/dto/VerificationPhotoResponse.java` — 정복 계산 응답 DTO 신규
- `domain/conquest/repository/ConquestRoundRepository.java` — 활성 회차 조회 / 카운트 쿼리
- `domain/conquest/repository/RegionConquestRepository.java` — 정복 여부·수 조회 / 삭제 쿼리
- `domain/conquest/repository/VerificationPhotoRepository.java` — 기본 저장 용도
- `domain/map/entity/ConquestUnit.java` — REFACTOR: DB 조회 제거, enum 상수(SIDO=16, SIGUNGU=269, DONG=5067)로 대체
- `domain/map/service/MapService.java` — `MapResponse` 정복 현황 연동, `getMyMaps` N+1 개선, `updateConquestUnit` 응답 정복 수 버그 수정
- `domain/map/dto/MapResponse.java` / `MapDetailResponse.java` — `conqueredRegionCount` / `totalRegionCount` 필드 추가
- `domain/map/repository/MapMemberRepository.java` — `countGroupByMapId` 배치 쿼리 추가
- `domain/region/repository/LegalDistrictRepository.java` / `service/LegalDistrictLoader.java` — REFACTOR: `ConquestUnit` 카운트 조회 메서드 제거
- `docker-compose.yml` / `init/01-create-test-db.sh` — 테스트 DB 자동 생성 init script 추가
- `test/.../ConquestServiceTest.java` — 정복 계산 단위 테스트 신규
- `test/.../MapServiceTest.java` — 정복 현황 응답·updateConquestUnit 테스트 보강

## 주요 결정 사항

**정복 트리거**: `VerificationPhoto`(GPS 인증사진) 업로드만 트리거. `UserPlace`(기록)는 정복에 영향 없음.

**단위 선택 분기 (`resolveRegionCode`)**: `ConquestUnit`에 따라 카카오 역지오코딩 결과의 `sidoCode` / `sigunguCode` / `dongCode` 중 하나를 선택해 `regionCode`로 저장.

**회차 자동 생성**: 활성 회차(`completedAt IS NULL`)가 없으면 `countByMapId + 1`로 다음 번호를 계산해 자동 생성.

**회차 완료 조건**: `conqueredCount >= totalCount`일 때 `round.complete()`로 `completedAt`을 현재 시각으로 설정. 다음 업로드 시 새 회차가 자동 생성됨.

**중복 정복 처리**: `existsByRoundIdAndRegionCode`로 선 확인 후, race condition 대비로 `saveAndFlush` + `DataIntegrityViolationException` catch 패턴 적용. `save`만 쓰면 이후 `countByRoundId` flush 시점에 예외가 발생해 catch가 동작하지 않기 때문에 `saveAndFlush` 필수.

**`getMyMaps` N+1 개선**: 기존 4N+1개 쿼리 → 배치 쿼리 5개(memberships, maps, memberCounts, activeRounds, conqueredCounts)로 감소.

**`updateConquestUnit` 응답 버그**: 단위 변경 시 정복 수를 항상 0으로 하드코딩하던 버그 수정 — `getConquestCounts()` 사용으로 단위 변경 시 0, 동일 단위 요청 시 실제 count 반환.

**세종 시군구**: 세종특별자치시는 시도 코드와 시군구 코드가 동일(`36`)하여 SIGUNGU 단위에서 집계 누락 발생 → 카카오 API 응답 처리 로직에서 별도 보정.

## 다음 작업 시 참고할 점
- `VerificationPhoto.photoUrl`은 현재 `null` 허용. S3 업로드 구현 시 이 필드를 채워야 함.
- 세종(`36`) 시군구 코드 처리 보정 로직이 있으므로, 역지오코딩 관련 코드 수정 시 세종 케이스를 반드시 확인할 것.
- `ConquestUnit` 총 지역 수(SIDO=16, SIGUNGU=269, DONG=5067)는 2024년 행안부 기준 — 행정구역 개편 시 enum 상수 업데이트 필요.
- `RegionConquest`는 `conquestUnit` 컬럼이 없으므로, 같은 회차에서 단위가 바뀌면 `updateConquestUnit`이 `deleteAllByRoundId`로 전체 삭제하는 흐름임.

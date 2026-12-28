# #24 conquest-unit

- **브랜치**: feature/24-conquest-unit
- **작업일**: 2026-12-28

## 작업 내용
> TravelMap에 `conquestUnit` 필드(SIDO/SIGUNGU/DONG)를 추가해 지도별 정복 단위를 지정할 수 있게 했다.
> 지도 생성 시 반드시 단위를 명시해야 하며, OWNER만 사후 변경 가능한 `PATCH /{mapId}/conquest-unit` 엔드포인트를 구현했다.

## 변경된 파일
- `domain/map/entity/ConquestUnit.java` — 새 enum (SIDO/SIGUNGU/DONG) 추가
- `domain/map/entity/TravelMap.java` — `conquestUnit` 필드 및 `updateConquestUnit()` 메서드 추가
- `domain/map/dto/CreateMapRequest.java` — `@NotNull ConquestUnit conquestUnit` 필드 추가
- `domain/map/dto/UpdateConquestUnitRequest.java` — 새 요청 DTO 생성
- `domain/map/dto/MapResponse.java` — `conquestUnit` 응답 필드 추가
- `domain/map/dto/MapDetailResponse.java` — `conquestUnit` 응답 필드 추가
- `domain/map/service/MapService.java` — `createMap()` 수정, `updateConquestUnit()` 추가
- `domain/map/controller/MapController.java` — `PATCH /{mapId}/conquest-unit` 엔드포인트 추가
- `domain/map/service/MapServiceTest.java` — `updateConquestUnit` 단위 테스트 3개 추가

## 주요 결정 사항
- **`conquestUnit` @NotNull**: 지도 생성 시 클라이언트가 반드시 명시해야 한다. 기본값 없음. 단위가 다른 지도는 성격이 달라 묵시적 기본값은 UX 혼란을 유발할 수 있다고 판단.
- **변경 권한은 OWNER 전용**: MEMBER가 `updateConquestUnit`을 호출하면 `MAP_ACCESS_DENIED(403)`. 비멤버도 동일.
- **RegionConquest 초기화 TODO**: `conquestUnit` 변경 시 기존 정복 현황을 초기화해야 하지만, RegionConquest 미구현 상태이므로 주석으로 남겨둠.
- **totalRegionCount / conqueredRegionCount 보류**: RegionConquest 구현 이후에 MapResponse에 추가 예정.

## 다음 작업 시 참고할 점
- `conquestUnit` 변경(`updateConquestUnit`) 시 해당 지도의 RegionConquest 레코드를 초기화해야 한다 — MapService 내 TODO 주석 위치 확인.
- MapResponse에 `totalRegionCount` / `conqueredRegionCount` 추가는 RegionConquest 구현 이슈에서 처리.
- ConquestRound + RegionConquest 엔티티 구현이 다음 작업.

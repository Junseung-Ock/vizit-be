# #18 Map(공유 여행 지도) + MapMember + MapPlace 구현

- **브랜치**: feature/18-place-userplace
- **작업일**: 2026-12-28

## 작업 내용
> 여러 유저가 함께 여행 기록을 공유하는 핵심 단위인 `TravelMap`(공유 지도)과 멤버 관리(`MapMember`), 지도 내 장소 저장(`MapPlace`)을 구현했다.
> 초대는 UUID 토큰 기반 링크로 처리하며 Redis에 48시간 TTL로 저장한다.
> 정복 트리거는 이 도메인이 아닌 추후 구현될 `VerificationPhoto`에서 담당한다.

## 변경된 파일
- `domain/map/entity/TravelMap.java` — 공유 여행 지도 엔티티 (name 최대 50자, status: ACTIVE/COMPLETED)
- `domain/map/entity/MapMember.java` — 지도-유저 연결, (map_id, user_id) unique 제약, role: OWNER/MEMBER
- `domain/map/entity/MapPlace.java` — 지도 내 장소 저장, (map_id, kakao_place_id) unique 제약
- `domain/map/entity/MapStatus.java` — ACTIVE / COMPLETED enum
- `domain/map/entity/MapMemberRole.java` — OWNER / MEMBER enum
- `domain/map/repository/TravelMapRepository.java` — 기본 JPA Repository
- `domain/map/repository/MapMemberRepository.java` — findByUserId, findByMapId, existsByMapIdAndUserId, countByMapId
- `domain/map/repository/MapPlaceRepository.java` — findByMapId, existsByMapIdAndKakaoPlaceId
- `domain/map/service/MapService.java` — 지도 생성/조회/나가기, 초대 링크 생성/참여
- `domain/map/service/MapPlaceService.java` — 장소 저장/목록/삭제
- `domain/map/controller/MapController.java` — 지도 및 초대 API
- `domain/map/controller/MapPlaceController.java` — 장소 API
- `domain/map/dto/*.java` — 요청/응답 DTO 7개
- `global/exception/ErrorCode.java` — MAP_*, MAP_PLACE_*, MAP_INVITE_* 에러코드 추가
- `test/.../MapServiceTest.java` — 핵심 비즈니스 로직 단위 테스트 9건

## 주요 결정 사항

**정복 트리거 분리**
- `MapPlace` 저장은 개인 기록 전용. 시군구 정복은 `VerificationPhoto`(GPS 인증사진)에서만 트리거됨
- `User.roundCount` = 전국일주 완료된 Map 수 (랭킹 기준)

**초대 링크 방식**
- UUID 토큰을 `map:invite:{token}` 키로 Redis에 저장, TTL 48시간
- OWNER만 초대 링크 생성 가능 (MEMBER 시도 시 403)
- 토큰은 TTL 내 재사용 가능 (나갔다가 재참여 가능)

**동시성 처리**
- `existsBy*` 체크와 `save()` 사이 race condition → `DataIntegrityViolationException` catch
- `ConstraintViolationException`(Hibernate) 여부로 unique 제약 위반만 선별해 409 반환
- `MapMember`와 `MapPlace` 양쪽 모두 적용

**에러 코드 → HTTP 상태코드**
- `MAP_NOT_FOUND` → 404
- `MAP_ACCESS_DENIED` → 403 (비멤버 접근, MEMBER의 초대 링크 생성 시도)
- `MAP_MEMBER_ALREADY_EXISTS` → 409
- `MAP_OWNER_CANNOT_LEAVE` → 400
- `MAP_PLACE_NOT_FOUND` → 404
- `MAP_PLACE_ALREADY_EXISTS` → 409
- `MAP_INVITE_NOT_FOUND` → 404 (만료되거나 잘못된 토큰)

**후속 이슈로 분리한 항목**
- #20 MapPlace 목록 조회 커서 기반 페이지네이션
- #21 MapService N+1 쿼리 최적화 (getMyMaps, getMap)

## 다음 작업 시 참고할 점
- 역지오코딩(`KakaoLocalClient` 확장) → `VerificationPhoto` 저장 시 좌표 → `sigunguCode` 변환에 필요
- `TravelMap.complete()` 메서드는 전국일주 회차 종료 기능 구현 시 사용
- `MapMemberRole.OWNER` 권한 체크 패턴: `mapMemberRepository.findByMapIdAndUserId` → role 비교

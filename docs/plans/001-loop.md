---
round: 2
result: pass   # running / pass
---

# 001 A 검증 루프

| 회차 | 실패한 곳 | 원인 | 되돌아간 단계 | 조치 |
| --- | --- | --- | --- | --- |
| 1 | reviewer: 반드시 고침 2건 | 큰 사진을 통째로 읽다 메모리 부족이 나면 `Exception`만 잡아서 앱이 죽음. 저장 후 적용이 실패해도 latest와 DataStore가 새 사진으로 바뀜 | 구현 | 50MB 상한과 OOM → IOException 변환. `save`는 pending.png에만 쓰고, `apply`가 성공해야 latest와 DataStore를 바꿈 |
| 1 | 에뮬레이터: "사진 고르기"에서 크래시 | Pixel 9 API 35 에뮬레이터에 시스템 사진 선택기(`PICK_IMAGES`)가 없음. `PickVisualMedia`가 있다고 판단하고 실행해서 `ActivityNotFoundException` | 구현 | 없으면 `GetContent("image/*")`로 대체. 이것도 저장소 권한이 필요 없음 |
| 1 | 에뮬레이터: 적용 후 위젯이 안 바뀜 | 데이터를 `provideContent` 밖에서 읽음. Glance 세션이 살아 있는 동안 `updateAll`은 다시 그리기만 해서 옛 값이 남음. glance-widget 스킬의 안내가 틀렸음 | 구현 | `provideContent` 안에서 Flow를 `collectAsState`. 같은 경로를 덮어써도 Flow가 내보내도록 적용 시각도 저장. 스킬 문서 고침 |
| 1 | 빌드: `:app:kspDebugKotlin` 실패 | KSP 2.3.15 증분 처리가 다른 모듈이 바뀔 때 "Number of loaded files in snapshots differs"로 깨짐 (3번 재현) | 구현 | `gradle.properties`에 `ksp.incremental.intermodule=false`. 이후 소스를 바꿔 증분 빌드 4번 통과 |
| 2 | 통과 (reviewer 반드시 고침 없음, qa 체크리스트 작성, 테스트 20개 통과) | | | 고치면 좋음 6건 반영 후 테스트·lint·빌드·에뮬레이터 다시 확인 |

## 설계서와 다르게 한 것

- 클래스 이름도 `Generate*` → `Home*` (모듈 이름 변경에 맞춤)
- `WallpaperRepository.readPhoto(uri)`, `ApplyWallpaperUseCase.fromPhoto(uri)` 추가. domain이 `Uri`를 모르므로 문자열로 받음
- `save`는 적용 대기 파일(pending.png)에 쓰고, `apply` 성공 뒤에 latest로 바꿈 (리뷰 반영)
- 위젯 갱신 `updateAll`은 feature끼리 참조하지 않게 app의 `MainActivity`에서 `HomeRoute(onApplied)`로 연결
- "저장소 권한 없음"은 lint 대신 app 단위 테스트 `ManifestPermissionTest`가 병합된 Manifest를 읽어 확인
- 간격 토큰 `Spacing`을 `core:designsystem`에 임시로 추가 (Figma 변수 전까지)

## 보류한 것

- 위젯 색·간격 토큰화(feature:widget → designsystem 의존), Robolectric 추가: 민주 결정 (12/11) 나중에. Figma 디자인이 나오면 다시 정한다.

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

# 001 B 검증 루프

| 회차 | 실패한 곳 | 원인 | 되돌아간 단계 | 조치 |
| --- | --- | --- | --- | --- |
| 1 | 컴파일: `HomeScreen.kt`에서 `Preview.Photo`를 못 찾음 | 미리보기 상태 타입 이름 `Preview`가 Compose `@Preview` import와 겹침 | 구현 | `PreviewImage`로 이름 바꿈 |
| 1 | 빌드: `:feature:widget:kspDebugKotlin` 실패 (2번) | A에서 넣은 `ksp.incremental.intermodule=false`로도 KSP 스냅샷 오류가 다시 남 | 구현 | `clean`으로 넘겼다가 세 번째에 `ksp.incremental=false`로 증분 처리를 끔 |
| 1 | reviewer: 고침 4건 | 기록 없음, 한도 맵이 계속 커지고 기기 ID를 바꾸면 한도 우회, 설계서에 없는 google-genai 의존성, 파싱 오류 문구가 응답에 그대로 나감 | 구현 | 기기 ID는 UUID 형식만 받음, 날짜가 바뀌면 지난 기록 지움, 파싱 오류는 고정 문구. 의존성과 서버 전체 하루 상한은 민주 결정으로 넘김 (아래 "보류한 것") |
| 1 | reviewer: 고치면 좋음 9건 중 5건 반영 | | 구현 | 502 컨트롤러 테스트, real 키 확인을 서버 시작 때로, 어색한 줄바꿈, 200인데 PNG가 아니면 서버 오류, 다시 시도는 시간 초과·서버·네트워크 오류에서만 보이고 하루 한도면 만들기 막음 |
| 2 | 통과 (reviewer 새 고침 없음) | | | 고치면 좋음 1건 반영: 하루 한도로 막힌 뒤 문장을 고치면 다시 만들 수 있게. 테스트 추가 |

## 설계서와 다르게 한 것

- `WallpaperService`를 `WallpaperController.kt` 안에 둠 (같은 기능, 파일 하나)
- 앱에 `network_security_config.xml` 추가. 평문 http는 localhost만 허용 (`adb reverse`용). 배포 서버가 생기면 지운다
- `core:network`가 retrofit·okhttp를 `api`로 노출. `core:data`가 응답 코드와 클라이언트 설정을 써야 해서
- `HomeState.preview`를 `PreviewImage`(Photo / Generated)로 묶음. 사진과 생성 이미지가 같은 미리보기·적용 흐름을 씀
- 에러 종류에 `Timeout`, `Network` 추가 (400·429·502 말고 앱 쪽 시간 초과와 연결 실패). 서버의 모델 시간 초과는 502로 오므로 앱에서는 `Server`로 보임
- `ImageGenerationError`는 `ImageGeneratorRepository.kt`에 둠
- 서버 기기 ID는 UUID 형식만 받음 (설계서는 형식을 정하지 않음)
- 서버에 `com.google.genai:google-genai:2.9.0` 추가 (real 프로필 `GeminiImageGenerator`용). 설계서엔 "새 라이브러리 없음"으로 되어 있음

## 보류한 것 (B)

- google-genai 의존성을 설계서에 넣을지: 민주 결정 필요. real 전용인데 fake·테스트 클래스패스에도 들어감
- 서버 전체 하루 상한: 기기 ID를 계속 새로 만들면 기기당 20장 한도를 넘길 수 있음. 지금은 서버가 노트북 localhost에서만 떠서 위험이 작음. 민주 결정 필요
- `messageRes()` 문구 매핑 테스트, `Generated.equals`의 바이트 비교, 이모지 길이(UTF-16) 안내, `WallpaperApi`를 감싸서 `implementation`으로 되돌리기: 나중에

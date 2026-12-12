---
spec: 001
status: approved   # 민주 승인 2026-12-11 (추천값으로)
---

# 001 설계: 사진이나 한 줄로 위젯·배경화면 만들기

기획서: `docs/specs/001-wallpaper-widget.md`

## 나눠서 만들 순서

PR 두 개로 나눈다. A만 끝나도 실기기에서 기본 기능이 돈다.

- A. 사진 선택 → 미리보기 → 배경화면·위젯 적용 (서버 없음)
- B. AI 생성: 서버 `POST /api/v1/wallpapers`(fake) + 앱 입력 화면

## 데이터 흐름

1. 사진: Photo Picker(`PickVisualMedia`)가 `Uri`를 준다. AI: 서버가 PNG 바이트를 준다.
2. `ApplyWallpaperUseCase`가 이미지를 9:16로 가운데 잘라 `filesDir/wallpaper/latest.png`에 저장하고, 문장(AI일 때만)을 DataStore에 저장한다.
3. `WallpaperManager.setBitmap(..., FLAG_SYSTEM or FLAG_LOCK)`로 적용한다.
4. `BloomWidget().updateAll(context)`로 위젯을 갱신한다. 위젯은 저장된 파일을 축소해서 읽는다.

## 바꿀 파일

| 모듈 | 파일 | 내용 | PR |
| --- | --- | --- | --- |
| core:domain | `model/Wallpaper.kt` | 파일 경로, 문장(nullable) | A |
| core:domain | `WallpaperRepository.kt` | `save(bytes, prompt)`, `latest(): Flow<Wallpaper?>`, `apply()` 인터페이스 | A |
| core:domain | `ApplyWallpaperUseCase.kt` | 저장 → 적용 순서 | A |
| core:data | `WallpaperRepositoryImpl.kt` | 파일 저장, 9:16 자르기, DataStore, WallpaperManager | A |
| core:data | `di/DataModule.kt` | Hilt 바인딩 | A |
| feature:generate | `GenerateContract.kt` | State(미리보기, 입력, 로딩, 에러), SideEffect(사진 선택기 열기, 적용 완료) | A, B |
| feature:generate | `GenerateViewModel.kt` | 사진 선택 결과 → 미리보기 → 적용 | A |
| feature:generate | `GenerateScreen.kt` | "사진 고르기", 미리보기(Coil), "배경화면으로 설정" | A |
| feature:widget | `BloomWidget.kt` | 마지막 이미지 + 문장, 탭하면 앱 열기. Hilt `EntryPoint`로 Repository 읽기 | A |
| app | `AndroidManifest.xml` | `SET_WALLPAPER` 권한 | A |
| core:domain | `GenerateImageUseCase.kt`, `ImageGeneratorRepository.kt` | 한 줄 → 바이트 | B |
| core:network | `WallpaperApi.kt`, `di/NetworkModule.kt` | Retrofit, 타임아웃 40초, 기본 주소 `http://localhost:8080`(adb reverse) | B |
| core:data | `ImageGeneratorRepositoryImpl.kt` | 응답 코드 → 에러 종류(400·429·502·시간 초과) | B |
| feature:generate | 위 3개 파일 | "AI로 만들기", 60자 제한, 로딩, 에러 문구, 다시 시도 | B |
| server | `WallpaperController.kt` | `POST /api/v1/wallpapers` `{prompt, deviceId}` → `image/png` | B |
| server | `ImageGenerator.kt`, `FakeImageGenerator.kt` | 인터페이스, fake는 리소스 PNG 반환 | B |
| server | `GeminiImageGenerator.kt` | real 프로필. 테스트에선 안 씀 | B |
| server | `DailyQuota.kt` | 기기당 하루 20장, 메모리 저장 | B |

새 라이브러리는 없다. 문자열은 전부 `strings.xml`.

## 테스트

A
- [ ] `GenerateViewModelTest`: 사진 선택 → 미리보기 상태, 적용 성공 → SideEffect (orbit-test)
- [ ] `ApplyWallpaperUseCaseTest`: 저장 후 적용 순서, 저장 실패 시 적용 안 함 (가짜 Repository)
- [ ] 9:16 가운데 자르기 계산 함수 단위 테스트 (가로·세로·정사각 사진)
- [ ] 권한 요청 없이 동작: Manifest에 저장소 권한이 없는지 lint 확인

B
- [ ] `GenerateViewModelTest`: 빈 입력·61자 → 버튼 비활성, 에러 종류별 문구
- [ ] `ImageGeneratorRepositoryImplTest`: MockWebServer로 200·400·429·502·시간 초과
- [ ] 서버 `WallpaperControllerTest`: fake로 PNG 반환, 61자 400, 21번째 429
- [ ] 서버 `DailyQuotaTest`: 날짜가 바뀌면 초기화

실기기(민주): `docs/plans/001-qa.md`에 기획서 완료 기준 그대로 체크리스트

## 민주가 정한 것 (12/11)

- `feature:generate`를 `feature:home`으로 바꾼다. (위 표의 feature:generate는 feature:home으로 읽는다)
- 배경화면 적용 코드는 새 모듈 없이 `core:data`에 둔다.
- 위젯은 2x2 기본, 4x2까지 늘릴 수 있게 한다.
- B의 `deviceId`는 설치할 때 UUID를 만들어 DataStore에 저장한다.

## 민주가 정한 것 (12/12)

- 서버에 `com.google.genai:google-genai:2.9.0`을 추가한다. real 프로필 이미지 생성기용.
- 서버 전체 하루 상한은 40장이다 (`widgetbloom.quota.global-daily-limit`). 기기당 20장은 그대로.

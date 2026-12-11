# 구조

## 모듈

```
app ──> feature:home ──────┐
   └──> feature:widget ────┼──> core:domain <── core:data ──> core:network
   └──> core:data          └──> core:designsystem
```

- feature는 `core:domain`, `core:designsystem`만 본다. 구현체는 `app`의 Hilt 그래프가 연결한다.
- `core:domain`은 안드로이드 의존성이 없다 (JVM 모듈).
- 화면 상태는 Orbit `ContainerHost`. 화면마다 `XxxContract.kt`(State, SideEffect), `XxxViewModel.kt`, `XxxScreen.kt`.

## 데이터 흐름 (001)

1. `feature:home`에서 사진을 고른다 (Photo Picker, 기본). 또는 한 줄을 적어 AI로 만든다 (001 B)
2. AI일 때만: `core:data` → `core:network` → 서버 `POST /api/v1/wallpapers` → 서버가 Gemini `gemini-3.1-flash-image` (9:16, 1K)로 생성, PNG 반환
3. `ApplyWallpaperUseCase`: 9:16 가운데 자르기 → `filesDir/wallpaper/latest.png` 저장, DataStore에 문장(AI일 때만) 저장
4. `WallpaperManager`로 홈+잠금 화면 적용
5. 적용이 끝나면 `app`이 `BloomWidget().updateAll()` 호출 (feature끼리 참조하지 않으려고 app에서 연결). 위젯은 Hilt `EntryPoint`로 Repository를 읽는다

API, 화면 필드, 에러 처리는 001 설계서에서 확정한다.

## 서버

- 프로필 `fake`: 이미지 API를 부르지 않고 테스트용 이미지 반환. 기본값.
- 프로필 `real`: Gemini 호출. 장당 $0.067 (1K). 민주가 켠다.

# widgetbloom

사진을 고르거나 한 줄 적어 AI로 만든 이미지를 9:16 배경화면으로 만들고, 홈 화면 위젯과 기기 배경화면에 바로 적용하는 안드로이드 앱. 사진 고르기가 기본이다.
민주(minju1459)의 사이드 프로젝트. 결정은 민주가 하고, AI는 초안·구현·검토를 맡는다.

## 폴더 지도

- `android/` 멀티모듈 Gradle 프로젝트 (Kotlin, Compose, Glance, Hilt, Orbit MVI)
  - `app` 진입점, Hilt 그래프
  - `feature/home` 메인 화면. 사진 고르기·AI 생성 → 미리보기 → 적용
  - `feature/widget` Glance 위젯
  - `core/domain` 순수 Kotlin. 모델, Repository 인터페이스, UseCase
  - `core/data` Repository 구현, DataStore
  - `core/network` Retrofit, API 정의
  - `core/ui` 테마와 디자인 토큰
  - `build-logic/convention` 공통 Gradle 설정 (convention plugin)
  - 버전은 전부 `gradle/libs.versions.toml`
- `server/` Spring Boot. 이미지 생성 API 중계. 프로필 `fake`(기본) / `real`
- `docs/` 아래 "문서" 참고
- `scripts/hooks/` Claude Code 훅
- `.github/workflows/` CI

## 의존 방향

`app → feature:* → core:domain ← core:data → core:network`
feature는 다른 feature와 core:data를 직접 참조하지 않는다. 자세한 건 `docs/architecture.md`.

## 명령

```
cd android && ./gradlew assembleDebug testDebugUnitTest lintDebug spotlessCheck
cd android && ./gradlew :app:installDebug
cd server && ./gradlew test spotlessCheck
cd server && ./gradlew bootRun          # fake 프로필
adb reverse tcp:8080 tcp:8080           # 실기기 → 노트북 서버
```

## 일하는 순서

기능 하나씩, 아래 순서를 건너뛰지 않는다.

1. 기획서 `docs/specs/NNN-*.md` (민주가 씀)
2. `/plan-feature NNN` → `docs/plans/NNN-plan.md` (`status: draft`)
3. 민주가 읽고 `status: approved`로 바꿈. 그 전에는 `android/`, `server/` 코드 수정이 훅에서 막힌다.
4. `/build-feature NNN` → 테스트 먼저, 구현, 검증 루프(테스트·reviewer·qa). 실패하면 원인 단계(구현 또는 설계)로 되돌아감. 3회 넘으면 훅이 막고 민주에게 넘김. 기록은 `docs/plans/NNN-loop.md`
5. 민주가 실기기에서 `docs/plans/NNN-qa.md` 확인
6. 민주가 머지. push·머지는 AI가 하지 않는다.

main은 항상 초록으로 둔다. 작업은 `feat/NNN-이름` 브랜치 → PR. push 전에 `scripts/check-all.sh`(CI와 같은 검사)가 pre-push 훅으로 돈다. 처음 clone하면 `git config core.hooksPath .githooks` 한 번 실행.

화면 구현은 `/figma-to-compose <figma-url>`.

## 문서

- `docs/architecture.md` 모듈 구조, 데이터 흐름, API
- `docs/conventions.md` 안드로이드 폴더·이름·DI·화면 컨벤션
- `docs/writing.md` 문서·커밋 문체 규칙 (금지 표현 포함)
- `docs/specs/` 기획서, `docs/plans/` 설계·리뷰·QA
- `docs/log/YYYY-MM-DD.md` 날짜별 기록. "내가 판단·검증한 것" 칸은 민주만 쓴다.

## 지켜야 할 것

- 이미지 생성 API(`real` 프로필) 호출, 외부 서비스 가입·결제, push는 민주에게 먼저 묻는다. 훅과 권한 설정으로도 막혀 있다.
- API 키는 서버 환경변수 `GEMINI_API_KEY`로만. 앱에 키를 넣지 않는다.
- AI가 틀린 걸 발견하면 고치는 것과 별개로, 같은 실수를 막는 규칙이나 검사를 하나 추가하고 로그에 남긴다.
- 커밋: `feat(scope): 설명` 형식, 짧은 한국어. AI가 만든 커밋엔 `Co-Authored-By: Claude` 트레일러를 단다 (`scripts/stats.sh`가 이걸로 비율을 센다).

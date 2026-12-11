# widgetbloom

사진을 고르거나 한 줄을 적으면 배경화면과 위젯이 되는 안드로이드 앱입니다.

"비 오는 밤 네온 골목, 고양이 한 마리" 같은 문장을 입력하면 AI가 9:16 이미지를 만들고,
홈 화면 위젯과 기기 배경화면에 같은 이미지가 함께 적용됩니다.

<!-- 1차 완성 후 실기기 녹화 GIF를 여기에 넣는다 -->

> 지금은 1차 목표(위젯 1개 + AI 배경화면 생성 1개)를 만드는 중입니다. 진행 상황은 [작업 기록](docs/log/)에 날짜별로 있습니다.

<br>

## 이 저장소에서 보여주고 싶은 것

앱 자체보다 **AI 코딩 에이전트와 일하는 방식**입니다.
기획과 디자인, 최종 판단은 제가 하고, Claude Code는 설계 초안·구현·리뷰를 맡습니다.
그 경계를 말로 약속하지 않고 훅과 CI로 강제했습니다.

```mermaid
flowchart LR
    A[기획서<br/>민주] --> B[설계서 초안<br/>AI]
    B --> C{승인<br/>민주}
    C -- approved --> D[테스트 → 구현<br/>AI]
    D --> E[테스트 · 리뷰 · QA<br/>AI 에이전트]
    E -- 실패 --> D
    E -- 설계 문제 --> B
    E -- 통과 --> F{실기기 확인<br/>민주}
    F --> G[PR · 머지<br/>민주]
```

| 단계 | 누가 | 어떻게 강제하나 |
| --- | --- | --- |
| 기획, 디자인(Figma) | 민주 | `docs/specs/` |
| 설계 초안 | AI | `/plan-feature` 스킬 |
| 설계 승인 | 민주 | 승인 전엔 앱·서버 코드 수정이 훅에서 막힘 |
| 구현, 테스트 | AI | 파일 저장마다 포맷, 턴 끝날 때 빌드·테스트 자동 실행 |
| 리뷰, QA 체크리스트 | AI 에이전트 2개 | 실패하면 구현이나 설계로 되돌아감, 3회 넘으면 멈추고 민주에게 넘김 |
| 실기기 확인, 머지 | 민주 | main 직접 push 차단, push 전 CI와 같은 검사 |

AI가 틀린 일과 그때 추가한 규칙은 [docs/log/](docs/log/)에 남기고 있습니다.

<br>

## 기술 스택

| 영역 | 사용 |
| --- | --- |
| Android | Kotlin, Jetpack Compose, Glance(App Widget), Hilt, Orbit MVI, Retrofit, DataStore |
| 빌드 | 멀티모듈, version catalog, build-logic convention plugin |
| Server | Kotlin, Spring Boot, Gemini `gemini-3.1-flash-image` |
| 자동화 | Claude Code(hooks, skills, subagents), GitHub Actions, Dependabot |

<br>

## 구조

```
android/
├── app                     진입점, Hilt 그래프
├── feature/home            사진·한 줄 → 미리보기 → 적용
├── feature/widget          Glance 위젯
├── core/domain             모델, UseCase (순수 Kotlin)
├── core/data               Repository 구현
├── core/network            API
├── core/designsystem       테마, 디자인 토큰
└── build-logic             공통 Gradle 설정
server/                     이미지 생성 API 중계 (키는 서버에만)
docs/                       기획서, 설계서, 작업 기록
.claude/                    규칙, 스킬, 에이전트, 훅 설정
```

의존 방향은 `app → feature → core:domain ← core:data → core:network` 입니다.

<br>

## 실행

```bash
git config core.hooksPath .githooks       # push 전 검사, main 직접 push 차단

cd server && ./gradlew bootRun            # 기본은 fake 프로필 (이미지 API 호출 없음)
adb reverse tcp:8080 tcp:8080             # 실기기에서 노트북 서버로
cd android && ./gradlew :app:installDebug
```

검사는 `scripts/check-all.sh` 하나로 CI와 같은 걸 로컬에서 돌립니다.

필요한 것: Android Studio 2026.2 이상(AGP 9.5), Android SDK 37.2, `ktlint`, `jq`. JDK는 Gradle이 필요한 버전을 받습니다 (foojay toolchain resolver).

<br>

## 참고한 글

- OpenAI, [Harness engineering](https://openai.com/ko-KR/index/harness-engineering/)
- Anthropic, [Effective harnesses for long-running agents](https://anthropic.com/engineering/effective-harnesses-for-long-running-agents)
- Anthropic, [Harness design for long-running apps](https://anthropic.com/engineering/harness-design-long-running-apps)
- Google, [Now in Android](https://github.com/android/nowinandroid) (모듈 구조, CI)

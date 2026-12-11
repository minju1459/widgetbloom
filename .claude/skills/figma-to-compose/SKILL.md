---
name: figma-to-compose
description: 민주가 Figma 링크를 주며 화면이나 위젯을 코드로 옮겨 달라고 할 때. "/figma-to-compose <figma-url>" 형태로 링크를 받는다. 승인된 설계서가 있어야 한다.
---

# Figma → Compose / Glance

디자인은 민주가 한다. 이 스킬은 Figma 프레임을 디자인 토큰을 지키는 코드로 옮기고, 민주가 눈으로 비교할 자료를 남긴다.

## 사전 조건

- 공식 Figma MCP 연결: `claude mcp add --transport http figma https://mcp.figma.com/mcp`
- 해당 기능의 `docs/plans/NNN-plan.md`가 `status: approved`

## 1. 링크 해석, 모드 고르기

- URL에서 fileKey와 node-id를 뽑는다. node-id의 `-`는 `:`로 바꾼다.
- 링크가 인자로 왔으면 다시 묻지 않는다.
- 모드를 한 번만 묻는다. 요청에 힌트("새 화면", "수정", "이 부분만")가 있으면 묻지 않는다.
  - A 새 화면: `XxxContract.kt`, `XxxViewModel.kt`, `XxxScreen.kt`
  - B 기존 화면 수정: 바뀐 부분만 Edit
  - C 섹션 추가: Composable 하나를 기존 화면에 넣음
  - W 위젯: `feature/widget`에 Glance로 (`glance-widget` 스킬 먼저 읽기)

## 2. Figma 읽기

- `get_design_context`로 레이어 구조, Auto Layout, 텍스트, 컴포넌트를 읽는다.
- `get_screenshot`으로 프레임 이미지를 받아 `docs/plans/NNN-figma/<프레임명>.png`에 저장한다.
- Figma 변수(색·글꼴·간격)가 `core:designsystem`에 없으면 먼저 거기 토큰으로 추가하고, 추가 목록을 민주에게 보여준다.

## 3. 변환

규칙 표는 `references/mapping.md`. 핵심만:

- 색, 글꼴, 간격, 모서리: `core:designsystem` 토큰만. `Color(0xFF...)`, 숫자 `sp` 하드코딩 금지. 토큰이 없으면 `// TODO 토큰 없음: #RRGGBB`.
- 텍스트: 모듈 `strings.xml`에 `<화면명>_<용도>`로 추가하고 `stringResource`.
- 반복 아이템은 `LazyColumn`/`LazyRow`, 데이터 연결은 State 필드로.
- State 필드는 설계서에 있는 것만 만든다. Figma만 보고 필드를 지어내지 않는다.
- `XxxScreen`은 state만 받는 함수로, `@Preview`를 단다.
- 모드 W는 Glance 컴포넌트로만 만든다. Compose 컴포넌트를 쓰지 않는다.

## 4. 확인

1. 빌드·린트 통과 (`./gradlew :feature:<이름>:testDebugUnitTest lintDebug spotlessCheck`)
2. 하드코딩 검사: 바뀐 파일에서 `Color(0x`, `\.sp\b`(토큰 파일 제외), `Text("` 를 grep. 나오면 고친다.
3. Figma 레이어 순서, 간격, 텍스트를 코드와 한 줄씩 대조해 표로 남긴다: `docs/plans/NNN-figma/compare.md`
4. Preview 스크린샷(Android Studio 또는 스크린샷 테스트)과 2번의 Figma 이미지를 나란히 두고, **같은지는 민주가 판단한다.** AI는 "일치함"이라고 쓰지 않는다.

## 5. 보고

생성·수정 파일, 새 토큰, TODO 남은 곳, 민주가 볼 비교 파일 경로만 짧게.

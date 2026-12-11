---
paths:
  - "android/**"
---

# 안드로이드 규칙

- 모듈 의존 방향은 `docs/architecture.md`를 따른다. feature끼리, feature → core:data 참조 금지.
- 화면은 Orbit MVI. 화면마다 `XxxContract.kt`, `XxxViewModel.kt`(`@HiltViewModel`, `ContainerHost`), `XxxScreen.kt`.
- Screen은 `XxxRoute`(ViewModel 연결)와 `XxxScreen`(state만 받는 순수 Composable)으로 나누고, `XxxScreen`엔 `@Preview`를 단다.
- 문자열은 `strings.xml` + `stringResource`. 색·글꼴·간격은 `core:designsystem` 토큰만 쓴다.
- 새 라이브러리는 `gradle/libs.versions.toml`에 먼저 추가하고, 공통 설정은 `build-logic` convention plugin에 둔다.
- ViewModel 로직은 `orbit-test`로 단위 테스트를 쓴다.
- Glance 위젯은 `.claude/skills/glance-widget/SKILL.md`를 먼저 읽는다.

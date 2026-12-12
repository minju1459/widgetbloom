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
- 버전(라이브러리, AGP, compileSdk)을 바꾸면 `assembleDebug`까지 돌려 `checkDebugAarMetadata` 통과를 확인한다. 빌드를 못 돌린 버전 변경은 커밋하지 않는다.
- AGP를 올리면 맥의 Android Studio가 그 AGP를 지원하는지 보고, Studio에서 Gradle sync까지 성공하는 걸 확인한다. 커맨드라인 빌드 통과만으로 끝내지 않는다.
- KSP 증분 처리는 꺼 두었다(`android/gradle.properties`). "Number of loaded files in snapshots differs"가 다시 나면 그 모듈을 `clean`하고, 로그에 남긴다.
- 맥에서 셸로 코드를 고칠 때 `sed -E`의 `\b`는 동작하지 않는다. 단어 경계가 필요하면 `perl -pi -e`를 쓴다. `timeout` 명령도 없다.

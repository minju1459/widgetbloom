---
paths:
  - "android/**"
---

# 안드로이드 규칙

- 모듈 의존 방향은 `docs/architecture.md`를 따른다. feature끼리, feature → core:data 참조 금지.
- 폴더·이름·DI·확장함수·화면 구조는 `docs/conventions.md`를 따른다. 새 파일을 만들기 전에 읽는다.
- 화면은 Orbit MVI. `contract/`, `viewmodel/`, `screen/`(Route + Screen + Preview), `component/`로 나눈다.
- 문자열은 `strings.xml` + `stringResource`. 색·글꼴·간격은 `core:ui` 토큰만 쓴다.
- 새 라이브러리는 `gradle/libs.versions.toml`에 먼저 추가하고, 공통 설정은 `build-logic` convention plugin에 둔다.
- ViewModel 로직은 `orbit-test`로 단위 테스트를 쓴다.
- Glance 위젯은 `.claude/skills/glance-widget/SKILL.md`를 먼저 읽는다.
- 버전(라이브러리, AGP, compileSdk)을 바꾸면 `assembleDebug`까지 돌려 `checkDebugAarMetadata` 통과를 확인한다. 빌드를 못 돌린 버전 변경은 커밋하지 않는다.
- AGP를 올리면 맥의 Android Studio가 그 AGP를 지원하는지 보고, Studio에서 Gradle sync까지 성공하는 걸 확인한다. 커맨드라인 빌드 통과만으로 끝내지 않는다.
- KSP 증분 처리는 꺼 두었다(`android/gradle.properties`). "Number of loaded files in snapshots differs"가 다시 나면 그 모듈을 `clean`하고, 로그에 남긴다.
- 맥에서 셸로 코드를 고칠 때 `sed -E`의 `\b`는 동작하지 않는다. 단어 경계가 필요하면 `perl -pi -e`를 쓴다. `timeout` 명령도 없다.
- DI는 레이어별 `object XxxModule` + `@Provides @Singleton fun provideXxx(impl: XxxImpl): Xxx = impl`. `@Binds`는 쓰지 않는다.
- 데이터 흐름은 Service → DataSource → RepositoryImpl. Repository는 `Result<T>`를 돌려주고 예외를 밖으로 던지지 않는다.
- DTO는 `Request/Response{동사}{이름}Dto`, `@Serializable` + 필드마다 `@SerialName`.
- 확장함수는 `{타입}Ext.kt`에 모은다. 클래스 파일 하단에 private 헬퍼를 늘어놓지 않는다.
- 파일을 쪼갤 때 import를 통째로 복사하지 않는다. ktlint(android_studio 스타일)는 안 쓰는 import를 잡지 않으니, 옮긴 뒤 IDE "Optimize Imports"나 컴파일 경고로 확인한다.

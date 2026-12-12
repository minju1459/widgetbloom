# 안드로이드 컨벤션

민주의 예전 프로젝트(YELLO) 구조를 기준으로 하고, widgetbloom의 멀티모듈에 맞게 줄였다. 민주 결정 (12/12): YELLO 기준, UseCase는 유지.

## 모듈 안 폴더

| 모듈 | 폴더 |
| --- | --- |
| core:domain | `entity/`, `repository/`, `usecase/`, `util/` |
| core:data | `datasource/`(인터페이스), `datasource/remote/`, `datasource/local/`(Impl), `repository/`(Impl), `util/`, `util/extension/`, `di/` |
| core:network | `service/`(Retrofit), `model/request/`, `model/response/`, `di/` |
| core:ui | `theme/`, `component/`, `extension/` |
| feature:* | `contract/`, `viewmodel/`, `screen/`, `component/`, `model/`, `util/extension/`. 위젯은 루트에 `XxxWidget`·`XxxReceiver`, Hilt EntryPoint는 `di/` |

파일 하나에 클래스 하나, 파일 이름은 클래스 이름과 같다.

## DI (Hilt)

- 레이어마다 `@Module @InstallIn(SingletonComponent::class) object XxxModule`
- 이름은 `RetrofitModule`, `ServiceModule`, `DataSourceModule`, `RepositoryModule`, `DataStoreModule`
- `@Provides @Singleton fun provideXxx(impl: XxxImpl): Xxx = impl` 형태로 통일한다. Impl은 `@Inject constructor`
- 구분이 필요하면 `di/qualifier/`에 애노테이션을 둔다

## Data

- 흐름: `Service` → `DataSource`(위임만) → `RepositoryImpl`(매핑, `Result`로 감싸기)
- Repository는 `suspend fun xxx(): Result<T>`. 예외는 `runCatching`으로 이 경계에서 담는다
- DTO 이름은 `Request{동사}{이름}Dto`, `Response{동사}{이름}Dto`. `@Serializable`, 모든 필드에 `@SerialName`
- 매퍼는 DTO 안 멤버 함수 `toXxx()`, 요청 쪽은 같은 파일의 `fun Xxx.toRequestDto()`

## Domain

- 모델은 접미사 없이 `entity/Wallpaper.kt`
- Repository 인터페이스는 도메인마다 하나, 함수는 `Result<T>`를 돌려준다 (Flow는 그대로)
- ViewModel은 UseCase를 쓴다. UseCase는 `{동사}{대상}UseCase`, `suspend operator fun invoke`
- 코루틴에서 `runCatching` 대신 `suspendRunCatching`(취소는 다시 던짐)

## 확장함수

- 파일 이름은 `{받는 타입}Ext.kt` (`ContextExt.kt`, `BitmapExt.kt`, `InputStreamExt.kt`)
- 여러 모듈이 쓰면 `core:ui/extension/`, 한 모듈 안에서만 쓰면 그 모듈의 `util/extension/`. 확장이 아닌 계산 함수는 `util/`
- 함수 이름은 동사로 시작하는 lowerCamel (`toast`, `decodeScaled`, `readAtMost`)

## 화면 (YELLO의 Orbit MVI)

- `contract/XxxContract.kt`: `@Immutable data class XxxState`(기본값 있는 필드), `sealed interface XxxSideEffect`
- `viewmodel/XxxViewModel.kt`: `@HiltViewModel`, `ContainerHost<XxxState, XxxSideEffect>`, `container(XxxState())`. 사용자 행동마다 `fun onXxx() = intent { reduce {} / postSideEffect() }`
- `screen/XxxScreen.kt`: `XxxRoute`가 ViewModel을 받고 `collectAsState`, `collectSideEffect`로 이동·토스트를 처리한다. `XxxScreen`은 state와 `onXxx` 람다만 받는다
- 화면 전용 컴포저블은 `component/`, 화면 모델은 `model/`
- `@Preview`는 Screen 파일 하단 private 함수, 테마로 감싼다

## build-logic

- `build-logic/convention/src/main/kotlin/{plugins,ext}/`
- 플러그인은 `plugins` 패키지, id 접두사 `widgetbloom.android.*`, 클래스 KDoc에 `plugin id`를 적는다
- 카탈로그 접근, 의존성 래퍼는 `ext/`에 모은다

## 주석

- 한국어. 클래스와 공개 함수에 한 줄 KDoc

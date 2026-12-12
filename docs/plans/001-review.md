# 001 A 리뷰

reviewer 에이전트(sonnet)가 쓴 표를 옮겼다. 조치 칸은 구현한 쪽이 적었다.

## 1회차

| 심각도 | 파일 | 내용 | 조치 |
| --- | --- | --- | --- |
| 반드시 고침 | `WallpaperRepositoryImpl.kt`, `ApplyWallpaperUseCase.kt` | 큰 사진을 `readBytes()`로 통째로 읽다 `OutOfMemoryError`가 나면 `Exception`만 잡아서 앱이 죽음 | 50MB 상한, 읽기·디코딩의 OOM을 `IOException`으로 바꿈 |
| 반드시 고침 | `WallpaperRepositoryImpl.kt` | 적용이 실패해도 latest.png와 DataStore가 새 사진으로 바뀌어 위젯에 적용 안 된 사진이 뜰 수 있음 | `save`는 pending.png에만 쓰고, `apply` 성공 뒤에 latest와 DataStore를 바꿈 |
| 고치면 좋음 | `MainActivity.kt` | `lifecycleScope`라 화면을 나가면 `updateAll`이 취소될 수 있음 | `NonCancellable`로 감쌈 |
| 고치면 좋음 | `BloomWidget.kt` | 읽기·디코딩 예외 처리 없음, 디코딩 실패 시 원본 크기로 읽음 | 실패하면 빈 화면, `outWidth <= 0`이면 null, OOM이면 null |
| 고치면 좋음 | `BloomWidget.kt` | 위젯이 색·간격 값을 직접 씀, 흰 글자가 밝은 사진에서 안 보임 | 글자 뒤 반투명 배경만 추가. 토큰은 feature:widget → designsystem 의존 추가가 필요해 민주 확인 후 |
| 고치면 좋음 | `BloomWidget.kt` | 사진일 때 이미지 설명이 null, 위젯 테스트 없음 | 기본 설명 문자열 추가. 위젯 테스트는 비트맵을 쓰려면 Robolectric이 필요해 보류 (민주 확인) |
| 고치면 좋음 | `WallpaperRepositoryImpl.kt` | 자르기 계산만 테스트, EXIF 회전·파일 교체·DataStore는 테스트 없음 | Robolectric 추가 여부 민주 확인. 실기기 QA에 세로 사진 항목 넣음 |
| 고치면 좋음 | `ManifestPermissionTest.kt` | 금지 목록에 `MANAGE_EXTERNAL_STORAGE`, `READ_MEDIA_VIDEO`, `READ_MEDIA_AUDIO` 없음 | 추가함 |
| 고치면 좋음 | `WallpaperRepositoryImpl.kt` | `@SuppressLint` 근거가 data 모듈에 안 보임 | 주석에 `ManifestPermissionTest` 적음 |
| 고치면 좋음 | `HomeViewModel.kt` | 확인 뒤 `reduce`라 빠른 두 번 탭에 틈이 있음, 테스트 없음 | 확인과 상태 변경을 `reduce` 안에서 한 번에. 두 번 탭 테스트 추가 (예전 코드로 바꾸면 실패하는 것 확인) |
| 고치면 좋음 | `HomeScreen.kt` | 에러가 `ApplyFailed` 한 종류 | A에서는 유지. B 설계 때 `HomeError` 확장 |
| 고치면 좋음 | `bloom_widget_info.xml` | 세로 고정인데 `maxResizeHeight`가 있음 | 지움. 4x2 확인은 실기기 QA에 넣음 |

리뷰어가 타당하다고 본 설계서와 다른 결정: `Home*` 이름 변경, `readPhoto`·`fromPhoto` 추가, 자르기 함수 위치, 위젯 갱신을 app에서 연결, Manifest 테스트로 권한 확인.

## 2회차

반드시 고침 없음. 1회차 2건이 고쳐진 것 확인. 아래는 고치면 좋음으로 나온 것과 조치.

| 심각도 | 파일 | 내용 | 조치 |
| --- | --- | --- | --- |
| 고치면 좋음 | `WallpaperRepositoryImpl.kt` | 짧은 변 기준으로 줄여 읽어서 가로 사진은 자른 폭이 1080보다 작아짐 (4000x3000 → 843x1500) | 자른 폭 기준 `sampleSizeFor`로 바꾸고 테스트 2개 추가 |
| 고치면 좋음 | `WallpaperRepositoryImpl.kt` | 배경화면이 바뀐 뒤 파일 교체·DataStore 갱신이 취소될 수 있음 | `setStream` 뒤 부분을 `NonCancellable`로 감쌈 |
| 고치면 좋음 | `ApplyWallpaperUseCase.kt` | 돌려주는 `Wallpaper`가 적용 뒤 없어지는 pending 경로 | `apply`가 최종 latest 경로를 돌려주게 바꿈 |
| 고치면 좋음 | `WallpaperRepositoryImpl.kt` | 파일 길이를 모르면 50MB 상한을 건너뜀 | 읽으면서 상한을 넘으면 바로 멈추는 `readAtMost` |
| 고치면 좋음 | `BloomWidget.kt` | 2의 거듭제곱으로만 줄여 1080x1920이 270x480이 됨 | 줄여 읽은 뒤 긴 변을 720에 맞춤 |
| 고치면 좋음 | `HomeScreen.kt` | 대체 선택기도 없으면 크래시 | 잡아서 "사진을 고를 수 있는 앱이 없어요" 안내 |

# 001 B 리뷰

## 1회차

| 심각도 | 파일 | 내용 | 조치 |
| --- | --- | --- | --- |
| 반드시 고침 | 커밋 전체 | `docs/log/` 변경이 없어 docs-check CI가 깨짐 | 12/12 기록 추가 |
| 반드시 고침 | `DailyQuota.kt` | 기기 ID 키를 지우는 곳이 없어 맵이 계속 커짐. ID를 바꾸면 한도 우회 | 날짜가 바뀌면 지난 기록 지움, 기기 ID는 UUID 형식만. 서버 전체 상한은 민주 결정 |
| 반드시 고침 | `server/build.gradle.kts` | google-genai 2.9.0이 설계서에 없음 | 코드는 그대로 두고 민주 결정으로 넘김 |
| 반드시 고침 | `WallpaperController.kt` | JSON 파싱 오류 문구(내부 클래스 이름)가 응답에 나감 | 고정 문구 "잘못된 요청", 테스트 추가 |
| 고치면 좋음 | `WallpaperControllerTest.kt` | 502를 컨트롤러에서 확인하지 않음 | 실패하는 생성기로 바꾼 `WallpaperFailureTest` 추가 |
| 고치면 좋음 | `GeminiImageGenerator.kt` | 키 누락을 첫 요청에서야 앎 | 빈을 만들 때 확인 |
| 고치면 좋음 | 서버·domain 여러 곳 | 어색한 줄바꿈 | 변수로 빼서 한 줄로 |
| 고치면 좋음 | `core:network` | retrofit·okhttp를 `api`로 노출 | 지금은 둠. 나중에 감싸기 |
| 고치면 좋음 | `HomeScreen.kt` | 입력 오류·하루 한도에도 "다시 시도" | 시간 초과·서버·네트워크만 "다시 시도", 하루 한도면 만들기 막음. 테스트 2개 |
| 고치면 좋음 | `HomeContract.kt` | 큰 PNG를 `contentEquals`로 비교 | 나중에 |
| 고치면 좋음 | `ImageGeneratorRepositoryImpl.kt` | 200인데 PNG가 아니면 미리보기가 조용히 빔 | PNG 시그니처 확인, 아니면 Server. 테스트 추가 |
| 고치면 좋음 | `HomeViewModelTest.kt` | 에러 문구 매핑 자체는 테스트 안 함 | 나중에 |
| 고치면 좋음 | `WallpaperController.kt` | 글자 수가 UTF-16 기준 | 나중에 |

리뷰어가 받아들인 설계서와 다른 결정: Service 위치, localhost 평문 허용, `PreviewImage`, `Timeout`·`Network` 추가, 에러 타입 위치. 의존 방향 위반 없음.

## 2회차

새 고침 없음. 1회차 고침 중 파싱 오류 문구는 해결, 한도 맵·기기 ID는 일부 해결(UUID 형식과 날짜 정리는 들어갔지만 매 요청 새 UUID로 한도를 넘는 건 막지 못함), 의존성은 민주 결정 대기. 고치면 좋음 5건 반영 확인.

| 심각도 | 파일 | 내용 | 조치 |
| --- | --- | --- | --- |
| 고치면 좋음 | `HomeContract.kt`, `HomeViewModel.kt` | 하루 한도 막힘이 사진을 골라야만 풀림 | 문장을 고치면 에러를 지움. 테스트 추가 |
| 고치면 좋음 | `DailyQuota.kt` | 자정 직후 동시 요청이면 정리가 두 번 돌 수 있음. 기능 문제는 없음 | 그대로 둠 |

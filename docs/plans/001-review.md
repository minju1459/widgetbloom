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

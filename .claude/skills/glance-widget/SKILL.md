---
name: glance-widget
description: feature/widget 모듈에서 Glance 위젯 코드를 쓰거나 고칠 때, 위젯 갱신·이미지 표시·클릭 동작을 다룰 때.
---

# Glance 위젯 주의점

모델이 일반 Compose와 헷갈려서 자주 틀리는 것만 적는다.

- import는 `androidx.glance.*`. `androidx.compose.foundation`·`material3` 컴포넌트는 위젯 안에서 못 쓴다. `Modifier` 대신 `GlanceModifier`.
- 위젯에 넘기는 비트맵은 RemoteViews 크기 제한이 있다. 원본 9:16 이미지를 그대로 넣지 말고 위젯 크기에 맞게 줄여서 `ImageProvider(bitmap)`로 넘긴다.
- 데이터는 `provideContent { }` 안에서 Flow를 `collectAsState`로 읽는다. `provideGlance`는 세션마다 한 번만 돌고, 세션이 살아 있는 동안 `updateAll`은 다시 그리기만 한다. `provideContent` 밖에서 읽은 값은 그동안 옛 값 그대로 남는다 (001 A 에뮬레이터에서 적용 후 위젯이 안 바뀐 원인).
- DataStore 값이 이전과 같으면 Flow가 새 값을 내보내지 않는다. 같은 파일 경로를 덮어쓰면 시각 같은 바뀌는 값을 함께 저장한다.
- 세션이 없을 때를 위해 데이터가 바뀌면 `BloomWidget().updateAll(context)`도 호출한다.
- 위젯 클릭으로 앱 열기는 `actionStartActivity<MainActivity>()`가 아니라 feature 모듈이 app을 모르므로 `actionStartActivity(ComponentName(...))` 또는 Intent를 쓴다.
- 크기 대응은 `SizeMode.Responsive(setOf(...))`로 2x2, 4x2 두 크기만 정의한다.
- 테스트는 `glance-appwidget-testing`의 `runGlanceAppWidgetUnitTest`로 텍스트·이미지 노드 존재를 확인한다.

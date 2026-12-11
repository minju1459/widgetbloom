---
name: glance-widget
description: feature/widget 모듈에서 Glance 위젯 코드를 쓰거나 고칠 때, 위젯 갱신·이미지 표시·클릭 동작을 다룰 때.
---

# Glance 위젯 주의점

모델이 일반 Compose와 헷갈려서 자주 틀리는 것만 적는다.

- import는 `androidx.glance.*`. `androidx.compose.foundation`·`material3` 컴포넌트는 위젯 안에서 못 쓴다. `Modifier` 대신 `GlanceModifier`.
- 위젯에 넘기는 비트맵은 RemoteViews 크기 제한이 있다. 원본 9:16 이미지를 그대로 넣지 말고 위젯 크기에 맞게 줄여서 `ImageProvider(bitmap)`로 넘긴다.
- 데이터는 `provideGlance` 안에서 읽는다. 바뀌면 `BloomWidget().updateAll(context)`를 호출해야 화면이 갱신된다.
- 위젯 클릭으로 앱 열기는 `actionStartActivity<MainActivity>()`가 아니라 feature 모듈이 app을 모르므로 `actionStartActivity(ComponentName(...))` 또는 Intent를 쓴다.
- 크기 대응은 `SizeMode.Responsive(setOf(...))`로 2x2, 4x2 두 크기만 정의한다.
- 테스트는 `glance-appwidget-testing`의 `runGlanceAppWidgetUnitTest`로 텍스트·이미지 노드 존재를 확인한다.

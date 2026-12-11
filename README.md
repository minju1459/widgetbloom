# widgetbloom

한 줄 적으면 배경화면이 되는 안드로이드 위젯 앱.

- `android/` Kotlin, Jetpack Compose, Glance 위젯
- `server/` Kotlin Spring Boot, 이미지 생성 API 중계
- `docs/` 기획서, 설계, 작업 기록

AI(Claude Code)와 같이 만들면서, 무엇을 맡기고 무엇을 직접 판단했는지 `docs/log/`에 남기고 있다.

## 실행

서버 (기본은 fake 프로필이라 이미지 API를 부르지 않음)

```
cd server && ./gradlew bootRun
```

앱을 실기기에서 서버에 붙일 때

```
adb reverse tcp:8080 tcp:8080
```

## 처음 clone한 뒤

```
git config core.hooksPath .githooks   # push 전 로컬 검사, main 직접 push 차단
```

## 로컬 준비물

- Android Studio 2026.2 이상 (AGP 9.5), Android SDK 37.2
- JDK는 따로 안 깔아도 됨. 필요한 버전(21)을 Gradle이 받음 (foojay toolchain resolver)
- `ktlint`, `jq` (`brew install ktlint jq`): Claude Code 훅이 사용

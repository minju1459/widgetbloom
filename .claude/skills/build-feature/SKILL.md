---
name: build-feature
description: 민주가 승인한(status: approved) 설계서 docs/plans/NNN-plan.md대로 구현할 때. "/build-feature 001"처럼 번호를 받는다.
---

# 설계서 → 구현 → 리뷰 → QA 준비

1. `docs/plans/NNN-plan.md`의 `status`가 `approved`인지 확인한다. 아니면 멈춘다.
2. 설계서의 테스트 목록부터 테스트 코드로 쓰고, 실패하는 걸 확인한다.
3. 구현한다. 설계서에 없는 파일을 바꿔야 하면 멈추고 민주에게 묻는다.
4. `cd android && ./gradlew testDebugUnitTest lintDebug spotlessCheck`, 서버면 `cd server && ./gradlew test spotlessCheck`. 통과할 때까지 고친다.
5. `reviewer` 에이전트를 불러 리뷰를 `docs/plans/NNN-review.md`에 남기게 하고, 지적을 반영하거나 반영하지 않는 이유를 그 파일에 적는다.
6. `qa` 에이전트를 불러 `docs/plans/NNN-qa.md`(실기기 체크리스트)를 만들게 한다.
7. `/daily-log`로 오늘 로그의 AI 칸을 채운다.
8. 커밋은 기능 단위로, `feat(scope): 설명` + `Co-Authored-By: Claude` 트레일러. push는 하지 않는다.

## 주의

- 훅이 테스트를 대신 돌려주지만, 실패를 숨기려고 테스트를 지우거나 `@Ignore` 하지 않는다.
- AI가 틀린 걸 발견하면 로그 "AI가 틀린 것"에 원인과 추가한 규칙·검사를 적는다.

---
name: build-feature
description: 민주가 승인한(status: approved) 설계서 docs/plans/NNN-plan.md대로 구현할 때. "/build-feature 001"처럼 번호를 받는다.
---

# 설계서 → 구현 → 리뷰 → QA 준비

1. `docs/plans/NNN-plan.md`의 `status`가 `approved`인지 확인한다. 아니면 멈춘다.
2. `docs/plans/NNN-loop.md`가 없으면 만든다 (형식은 아래).
3. 설계서의 테스트 목록부터 테스트 코드로 쓰고, 실패하는 걸 확인한다.
4. 구현한다. 설계서에 없는 파일을 바꿔야 하면 멈추고 민주에게 묻는다.
5. 검증 루프 (한 바퀴 = 한 회차)
   1. 테스트·린트: `cd android && ./gradlew testDebugUnitTest lintDebug spotlessCheck`, 서버면 `cd server && ./gradlew test spotlessCheck`
   2. `reviewer` 에이전트 리뷰 → `docs/plans/NNN-review.md`
   3. `qa` 에이전트 → `docs/plans/NNN-qa.md`
   4. 셋 중 하나라도 실패(테스트 실패, 리뷰 "반드시 고침")하면 원인을 보고 되돌아간다.
      - 코드 실수면 → 4번 구현으로
      - 설계가 틀렸거나 빠졌으면 → 설계서 `status`를 `draft`로 되돌리고 고친 뒤 멈춘다. 민주가 다시 approved로 바꿔야 코드 수정이 풀린다.
   5. 회차마다 `NNN-loop.md`에 한 줄 남기고 frontmatter `round`를 1 올린다.
   6. `round`가 3을 넘으면 훅이 코드 수정을 막는다. 멈추고 민주에게 지금까지의 원인 목록을 보여준다.
6. 루프를 통과하면 `NNN-loop.md`의 `result`를 `pass`로 바꾸고, 민주에게 실기기 QA(`NNN-qa.md`)를 요청한다. 민주 QA에서 실패하면 그 항목을 루프 기록에 추가하고 5번부터 다시 돈다.
7. `/daily-log`로 오늘 로그의 AI 칸을 채운다. 루프에서 나온 실패는 "AI가 틀린 것"으로 옮긴다.
8. 커밋은 기능 단위로, `feat(scope): 설명` + `Co-Authored-By: Claude` 트레일러. push는 하지 않는다.

### `NNN-loop.md` 형식

```markdown
---
round: 1
result: running   # running / pass
---

| 회차 | 실패한 곳 | 원인 | 되돌아간 단계 | 조치 |
| --- | --- | --- | --- | --- |
```

## 주의

- 훅이 테스트를 대신 돌려주지만, 실패를 숨기려고 테스트를 지우거나 `@Ignore` 하지 않는다.
- AI가 틀린 걸 발견하면 로그 "AI가 틀린 것"에 원인과 추가한 규칙·검사를 적는다.

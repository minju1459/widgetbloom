---
name: plan-feature
description: 민주가 쓴 기획서(docs/specs/NNN-*.md)를 읽고 설계서 docs/plans/NNN-plan.md 초안을 쓸 때. "/plan-feature 001"처럼 번호를 받는다.
---

# 기획서 → 설계서

1. `docs/specs/NNN-*.md`를 읽는다. 없으면 멈추고 민주에게 기획서를 요청한다.
2. `CLAUDE.md`, `docs/architecture.md`, 관련 모듈 코드를 읽는다.
3. `docs/plans/_template.md`를 복사해 `docs/plans/NNN-plan.md`를 쓴다.
   - `status: draft`로 둔다. approved로 바꾸는 건 민주만 한다.
   - 바꿀 파일을 모듈별로 전부 적는다. 새 모듈·새 라이브러리가 필요하면 따로 표시한다.
   - 테스트 목록은 기획서의 완료 기준 하나당 최소 하나.
   - 기획서에서 정해지지 않은 것은 추측해서 채우지 말고 "민주에게 물을 것"에 적는다.
4. 민주에게 설계서 경로와 물을 것 목록만 짧게 알리고 멈춘다. 구현은 시작하지 않는다.

## 주의

- 설계서는 1~2쪽. 코드 전체를 미리 쓰지 않는다.
- 구조(모듈 분리, 의존 방향, 이름) 결정은 선택지로 제시하고 민주가 고르게 한다.

---
paths:
  - ".github/**"
---

# CI 규칙

- PR을 쌓아서 올릴 때 workflow 수정은 main을 향하는 첫 PR에 넣는다. main 대상 PR은 그 PR 브랜치의 workflow로 돌기 때문에, 뒤 PR에만 넣으면 앞 PR CI가 예전 설정으로 실패한다.
- 시크릿이 필요한 job은 시크릿이 없을 때 건너뛰게 만든다.
- GitHub API를 쓰는 action(paths-filter 등)은 job에 `permissions`를 적는다. 저장소 기본 토큰 권한이 좁으면 "Resource not accessible by integration"으로 실패한다.
- Dependabot PR은 docs/log 검사에서 뺀다. 봇은 로그를 쓰지 않는다. Dependabot이 최신보다 낮은 버전을 올리면 닫고 직접 최신으로 올린다.

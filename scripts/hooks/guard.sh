#!/usr/bin/env bash
# PreToolUse: 절대 규칙을 막는다. exit 2 = 차단, stderr가 Claude에게 전달됨.
set -euo pipefail

INPUT=$(cat)
TOOL=$(echo "$INPUT" | jq -er '.tool_name') || { echo "guard: 훅 입력을 읽지 못함" >&2; exit 2; }
ROOT="${CLAUDE_PROJECT_DIR:-$(git rev-parse --show-toplevel)}"

if [[ "$TOOL" == "Bash" ]]; then
  CMD=$(echo "$INPUT" | jq -r '.tool_input.command // ""')
  # 유료 API: real 프로필 실행 금지
  if echo "$CMD" | grep -Eq 'profiles(\.active)?[= ]+[^ ]*real|SPRING_PROFILES_ACTIVE=[^ ]*real'; then
    echo "막힘: real 프로필은 Gemini 유료 호출이라 민주가 직접 실행한다. fake 프로필로 확인할 것." >&2
    exit 2
  fi
  # 키 파일 출력 금지
  if echo "$CMD" | grep -Eq '(cat|less|head|tail|more)[^|;]*\.env\b|GEMINI_API_KEY='; then
    echo "막힘: .env나 API 키를 읽거나 쓰지 않는다." >&2
    exit 2
  fi
  exit 0
fi

# Edit / Write: 승인된 설계서가 없으면 앱·서버 코드 수정 금지
FILE=$(echo "$INPUT" | jq -r '.tool_input.file_path // ""')
REL="${FILE#"$ROOT"/}"
case "$REL" in
  android/*|server/*)
    if ! grep -lqs '^status: approved' "$ROOT"/docs/plans/*-plan.md; then
      "$ROOT"/scripts/notify.sh "설계 승인 대기: docs/plans/ 에 approved 설계서가 없어서 구현이 멈춤"
      echo "막힘: status: approved 인 설계서가 없음. /plan-feature로 설계서를 쓰고 민주 승인을 받은 뒤 구현한다." >&2
      exit 2
    fi
    # 검증 루프가 3회를 넘으면 민주 확인 전까지 멈춘다
    for loop in "$ROOT"/docs/plans/*-loop.md; do
      [[ -f "$loop" ]] || continue
      ROUND=$(sed -n 's/^round: *\([0-9]*\).*/\1/p' "$loop" | head -1)
      if [[ -n "$ROUND" && "$ROUND" -gt 3 ]] && ! grep -q '^result: pass' "$loop"; then
        "$ROOT"/scripts/notify.sh "검증 루프 3회 초과로 멈춤: $(basename "$loop"). 민주 확인 필요"
        echo "막힘: $(basename "$loop") 검증 루프가 3회를 넘음. 원인 목록을 민주에게 보여주고 방향을 받은 뒤 round를 민주가 초기화한다." >&2
        exit 2
      fi
    done
    ;;
esac
exit 0

#!/usr/bin/env bash
# Stop: 턴이 끝날 때 바뀐 쪽만 빌드·테스트. 실패하면 exit 2로 Claude가 계속 고치게 한다.
set -uo pipefail

INPUT=$(cat)
# 이미 Stop 훅 때문에 다시 도는 중이면 한 번 더 막지 않는다 (무한 반복 방지)
if [[ "$(echo "$INPUT" | jq -r '.stop_hook_active // false')" == "true" ]]; then
  exit 0
fi

ROOT="${CLAUDE_PROJECT_DIR:-$(git rev-parse --show-toplevel)}"
cd "$ROOT"
CHANGED=$( { git diff --name-only HEAD 2>/dev/null; git ls-files --others --exclude-standard; } | sort -u)

run() {
  local dir=$1; shift
  if ! OUT=$(cd "$dir" && ./gradlew -q "$@" 2>&1); then
    echo "$dir 검증 실패: ./gradlew $*" >&2
    echo "$OUT" | grep -v '^Picked up' | tail -40 >&2
    exit 2
  fi
}

if echo "$CHANGED" | grep -q '^android/'; then
  run android assembleDebug testDebugUnitTest lintDebug spotlessCheck
fi
if echo "$CHANGED" | grep -q '^server/'; then
  run server test spotlessCheck
fi
exit 0

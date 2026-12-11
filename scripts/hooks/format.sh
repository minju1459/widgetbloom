#!/usr/bin/env bash
# PostToolUse(Edit|Write): 고친 Kotlin 파일을 바로 포맷한다.
set -uo pipefail

FILE=$(jq -r '.tool_input.file_path // ""')
case "$FILE" in
  *.kt|*.kts) ;;
  *) exit 0 ;;
esac

if ! command -v ktlint >/dev/null; then
  echo "ktlint가 없어서 포맷을 건너뜀 (brew install ktlint)" >&2
  exit 0
fi

# 포맷 후에도 남은 위반은 Claude에게 알려서 고치게 한다
if ! OUT=$(ktlint -F "$FILE" 2>&1); then
  echo "ktlint 위반이 남아 있음: $FILE" >&2
  echo "$OUT" | tail -20 >&2
  exit 2
fi
exit 0

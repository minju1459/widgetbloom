#!/usr/bin/env bash
# CI와 같은 검사를 로컬에서 돌린다. push 전에 실패를 먼저 잡아서 GitHub에 실패 기록을 남기지 않기 위함.
# 사용: scripts/check-all.sh   (pre-push 훅이 자동으로 부름)
set -uo pipefail
ROOT=$(git rev-parse --show-toplevel)
cd "$ROOT"
export LC_ALL=C.UTF-8

fail() { echo "✗ $1" >&2; exit 1; }

# docs-check.yml과 같다: android/·server/를 바꾸면 docs/log/에도 기록이 있어야 한다
git fetch -q origin main 2>/dev/null
CHANGED=$(git diff --name-only origin/main...HEAD)
if echo "$CHANGED" | grep -qE '^(android|server)/' && ! echo "$CHANGED" | grep -q '^docs/log/'; then
  fail "docs: android/ 또는 server/가 바뀌었는데 docs/log/ 기록이 없음"
fi

# spotless는 .editorconfig 변경을 입력으로 보지 않아서 --rerun으로 매번 다시 검사한다
(cd server && ./gradlew -q test spotlessCheck --rerun) || fail "server: test/spotless"
(cd android && ./gradlew -q :build-logic:convention:check testDebugUnitTest lintDebug assembleDebug spotlessCheck --rerun) || fail "android: test/lint/build/spotless"
scripts/check-docs.sh || fail "docs: 금지 표현"

echo "✓ CI와 같은 검사 통과"

#!/usr/bin/env bash
# AI 커밋(Co-Authored-By: Claude)과 민주 커밋의 변경 줄 수를 센다.
# 사용: scripts/stats.sh [since]   예) scripts/stats.sh 2026-12-11
set -euo pipefail
SINCE=${1:-"1970-01-01"}


AI=$(git log --since="$SINCE" --grep='Co-Authored-By: Claude' --format=%H | while read -r h; do git show --numstat --format= "$h" -- android server; done | awk '{ s += $1 + $2 } END { print s+0 }')
ALL=$(git log --since="$SINCE" --numstat --format= -- android server | awk '{ s += $1 + $2 } END { print s+0 }')
HUMAN=$((ALL - AI))

echo "변경 줄 (android, server) since $SINCE"
echo "  AI 커밋:   $AI"
echo "  민주 커밋: $HUMAN"
if [[ $ALL -gt 0 ]]; then
  echo "  민주 손 비율: $((HUMAN * 100 / ALL))%"
fi

#!/usr/bin/env bash
# AI 커밋(Co-Authored-By: Claude)과 민주 커밋의 변경 줄 수를 센다.
# 사용: scripts/stats.sh [since]   예) scripts/stats.sh 2026-12-11
set -euo pipefail
SINCE=${1:-"2000-01-01"}  # 1970-01-01은 한국 시간으로 0 이전이라 git이 전부 빼먹음
# git은 날짜만 주면 "그날의 지금 시각"으로 읽어서 그 전 커밋을 빠뜨린다. 날짜만 오면 0시를 붙인다
if [[ "$SINCE" =~ ^[0-9]{4}-[0-9]{2}-[0-9]{2}$ ]]; then SINCE="$SINCE 00:00"; fi


AI=$(git log --since="$SINCE" --grep='Co-Authored-By: Claude' --format=%H | while read -r h; do git show --numstat --format= "$h" -- android server; done | awk '{ s += $1 + $2 } END { print s+0 }')
ALL=$(git log --since="$SINCE" --numstat --format= -- android server | awk '{ s += $1 + $2 } END { print s+0 }')
HUMAN=$((ALL - AI))

echo "변경 줄 (android, server) since $SINCE"
echo "  AI 커밋:   $AI"
echo "  민주 커밋: $HUMAN"
if [[ $ALL -gt 0 ]]; then
  echo "  민주 손 비율: $((HUMAN * 100 / ALL))%"
fi

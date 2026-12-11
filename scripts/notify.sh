#!/usr/bin/env bash
# Slack Incoming Webhook으로 한 줄 알림. SLACK_WEBHOOK_URL이 없으면 아무것도 안 함.
# 사용: scripts/notify.sh "메시지"   또는   echo '{"message":"..."}' | scripts/notify.sh   (Claude Code Notification 훅)
set -uo pipefail
[[ -z "${SLACK_WEBHOOK_URL:-}" ]] && exit 0

if [[ $# -gt 0 ]]; then
  TEXT="$*"
else
  TEXT="Claude Code: $(jq -r '.message // "확인이 필요함"')"
fi

jq -n --arg t "[widgetbloom] $TEXT" '{text: $t}' \
  | curl -sS -m 10 -X POST -H 'Content-Type: application/json' --data @- "$SLACK_WEBHOOK_URL" >/dev/null
exit 0

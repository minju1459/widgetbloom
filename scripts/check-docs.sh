#!/usr/bin/env bash
# docs/writing.md의 금지 표현이 문서에 있는지 검사한다.
set -uo pipefail
ROOT=$(git rev-parse --show-toplevel)
cd "$ROOT"

WORDS='혁신적|획기적|원활한|원활하게|다양한|강력한|효율적으로|극대화|최적화된|seamless|를 통해|손쉽게|한눈에|살펴보겠습니다|알아보겠습니다|결론적으로|요약하자면| — '
# macOS 기본 bash 3.2에는 mapfile이 없어서 while read로 모은다
FILES=()
while IFS= read -r f; do FILES+=("$f"); done < <(find README.md docs -name '*.md' ! -path 'docs/writing.md' 2>/dev/null)
[[ ${#FILES[@]} -eq 0 ]] && { echo "검사할 문서 없음"; exit 0; }

if HITS=$(grep -nE "$WORDS" "${FILES[@]}"); then
  echo "금지 표현 발견 (docs/writing.md 참고):"
  echo "$HITS"
  exit 1
fi
# 예전 프로젝트 이름은 저장소 어디에도, 커밋 메시지에도 쓰지 않는다 (docs/writing.md)
# 이 파일에 단어가 그대로 남지 않게 글자를 나눠서 만든다
NAME="$(printf 'Y%sLLO' E)|$(printf '\354\230\220')로"
if HITS=$(git grep -n -i -E "$NAME" -- . ':!scripts/check-docs.sh'); then
  echo "쓰면 안 되는 프로젝트 이름 발견:"
  echo "$HITS"
  exit 1
fi
if git rev-parse -q --verify origin/main >/dev/null &&
  git log --format=%B origin/main..HEAD | grep -q -i -E "$NAME"; then
  echo "커밋 메시지에 쓰면 안 되는 프로젝트 이름이 있음"
  exit 1
fi
echo "문체 검사 통과"

#!/usr/bin/env bash
# King TV: build + push to GitHub + create Release + update.json  (one command)
# Usage:  GITHUB_TOKEN=ghp_xxx bash publish.sh ["تێبینی نوێکردنەوە"]
#         FORCE=true GITHUB_TOKEN=... bash publish.sh   (ناچارکردنی نوێکردنەوە)
set -euo pipefail

OWNER="pasha-surchii"
REPO="Kingtv"
TELEGRAM="https://t.me/+oLtpI7aX2BE2YmIy"
: "${GITHUB_TOKEN:?GITHUB_TOKEN ی GitHub بنووسە: GITHUB_TOKEN=ghp_xxx bash publish.sh}"
MSG="${1:-وەشانێکی نوێی King TV بەردەستە. دوگمەی نوێکردنەوە دابگرە.}"

cd "$(dirname "$0")"

need() { command -v "$1" >/dev/null 2>&1 || pkg install -y "$2" || apt install -y "$2"; }
need git git
need curl curl
need jq jq

api() { curl -sS -H "Authorization: Bearer $GITHUB_TOKEN" -H "Accept: application/vnd.github+json" "$@"; }

echo "==> پشکنینی Token"
LOGIN=$(api https://api.github.com/user | jq -r '.login // empty')
[ -n "$LOGIN" ] || { echo "Token هەڵەیە یان کاتی بەسەرچووە"; exit 1; }
[ "$LOGIN" = "$OWNER" ] || { echo "Token ی ئەکاونتی $LOGIN ە، بەڵام ئەپەکە بۆ $OWNER ڕێکخراوە"; exit 1; }

echo "==> پشکنینی repo"
CODE=$(api -o /dev/null -w '%{http_code}' "https://api.github.com/repos/$OWNER/$REPO")
if [ "$CODE" = "404" ]; then
  api -X POST https://api.github.com/user/repos \
    -d "{\"name\":\"$REPO\",\"private\":false}" | jq -e '.full_name' >/dev/null
  echo "repo دروستکرا"
fi

echo "==> Build"
BUILT=$(grep '^code=' app/version.properties | cut -d= -f2)
git config --global --add safe.directory "*"; git config --global core.fileMode false
bash ./gradlew assembleRelease --console=plain
APK="app/build/outputs/apk/release/app-release.apk"
[ -f "$APK" ] || { echo "APK نەدۆزرایەوە"; exit 1; }
mkdir -p dist && cp "$APK" dist/KingTV.apk
TAG="v1.$BUILT"
echo "versionCode = $BUILT  tag = $TAG"

echo "==> Push کۆد"
[ -d .git ] || git init -q -b main
git config user.name >/dev/null 2>&1 || git config user.name "King TV"
git config user.email >/dev/null 2>&1 || git config user.email "kingtv@users.noreply.github.com"
git add -A -- . ':!update.json' ':!dist'
git diff --cached --quiet || git commit -q -m "Release $TAG"
git rev-parse HEAD >/dev/null 2>&1 || git commit -q --allow-empty -m "Initial commit"
REMOTE="https://x-access-token:${GITHUB_TOKEN}@github.com/$OWNER/$REPO.git"
git push "$REMOTE" HEAD:main

echo "==> Release"
REL=$(api "https://api.github.com/repos/$OWNER/$REPO/releases/tags/$TAG")
RID=$(echo "$REL" | jq -r '.id // empty')
if [ -z "$RID" ]; then
  RID=$(api -X POST "https://api.github.com/repos/$OWNER/$REPO/releases" \
    -d "$(jq -n --arg t "$TAG" --arg n "King TV 1.$BUILT" --arg b "$MSG" \
      '{tag_name:$t, name:$n, body:$b, target_commitish:"main"}')" | jq -r '.id // empty')
  [ -n "$RID" ] || { echo "دروستکردنی Release سەرنەکەوت"; exit 1; }
else
  # asset ی کۆنی هەمان ناو بسڕەوە
  for AID in $(echo "$REL" | jq -r '.assets[] | select(.name=="KingTV.apk") | .id'); do
    api -X DELETE "https://api.github.com/repos/$OWNER/$REPO/releases/assets/$AID" >/dev/null
  done
fi
api -X POST -H "Content-Type: application/vnd.android.package-archive" \
  --data-binary @dist/KingTV.apk \
  "https://uploads.github.com/repos/$OWNER/$REPO/releases/$RID/assets?name=KingTV.apk" \
  | jq -e '.name' >/dev/null || { echo "ناردنی APK سەرنەکەوت"; exit 1; }

echo "==> update.json (دوای ئەوەی APK ئامادەیە)"
jq -n --argjson c "$BUILT" --arg n "1.$BUILT" --arg m "$MSG" --arg u "$TELEGRAM" \
  --argjson f "${FORCE:-false}" \
  '{versionCode:$c, versionName:$n, message:$m, force:$f, url:$u, noticeId:0, noticeTitle:"", noticeMessage:""}' > update.json
git add update.json
git diff --cached --quiet || git commit -q -m "update.json -> $TAG"
git push "$REMOTE" HEAD:main

echo
echo "✅ تەواو: https://github.com/$OWNER/$REPO/releases/tag/$TAG"

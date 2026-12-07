#!/bin/sh
# Renders the Google Play graphics from the HTML and SVG sources next to this script.
set -eu
cd "$(dirname "$0")"
CHROME="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
OUT=../graphics
SRC="file://$(pwd)"
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

shoot() { # width height url output
  "$CHROME" --headless=new --hide-scrollbars --force-device-scale-factor=1 \
    --allow-file-access-from-files --virtual-time-budget=2000 \
    --window-size="$1,$2" --screenshot="$4" "$3" >/dev/null 2>&1
}

# Canvas export keeps the alpha channel that Google Play requires for the icon.
"$CHROME" --headless=new --allow-file-access-from-files --virtual-time-budget=2000 \
  --dump-dom "$SRC/icon-to-png.html" 2>/dev/null \
  | sed -n 's/.*<body>\([A-Za-z0-9+\/=]*\)<\/body>.*/\1/p' | base64 -d > "$OUT/icon-512.png"

shoot 1024 500 "$SRC/feature-graphic.html" $TMP/feature-graphic.png
sips -s format jpeg -s formatOptions 95 $TMP/feature-graphic.png --out "$OUT/feature-graphic.jpg" >/dev/null

n=0
while IFS='|' read -r name shot caption subline; do
  n=$((n + 1))
  name=$(printf '%02d-%s' "$n" "$name")
  if [ "$shot" = privacy ]; then
    url="$SRC/privacy.html"
  else
    query=$(python3 -c 'import sys, urllib.parse; print(urllib.parse.urlencode(dict(zip(["shot", "caption", "subline"], sys.argv[1:]))))' \
      "$shot" "$caption" "$subline")
    url="$SRC/screenshot.html?$query"
  fi
  shoot 1080 1920 "$url" "$TMP/$name.png"
  sips -s format jpeg -s formatOptions 95 "$TMP/$name.png" --out "$OUT/screenshots/$name.jpg" >/dev/null
done <<'LIST'
calendar|screens/calendar.png|Every workout, at a glance|
day|screens/day.png|Tap a day to see what you did|
health-connect|screens/health-connect.png|New workouts sync automatically|From your watch through Health Connect. Nothing to enter by hand.
import|screens/import.png|Bring in years of Garmin history|
privacy|privacy||
LIST

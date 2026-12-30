#!/usr/bin/env bash
# Tests a finished download like a friend would use it: unzips it somewhere else, starts it, and looks at what it wrote.
#
# How to use it, from the project folder, after build.sh:  bash packaging/test.sh <name of the zip>
# It stops if somebody already plays the app on this computer, so that no saved game can be lost
# A picture of the running game is saved in packaging/output/screens

set -euo pipefail
cd "$(dirname "$0")/.."

PROJECT="$PWD"
NAME="$1"
SCREENS="$PROJECT/packaging/output/screens"
FOLDER="$(mktemp -d)/My Friend's Downloads" # spaces and other characters in the path must work
SECONDS_TO_PLAY=25
mkdir -p "$FOLDER" "$SCREENS"

fail () { echo "FAILED: $1"; exit 1; }

# Java on Windows needs C:\folder instead of /c/folder
path () { if command -v cygpath > /dev/null; then cygpath -w "$1"; else echo "$1"; fi; }

case "$(uname -s)" in
    Darwin) PLAYER="$HOME/Library/Application Support/PokeMelon"; START="PokeMelon.app/Contents/MacOS/PokeMelon"; INSIDE="PokeMelon.app/Contents/app"
            ditto -x -k "packaging/output/$NAME.zip" "$FOLDER" ;;
    Linux)  PLAYER="$HOME/.local/share/PokeMelon"; START="PokeMelon/bin/PokeMelon"; INSIDE="PokeMelon/lib/app"
            unzip -q "packaging/output/$NAME.zip" -d "$FOLDER" ;;
    *)      PLAYER="$(cygpath -u "$APPDATA")/PokeMelon"; START="PokeMelon/PokeMelon.exe"; INSIDE="PokeMelon/app"
            powershell -NoProfile -Command "Expand-Archive -LiteralPath 'packaging/output/$NAME.zip' -DestinationPath \"$(cygpath -w "$FOLDER")\"" ;;
esac

[ ! -e "$PLAYER" ] || fail "there is already a saved game in $PLAYER"

# 1. Nothing private and no downloaded picture is in the package
FOUND="$(find "$FOLDER" -iname "*save*.txt*" -o -iname "sprite_cache" -o -iname "*backup*" -o -iname "*.java")"
[ -z "$FOUND" ] || fail "these files must not be in the package: $FOUND"
echo "What is in the package (without the pictures, the data and Java):"
(cd "$FOLDER" && find . -type f | grep -vE "/(Assets|Data_Base_files|runtime)/" | sort)
echo "OK: no saved game, no downloaded pictures and no backups in the package"

# 2. The app starts from another folder, stays open and downloads the pictures into the folder of the player
cd /
"$FOLDER/$NAME/$START" > "$SCREENS/output.txt" 2>&1 &
GAME=$!
sleep "$SECONDS_TO_PLAY"
kill -0 "$GAME" 2> /dev/null || { cat "$SCREENS/output.txt"; fail "the game closed by itself"; }

case "$(uname -s)" in
    Darwin) screencapture -x "$SCREENS/$NAME.png" || echo "no picture of the screen" ;;
    Linux)  import -window root "$SCREENS/$NAME.png" || echo "no picture of the screen" ;;
    *)      powershell -NoProfile -Command "Add-Type -AssemblyName System.Windows.Forms, System.Drawing; \$s = [Windows.Forms.Screen]::PrimaryScreen.Bounds; \$b = New-Object Drawing.Bitmap \$s.Width, \$s.Height; [Drawing.Graphics]::FromImage(\$b).CopyFromScreen(0, 0, 0, 0, \$b.Size); \$b.Save('$(cygpath -w "$SCREENS")\\$NAME.png')" || echo "no picture of the screen" ;;
esac

[ ! -s "$SCREENS/$NAME.png" ] || java "$(path "$PROJECT/packaging/LookForTitle.java")" "$(path "$SCREENS/$NAME.png")"
kill "$GAME" 2> /dev/null || true
if command -v taskkill > /dev/null; then taskkill //F //IM PokeMelon.exe > /dev/null 2>&1 || true; fi # on Windows the app has a second process
wait "$GAME" 2> /dev/null || true
cat "$SCREENS/output.txt"
if grep -E "Exception|cannot be read|does not exist" "$SCREENS/output.txt"; then fail "the game printed a mistake"; fi

PICTURES="$(find "$PLAYER/sprite_cache" -name "*.png" | wc -l)"
[ "$PICTURES" -gt 0 ] || fail "no Pokemon picture was downloaded"
echo "OK: the app runs, and downloaded $PICTURES pictures of Pokemon"

# 3. Saving and loading with the files inside of the app (the window cannot be clicked here, so GameTester presses the keys)
APP="$(path "$FOLDER/$NAME/$INSIDE")"; TESTER="$PROJECT/packaging/output/tester"
SEPARATOR=":"; if command -v cygpath > /dev/null; then SEPARATOR=";"; fi
cd "$PROJECT"
javac -encoding UTF-8 -cp "lib/*" -sourcepath . -d "$TESTER" Screen/GameTester.java
TESTER="$(path "$TESTER")"
cd "$FOLDER"
java "-Dpokemelon.app=$APP" -Dpokemelon.offline=true -cp "$TESTER$SEPARATOR$APP/*" Screen.GameTester "$(path "$SCREENS")" "newgame Friend 4; save; state"
[ -s "$PLAYER/player_save.txt" ] || fail "the game was not saved in the folder of the player"
java "-Dpokemelon.app=$APP" -Dpokemelon.offline=true -cp "$TESTER$SEPARATOR$APP/*" Screen.GameTester "$(path "$SCREENS")" "title; load; wait 60; state; shot loaded" | tee "$SCREENS/loaded.txt"
grep -q "Friend" "$PLAYER/player_save.txt" || fail "the name is not in the saved game"
[ ! -e "$FOLDER/player_save.txt" ] || fail "the game was saved in the wrong folder"
echo "OK: saving and loading works"

rm -rf "$PLAYER"
echo "ALL TESTS PASSED"

#!/usr/bin/env bash
# Makes the version of the game that friends can download, with Java inside of it, so they do not have to install anything.
# It makes the download for the system that it runs on. GitHub runs it on Windows and on both kinds of Mac (see .github/workflows/package.yml)
#
# How to use it, from the project folder:  bash packaging/build.sh <version, for example 1.0.0> <name of the zip>
# The result is packaging/output/<name>.zip

set -euo pipefail
cd "$(dirname "$0")/.."

VERSION="$1"
NAME="$2"
OUT="packaging/output"
SYSTEM="$(uname -s)"

rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/input" "$OUT/app"

# 1. Turn the code into one file, PokeMelon.jar
javac -encoding UTF-8 --release 21 -cp "lib/*" -sourcepath . -d "$OUT/classes" PokeMelon2D.java
jar --create --file "$OUT/input/PokeMelon.jar" -C "$OUT/classes" .

# 2. Put only what the game needs next to it. The saved game and the downloaded pictures of the Pokemon are never copied
cp lib/*.jar "$OUT/input/"
cp -R Assets Data_Base_files "$OUT/input/"

# 3. Make the app. $APPDIR stays as it is: the app replaces it with its own folder when it starts (see Engine/GameFiles.java)
OPTIONS=(
    --type app-image
    --name PokeMelon
    --app-version "$VERSION"
    --vendor PokeMelon
    --description PokeMelon
    --input "$OUT/input"
    --main-jar PokeMelon.jar
    --main-class PokeMelon2D
    --java-options '-Dpokemelon.app=$APPDIR'
    --add-modules java.base,java.desktop,jdk.unsupported,jdk.crypto.ec,jdk.accessibility
    --dest "$OUT/app"
)

case "$SYSTEM" in
    Darwin) OPTIONS+=(--icon packaging/icon.icns --mac-package-identifier io.github.tr4nquang.pokemelon) ;;
    Linux)  OPTIONS+=(--icon packaging/icon.png) ;;
    *)      OPTIONS+=(--icon packaging/icon.ico) ;;
esac

jpackage "${OPTIONS[@]}"

# 4. Pack it into one zip, with the instructions for friends
mkdir "$OUT/$NAME"
mv "$OUT"/app/PokeMelon* "$OUT/$NAME/"
cp packaging/HOW_TO_PLAY.txt "$OUT/$NAME/"
cp packaging/GSON_LICENSE.txt "$OUT/$NAME/" # the library that reads the JSON files must come with its license
cd "$OUT"

case "$SYSTEM" in
    Darwin) ditto -c -k --keepParent "$NAME" "$NAME.zip" ;; # keeps the app runnable
    Linux)  zip -qry "$NAME.zip" "$NAME" ;;
    *)      powershell -NoProfile -Command "Compress-Archive -Path '$NAME' -DestinationPath '$NAME.zip'" ;;
esac

ls -l "$NAME.zip"

#!/bin/zsh
# Offline build for the Splitter Focus plugin.
# Compiles against the locally installed IntelliJ jars 
# and packages a plugin jar you can drop into the IDE plugins dir.
set -e

APP="${IDEA_HOME:-/Applications/IntelliJ IDEA.app}"
JAVAC="$APP/Contents/jbr/Contents/Home/bin/javac"
LIB="$APP/Contents/lib"
HERE="${0:A:h}"
OUT="$HERE/out"
JAR="$HERE/splitter-focus.jar"

CP=$(ls "$LIB"/*.jar | tr '\n' ':')

rm -rf "$OUT" "$JAR"
mkdir -p "$OUT"

echo "Compiling..."
"$JAVAC" -cp "$CP" -d "$OUT" $(find "$HERE/src" -name '*.java')

echo "Packaging..."
cp -R "$HERE/resources/"* "$OUT/"
( cd "$OUT" && zip -qr "$JAR" . )

echo "Built: $JAR"

#!/bin/sh
# Maven wrapper sederhana: mengunduh Apache Maven sekali, lalu menjalankannya.
set -e
BASE="$(cd "$(dirname "$0")" && pwd)"
URL="$(sed -n 's/^distributionUrl=//p' "$BASE/.mvn/wrapper/maven-wrapper.properties" | tr -d '\r')"
URL="${URL%.zip}.tar.gz"
NAME="$(basename "$URL" -bin.tar.gz)"
HOME_DIR="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/$NAME"
if [ ! -x "$HOME_DIR/$NAME/bin/mvn" ]; then
  echo "Mengunduh $URL" >&2
  mkdir -p "$HOME_DIR"
  TMP="$HOME_DIR/dist.tar.gz"
  if command -v curl >/dev/null 2>&1; then curl -fsSL "$URL" -o "$TMP"
  elif command -v wget >/dev/null 2>&1; then wget -q "$URL" -O "$TMP"
  else java "$BASE/.mvn/wrapper/Download.java" "$URL" "$TMP"; fi
  tar -xzf "$TMP" -C "$HOME_DIR"
  rm -f "$TMP"
fi
exec "$HOME_DIR/$NAME/bin/mvn" "$@"

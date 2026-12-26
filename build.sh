#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes dist
javac -encoding UTF-8 -d build/classes src/main/java/vn/autorent/*.java
jar --create --file dist/AutoRent.jar --main-class vn.autorent.App -C build/classes .

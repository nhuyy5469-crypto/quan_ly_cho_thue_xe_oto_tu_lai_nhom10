#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes build/test
javac -encoding UTF-8 -d build/classes src/main/java/vn/autorent/*.java
javac -encoding UTF-8 -cp build/classes -d build/test src/test/java/vn/autorent/*.java
java -Djava.awt.headless=true -cp build/classes:build/test vn.autorent.SmokeTest docs/screens

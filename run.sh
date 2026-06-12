#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
rm -rf build
mkdir -p build
find src -name "*.java" -print0 | xargs -0 javac -encoding UTF-8 -d build
java -cp build InformationTheorySuite

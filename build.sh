#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes
javac -Xlint:all -Werror --release 17 -d build/classes src/io/github/srktnc/ApkScope.java
jar --create --file build/srktnc-apkscope.jar --main-class io.github.srktnc.ApkScope -C build/classes . -C docs index.html
java --class-path build/srktnc-apkscope.jar tests/Check.java

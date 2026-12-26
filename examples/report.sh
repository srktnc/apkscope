#!/bin/sh
set -eu
java -jar build/srktnc-apkscope.jar "$1" size-report.html

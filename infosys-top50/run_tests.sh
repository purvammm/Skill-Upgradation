#!/usr/bin/env bash
# Compiles every template as Java 8 and runs the sample + brute-force checks.
set -euo pipefail
cd "$(dirname "$0")"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
javac --release 8 -nowarn -Xlint:none -d "$out" java/*.java 2>&1 | grep -v "^Note:" || true
test -f "$out/Tests.class" || { echo "compile failed"; exit 1; }
java -Xss64m -cp "$out" Tests

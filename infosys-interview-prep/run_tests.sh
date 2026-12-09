#!/usr/bin/env bash
# Compile every template for Java 8 (the modern-Java snippets for 21) and run the checks.
# Exit code 1 on any compile error or failed check.
set -euo pipefail
cd "$(dirname "$0")/java"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
if ! javac --release 8 -Xlint:-options -nowarn -d "$out" Greedy.java Wingspan.java Paper.java Java8.java Tests.java \
      TheoryDsa.java TheoryTests.java TheoryRun.java > "$out/javac8.log" 2>&1; then cat "$out/javac8.log"; exit 1; fi
if ! javac --release 21 -nowarn -d "$out" TheoryModern.java > "$out/javac21.log" 2>&1; then cat "$out/javac21.log"; exit 1; fi
java -cp "$out" Tests
java -cp "$out" TheoryTests
java -cp "$out" TheoryRun > "${RUN_OUT:-/dev/null}"
java -cp "$out" TheoryModern > "${MODERN_OUT:-/dev/null}"
echo "SNIPPETS OK"

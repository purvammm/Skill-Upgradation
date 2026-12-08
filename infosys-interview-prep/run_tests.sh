#!/usr/bin/env bash
# Compile every template for Java 8 and run the checks. Exit code 1 on any failure.
set -euo pipefail
cd "$(dirname "$0")/java"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
javac --release 8 -Xlint:-options -nowarn -d "$out" Greedy.java Wingspan.java Paper.java Java8.java Tests.java 2>&1 | grep -v -E '^Note:' || true
java -cp "$out" Tests

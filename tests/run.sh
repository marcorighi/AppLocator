#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
javac --release 17 -d "$work" app/src/main/java/org/applocator/{LauncherIndex,HomeMap,PageNavigation}.java tests/*.java
for t in DumpTest SearchTest MapTest; do
    java -cp "$work" "$t" tests/fixtures/synthetic.txt
done

java -cp "$work" org.applocator.BoundsTest

java -cp "$work" org.applocator.PageNavigationTest

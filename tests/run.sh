#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
javac --release 17 -d "$work" app/src/main/java/org/applocator/{LauncherIndex,HomeMap,PageNavigation,UiText,FolderLabels}.java tests/*.java
for t in DumpTest SearchTest MapTest; do
    java -Duser.language=it -Duser.country=IT -cp "$work" "$t" tests/fixtures/synthetic.txt
done

java -Duser.language=it -Duser.country=IT -cp "$work" org.applocator.BoundsTest

java -Duser.language=it -Duser.country=IT -cp "$work" org.applocator.PageNavigationTest

java -cp "$work" org.applocator.LocalizationTest

java -cp "$work" org.applocator.FolderLabelsRegressionTest

java -cp "$work" org.applocator.UnicodePluralTest

#!/usr/bin/env sh
# Grade Goal - compile app + tests and run every calculation check (macOS / Linux)
set -e
cd "$(dirname "$0")"
rm -rf out-test && mkdir out-test
find src test -name '*.java' > out-test/sources.txt
javac --release 21 -encoding UTF-8 -d out-test @out-test/sources.txt
java -cp out-test com.gradegoal.CalculationTests

#!/usr/bin/env sh
# Grade Goal - build script for macOS / Linux
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
find src -name '*.java' > out/sources.txt
javac --release 21 -encoding UTF-8 -d out @out/sources.txt
jar --create --file GradeGoal.jar --main-class com.gradegoal.main.Main -C out com
echo "Build successful. Run with: java -jar GradeGoal.jar"

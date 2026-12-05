@echo off
REM Grade Goal - compiles the app + tests and runs every calculation check.
setlocal EnableDelayedExpansion
cd /d "%~dp0"

if exist out-test rmdir /s /q out-test
mkdir out-test

(for /r "src" %%f in (*.java) do (
    set "p=%%f"
    echo "!p:\=/!"
)
for /r "test" %%f in (*.java) do (
    set "p=%%f"
    echo "!p:\=/!"
)) > out-test\sources.txt

javac --release 21 -encoding UTF-8 -d out-test @out-test\sources.txt
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    exit /b 1
)

java -cp out-test com.gradegoal.CalculationTests

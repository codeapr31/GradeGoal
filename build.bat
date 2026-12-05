@echo off
REM ---------------------------------------------------------------
REM  Grade Goal - build script for Windows (cmd / Windows Terminal)
REM  Compiles all sources into .\out and packages GradeGoal.jar
REM ---------------------------------------------------------------
setlocal EnableDelayedExpansion
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] javac was not found. Install JDK 21 or newer and add its bin folder to PATH.
    exit /b 1
)

if exist out rmdir /s /q out
mkdir out

REM Collect every .java file (forward slashes + quotes so paths with spaces work)
(for /r "src" %%f in (*.java) do (
    set "p=%%f"
    echo "!p:\=/!"
)) > out\sources.txt

echo Compiling...
javac --release 21 -encoding UTF-8 -d out @out\sources.txt
if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed.
    exit /b 1
)

echo Packaging GradeGoal.jar...
jar --create --file GradeGoal.jar --main-class com.gradegoal.main.Main -C out com
if errorlevel 1 (
    echo [ERROR] Could not create GradeGoal.jar
    exit /b 1
)

echo.
echo Build successful. Start the app with:  run.bat   (or: java -jar GradeGoal.jar)
exit /b 0

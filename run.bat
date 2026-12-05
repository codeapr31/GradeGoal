@echo off
REM Grade Goal - builds the app if needed, then starts it.
cd /d "%~dp0"

if not exist GradeGoal.jar (
    call build.bat
    if errorlevel 1 exit /b 1
)

java -jar GradeGoal.jar

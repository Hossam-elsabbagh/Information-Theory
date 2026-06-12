@echo off
cd /d "%~dp0"
if exist build rmdir /s /q build
mkdir build
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d build @sources.txt
if errorlevel 1 (
    echo Compilation failed.
    del sources.txt
    pause
    exit /b 1
)
del sources.txt
java -cp build InformationTheorySuite
pause

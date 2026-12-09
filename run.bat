@echo off
if not exist bin mkdir bin
dir /s /B src\*.java > sources.txt
javac -cp "lib/*" -d bin @sources.txt
del sources.txt
if errorlevel 1 (
    pause
    exit /b
)
java -cp "bin;lib/*" com.restaurant.Main
pause
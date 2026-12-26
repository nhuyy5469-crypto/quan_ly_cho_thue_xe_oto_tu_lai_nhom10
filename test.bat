@echo off
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
if not exist build\test mkdir build\test
javac -encoding UTF-8 -d build\classes src\main\java\vn\autorent\*.java
if errorlevel 1 goto end
javac -encoding UTF-8 -cp build\classes -d build\test src\test\java\vn\autorent\*.java
if errorlevel 1 goto end
java -Djava.awt.headless=true -cp "build\classes;build\test" vn.autorent.SmokeTest docs\screens
:end
pause

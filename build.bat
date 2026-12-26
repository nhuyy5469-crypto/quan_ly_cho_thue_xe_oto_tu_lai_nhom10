@echo off
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
if not exist dist mkdir dist
javac -encoding UTF-8 -d build\classes src\main\java\vn\autorent\*.java
if errorlevel 1 goto end
jar --create --file dist\AutoRent.jar --main-class vn.autorent.App -C build\classes .
:end
pause

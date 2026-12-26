@echo off
cd /d "%~dp0"
java -version
java -jar "dist\AutoRent.jar"
if errorlevel 1 pause

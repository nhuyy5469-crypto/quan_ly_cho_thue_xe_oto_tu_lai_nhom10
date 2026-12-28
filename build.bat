@echo off
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out src\vn\autorent\App.java src\vn\autorent\model\*.java src\vn\autorent\util\*.java src\vn\autorent\dao\*.java src\vn\autorent\ui\*.java
if errorlevel 1 (
    echo Bien dich that bai.
    pause
    exit /b 1
)
echo Bien dich thanh cong.
pause

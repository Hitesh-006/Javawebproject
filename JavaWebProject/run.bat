@echo off
cd /d "%~dp0"
where javac >nul 2>nul || (echo JDK not found. Install JDK 11 or newer and add it to PATH. & pause & exit /b 1)
echo Compiling...
if exist out rmdir /s /q out
javac -d out src\*.java src\web\*.java src\quiz\*.java src\students\*.java src\fleet\*.java src\bank\*.java src\shop\*.java || (pause & exit /b 1)
echo Starting server...
start "" cmd /c "timeout /t 2 >nul & start http://localhost:8080"
java -cp out Main
pause

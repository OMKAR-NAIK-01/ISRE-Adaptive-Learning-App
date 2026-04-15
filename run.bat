@echo off
:: Switch to the exact folder where this batch script is located
cd /d "%~dp0"

echo Compiling...
cd src
javac -cp ".;..\lib\sqlite-jdbc-3.45.1.0.jar;..\lib\slf4j-api-2.0.12.jar;..\lib\flatlaf-3.7.1.jar" -d ..\out Main.java model\*.java engine\*.java storage\*.java ui\*.java

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Running...
cd ..
java -cp "out;lib\sqlite-jdbc-3.45.1.0.jar;lib\slf4j-api-2.0.12.jar;lib\flatlaf-3.7.1.jar" Main
pause

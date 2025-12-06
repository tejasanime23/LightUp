@echo off
echo Compiling Light Up Game...
if not exist bin mkdir bin
javac -d bin src/lightup/*.java
if %errorlevel% neq 0 (
    echo Compilation failed! Make sure you have JDK installed and in your PATH.
    pause
    exit /b %errorlevel%
)

echo Running Light Up Game...
java -cp bin lightup.Main
pause

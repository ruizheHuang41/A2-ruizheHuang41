@echo off
rem Rebuilds every source file into bin with javac.
rem The sources are compiled for Java 17 so the classes run on every JDK from 17
rem upwards, including the runtime that the VS Code debugger starts.
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
javac --release 17 -encoding UTF-8 -Xlint:all -d bin src\*.java
exit /b %ERRORLEVEL%

@echo off
rem Rebuilds every source file into bin with javac.
rem Using javac directly avoids a stale class that the Java extension can leave
rem behind when a source file changes.
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
javac -encoding UTF-8 -Xlint:all -d bin src\*.java
exit /b %ERRORLEVEL%

@echo off
rem Builds the project and runs the demonstration.
rem Double-click this file to build and run; pass "interactive" to open the
rem menu directly, for example: run.bat interactive
cd /d "%~dp0"
call build.bat
if errorlevel 1 goto failed
java -cp bin AssignmentTwo %*
set "EXITCODE=%ERRORLEVEL%"
if "%~1"=="" pause
exit /b %EXITCODE%
:failed
echo.
echo Compilation failed. Read the messages above.
if "%~1"=="" pause
exit /b 1

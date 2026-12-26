@echo off
rem Double-click to try the library with made-up samples or your own number.
title Sri Lanka Validators
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo The Java compiler was not found. Install a JDK, version 17 or newer, for example from https://adoptium.net/
  echo.
  pause
  exit /b 1
)
if not exist "%~dp0src\main\java" (
  echo Some files are missing. Extract the whole ZIP first, then try again.
  echo.
  pause
  exit /b 1
)
echo Starting. Keep this window open while you use the tool.
javac --release 17 -encoding UTF-8 -d "%~dp0target\try-it" "%~dp0src\main\java\com\dkezara\lkvalidators\*.java" "%~dp0try-it\TryIt.java"
if errorlevel 1 goto failed
java -cp "%~dp0target\try-it" TryIt
if errorlevel 1 goto failed
exit /b 0

:failed
echo.
echo The tool did not start. The lines above say why.
echo.
pause
exit /b 1

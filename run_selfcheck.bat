@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
(for %%f in (src\ru\edu\pr07\*.java) do @echo src/ru/edu/pr07/%%~nxf) > out\sources.txt
javac --release 21 -encoding UTF-8 -d out @out\sources.txt
if errorlevel 1 exit /b 1
java -cp out ru.edu.pr07.SelfCheck %*
exit /b %errorlevel%

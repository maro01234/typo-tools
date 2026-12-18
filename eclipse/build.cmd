@echo off
cd /d "%~dp0"
if not defined ECLIPSE_PLUGINS exit /b 2
if not exist build\classes mkdir build\classes
if not exist dropins mkdir dropins
javac -proc:none --release 17 -encoding UTF-8 -cp "%ECLIPSE_PLUGINS%\*" -d build\classes src\lab\names\*.java || exit /b 1
jar cfm dropins\lab.names_1.0.0.jar META-INF\MANIFEST.MF plugin.xml -C build\classes .

@echo off
setlocal
cd /d "%~dp0"
echo Kumpas Client 1.0.0 (Fabric) derleniyor. JDK 25 ve internet gerekir...
call gradlew.bat build
if errorlevel 1 goto :hata
copy /y "build\libs\KumpasClient-1.0.0.jar" "KumpasClient-1.0.0-Fabric.jar" >nul
if errorlevel 1 goto :hata
echo.
echo BASARILI: KumpasClient-1.0.0-Fabric.jar
pause
exit /b 0

:hata
echo.
echo DERLEME BASARISIZ. Yukaridaki ilk hata mesajini kopyalayin.
echo JAVA_HOME JDK 25 gostermeli.
pause
exit /b 1

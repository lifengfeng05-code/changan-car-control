@echo off
setlocal enabledelayedexpansion
rem ============================================================
rem  Portable build (no Android Studio needed on this machine)
rem     JDK 17  : F:\tools\jdk-17.0.20.1+1
rem     SDK     : F:\android-sdk  (platform 34 + build-tools 34)
rem     Gradle  : F:\android-sdk\gradle-8.2
rem  Usage:
rem     build.bat            -> debug
rem     build.bat release    -> release (R8, debug signing)
rem ============================================================

set "JAVA_HOME=F:\tools\jdk-17.0.20.1+1"
set "GRADLE_USER_HOME=F:\tools\gradle-home"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "GRADLE=F:\android-sdk\gradle-8.2\bin\gradle.bat"
set "SDK=F:\android-sdk"
set "TASK=assembleDebug"
set "APK=%~dp0app\build\outputs\apk\debug\app-debug.apk"
if /i "%~1"=="release" (
    set "TASK=assembleRelease"
    set "APK=%~dp0app\build\outputs\apk\release\app-release.apk"
)

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [x] JDK not found: %JAVA_HOME%
    exit /b 1
)
if not exist "%SDK%\platforms\android-34" (
    echo [x] Android SDK 34 not found: %SDK%
    exit /b 1
)

> "%~dp0local.properties" echo sdk.dir=F:\\android-sdk

echo [*] %TASK% ...
call "%GRADLE%" -p "%~dp0." %TASK% --console=plain
if errorlevel 1 (
    echo [x] build failed
    exit /b 1
)

if exist "%APK%" (
    echo.
    echo [ok] %APK%
    for %%F in ("%APK%") do echo      size %%~zF bytes
) else (
    echo [x] output not found: %APK%
    exit /b 1
)
endlocal

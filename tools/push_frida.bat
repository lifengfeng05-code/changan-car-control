@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

rem ============================================================
rem  在有 root 的 Android 上一键起 frida-server 并挂抓包脚本
rem
rem  前置：
rem    1) 手机已 root（Magisk），adb 已是 root（adb root 或 su）
rem    2) 本机装好 frida-tools： pip install frida-tools
rem    3) 下载与手机架构匹配的 frida-server 放到本目录，命名 frida-server
rem       https://github.com/frida/frida/releases  (frida-server-16.x.x-android-arm64.xz)
rem
rem  用法：
rem    push_frida.bat                    抓官方 App（默认包名）
rem    push_frida.bat com.changan.uni
rem    push_frida.bat com.changan.uni 1.7.1-map   （同时抓我们自己的 App）
rem ============================================================

set "PKG=%~1"
if "%PKG%"=="" set "PKG=com.changan.uni"
set "DEVICE_DIR=/data/local/tmp"
set "LOCAL_SCRIPT=%~dp0frida_dump_okhttp.js"
set "LOCAL_SERVER=%~dp0frida-server"

where adb >nul 2>nul || ( echo [x] 找不到 adb，请把 platform-tools 加进 PATH & exit /b 1 )
where frida >nul 2>nul || ( echo [x] 找不到 frida，先执行: pip install frida-tools & exit /b 1 )

if not exist "%LOCAL_SERVER%" (
    echo [x] 当前目录没有 frida-server
    echo     去 https://github.com/frida/frida/releases 下载与手机架构一致的
    echo     frida-server-16.x.x-android-arm64  解压后重命名成 frida-server 放到这里
    exit /b 1
)

echo [1/5] 检查设备与 root
adb devices
adb shell "su -c id" 2>nul | findstr /i "uid=0" >nul
if errorlevel 1 (
    echo [x] 没有 root 权限。先在手机上装 Magisk 并授权 adb shell 的 su
    exit /b 1
)
echo     root OK

echo [2/5] 推 frida-server 并启动
adb push "%LOCAL_SERVER%" %DEVICE_DIR%/frida-server >nul
adb shell "su -c 'chmod 755 %DEVICE_DIR%/frida-server'"
adb shell "su -c 'pkill -f frida-server'" >nul 2>nul
adb shell "su -c '%DEVICE_DIR%/frida-server -D'" >nul 2>nul
timeout /t 2 >nul

echo [3/5] 校验 frida 连接
frida-ps -U | findstr /i "changan" || echo     (没看到 changan 进程，可能 App 未启动)

echo [4/5] 推抓包脚本
adb push "%LOCAL_SCRIPT%" %DEVICE_DIR%/dump.js >nul

echo [5/5] 启动并挂载
echo     接下来在官方 App 里点一次「解锁」，然后把控制台里的 DUMP 段落复制出来
frida -U -f %PKG% -l %DEVICE_DIR%/dump.js --no-pause

echo.
echo 收尾：adb shell "su -c 'pkill -f frida-server'"
endlocal

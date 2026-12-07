@echo off
setlocal enabledelayedexpansion

echo ========================================================
echo   Smart Call Manager - Android ADB Install ^& Launch
echo ========================================================
echo.

set BUILD_TYPE=%1
if "%BUILD_TYPE%"=="" set BUILD_TYPE=debug

where adb >nul 2>nul
if errorlevel 1 (
    echo [ERROR] 'adb' is not in your system PATH.
    echo Add %%LOCALAPPDATA%%\Android\Sdk\platform-tools to PATH and try again.
    pause
    exit /b 1
)

if /I "%BUILD_TYPE%"=="release" (
    set APK_PATH=app\build\outputs\apk\release\app-release.apk
    set APP_ID=com.smartcallmanager.app
) else (
    set APK_PATH=app\build\outputs\apk\debug\app-debug.apk
    set APP_ID=com.smartcallmanager.app.debug
)

if not exist "%APK_PATH%" (
    echo [ERROR] APK not found at %APK_PATH%
    echo Please run BUILD.bat first ^(or BUILD.bat release for release APK^).
    pause
    exit /b 1
)

echo [INFO] Checking connected Android devices...
adb devices
echo.
echo [INFO] Installing %APK_PATH%...
adb install -r "%APK_PATH%"
if errorlevel 1 (
    echo.
    echo [ERROR] ADB install failed. Ensure USB Debugging is enabled on your phone.
    pause
    exit /b 1
)

echo.
echo [INFO] Launching Smart Call Manager ^(%APP_ID%^)...
adb shell am start -n %APP_ID%/com.smartcallmanager.app.MainActivity
echo [SUCCESS] App installed and launched!
pause
endlocal

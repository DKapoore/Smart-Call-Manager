@echo off
setlocal enabledelayedexpansion

echo ========================================================
echo   Smart Call Manager - Android APK Build Script
echo ========================================================
echo.

set BUILD_TYPE=%1
if "%BUILD_TYPE%"=="" set BUILD_TYPE=debug

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java JDK 17 not found in PATH.
    echo Please install JDK 17 or open this folder in Android Studio.
    pause
    exit /b 1
)

if exist "gradlew.bat" (
    set GRADLE_CMD=gradlew.bat
) else (
    where gradle >nul 2>nul
    if errorlevel 1 (
        echo [ERROR] Neither gradlew.bat nor system 'gradle' was found.
        echo Tip: Open this project once in Android Studio ^(File ^> Open^) so it generates the Gradle Wrapper, or install Gradle 8.9+.
        pause
        exit /b 1
    )
    set GRADLE_CMD=gradle
)

if /I "%BUILD_TYPE%"=="release" (
    echo [INFO] Building SIGNED RELEASE APK ^(:app:assembleRelease^)...
    if not exist "keystore.properties" (
        echo [WARN] keystore.properties not found. Release APK will be built UNSIGNED.
        echo        See README_HINGLISH.md for keystore.properties setup instructions.
    )
    call %GRADLE_CMD% :app:assembleRelease
    if errorlevel 1 (
        echo.
        echo [ERROR] Release build failed! Check the Gradle output above.
        pause
        exit /b 1
    )
    echo.
    echo [SUCCESS] Release APK built at:
    echo   app\build\outputs\apk\release\app-release.apk
) else (
    echo [INFO] Building DEBUG APK ^(:app:assembleDebug^)...
    call %GRADLE_CMD% :app:assembleDebug
    if errorlevel 1 (
        echo.
        echo [ERROR] Debug build failed! Check the Gradle output above.
        pause
        exit /b 1
    )
    echo.
    echo [SUCCESS] Debug APK built at:
    echo   app\build\outputs\apk\debug\app-debug.apk
)

echo.
echo Run INSTALL.bat to install and launch on a connected Android phone.
pause
endlocal

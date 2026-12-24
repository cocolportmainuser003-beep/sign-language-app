@echo off
setlocal
cd /d "%~dp0.."
if exist "gradlew.bat" (
  call gradlew.bat :app:assembleDebug
) else (
  where gradle >nul 2>nul
  if errorlevel 1 (
    echo Gradle was not found. Open this project in Android Studio or install Gradle 8.13.
    exit /b 1
  )
  gradle :app:assembleDebug
)
if errorlevel 1 exit /b 1
echo.
echo Build completed: app\build\outputs\apk\debug\app-debug.apk
endlocal

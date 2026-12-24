@echo off
setlocal
cd /d "%~dp0.."
if not exist "app\src\main\assets\models" mkdir "app\src\main\assets\models"
echo Downloading official MediaPipe Hand Landmarker model...
curl -L --fail --retry 3 "https://storage.googleapis.com/mediapipe-models/hand_landmarker/hand_landmarker/float16/1/hand_landmarker.task" -o "app\src\main\assets\models\hand_landmarker.task"
if errorlevel 1 (
  echo ERROR: model download failed.
  exit /b 1
)
echo.
echo Model saved. It will be bundled in the APK.
echo After building and installing the APK, runtime camera inference does not need internet.
endlocal

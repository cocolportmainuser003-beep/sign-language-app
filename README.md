# KS903 Japanese Sign Language Translator

Android native app for **offline-first, bidirectional Japanese Sign Language (JSL) communication**.

## Direction
1. JSL → Japanese: camera, two-hand landmarks, face/body cues, temporal sequence classifier, Japanese text.
2. Japanese → JSL: Japanese input, locally bundled JSL phrase dictionary, locally stored sign clips / avatar animation.

## Current milestone (0.1.0)
- Kotlin Android application scaffold.
- CameraX front-camera preview.
- Two-direction UI shell.
- No INTERNET permission and no runtime network dependency.
- MediaPipe Tasks Vision dependency prepared for on-device landmark inference.

## Not yet implemented
- Hand landmark inference in the camera pipeline.
- Face and upper-body landmark inference.
- JSL-specific temporal classifier and validated model.
- JSL phrase dictionary and sign video/avatar assets.
- Offline speech output validation on target devices.

Do not describe generic hand-gesture recognition as JSL translation. Sign meaning depends on movement over time, both hands, facial expression, body posture, and signing space.

## Build
Requirements: JDK 17, Android SDK 36, Android Gradle Plugin 8.13.2.

1. Run `tools\\download_hand_model.cmd` on Windows to download the official hand landmark model into `app/src/main/assets/models/hand_landmarker.task` (one-time developer setup). The model is then packaged inside the APK.
2. Open the project in Android Studio and sync Gradle.
3. Build in Android Studio, or generate the Gradle wrapper once with `gradle wrapper --gradle-version 8.13`, then run `gradlew.bat :app:assembleDebug`.
4. Install: `adb install -r app/build/outputs/apk/debug/app-debug.apk`

Gradle dependencies are fetched during development setup. The installed APK is designed not to require network access at runtime. Validate the Android system speech voice is installed for offline TTS before relying on it.

## Research foundations
- Google Shuwa Gesture Toolkit: https://github.com/google/shuwa
- MediaPipe Android samples: https://github.com/google-ai-edge/mediapipe-samples
- J-Shuwa metadata dataset: https://huggingface.co/datasets/mouwjone/J-Shuwa

Check each dataset and model license before bundling or redistributing. J-Shuwa's Hugging Face release contains metadata (video IDs and timestamps), not redistributed source videos.

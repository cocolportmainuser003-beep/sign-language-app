# KS903 Japanese Sign Language Translator

Android native app for offline-first, bidirectional Japanese Sign Language (JSL) communication.

## Direction
1. JSL → Japanese: camera, two-hand landmark extraction, then (future stage) face/body cues and a JSL temporal sequence model.
2. Japanese → JSL: exact Japanese phrase lookup in a bundled dictionary, then playback of a bundled local sign video.

## Current milestone (0.2.0 source scaffold)
- Kotlin Android application.
- CameraX front-camera preview and frame analysis pipeline.
- MediaPipe Hand Landmarker integration for up to two hands, using a bundled .task model.
- Local JSL dictionary JSON loader and VideoView playback path.
- Two-direction UI.
- No INTERNET permission and no runtime network dependency.

## Important current limitations
- Hand landmarks are detected, but they are not translated into Japanese yet. A JSL-specific temporal classifier trained and validated on appropriately licensed JSL data is still required.
- Face and upper-body landmarks are not integrated yet.
- The bundled JSL dictionary is intentionally empty. Add only real JSL clips with verified permission, source attribution, and license metadata. Do not invent mappings or use ASL clips as JSL.
- Offline text-to-speech is not yet integrated or validated. Android TTS may need a separately installed offline Japanese voice.

Do not describe generic hand-gesture recognition as JSL translation. Sign meaning depends on movement over time, both hands, facial expression, body posture, and signing space.

## Build
Requirements: JDK 17, Android SDK 36, Android Gradle Plugin 8.13.2.

1. Run tools\\download_hand_model.cmd on Windows to download the official MediaPipe hand model into app/src/main/assets/models/hand_landmarker.task. This is a one-time developer setup. The model is packaged into the APK.
2. Open the project in Android Studio and sync Gradle.
3. Build in Android Studio, or generate the Gradle wrapper once with gradle wrapper --gradle-version 8.13, then run gradlew.bat :app:assembleDebug.
4. Install: adb install -r app/build/outputs/apk/debug/app-debug.apk.

Gradle dependencies and the model are obtained during developer setup. The installed APK has no network permission and is designed to work without network access at runtime.

## Local JSL dictionary format
Edit app/src/main/assets/dictionary/jsl_dictionary.json and add entries only when the corresponding sign clip is available and cleared for redistribution:
- phrase: exact Japanese phrase to search.
- gloss: short gloss/description.
- video_asset: path under app/src/main/assets/signs/.
- source: source or creator attribution.
- license: explicit permission/license reference.

Put the matching video file in app/src/main/assets/signs/. The app rejects paths outside the signs directory and rejects path traversal.

## Research foundations
- Google Shuwa Gesture Toolkit: https://github.com/google/shuwa
- MediaPipe Android samples: https://github.com/google-ai-edge/mediapipe-samples
- J-Shuwa metadata dataset: https://huggingface.co/datasets/mouwjone/J-Shuwa

Check each dataset and model license before bundling or redistributing. J-Shuwa's Hugging Face release provides metadata (video IDs and timestamps), not redistributed source videos.
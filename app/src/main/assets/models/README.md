# Offline model assets

Place the official MediaPipe model files in this directory before building:

- `hand_landmarker.task` — two-hand landmark extraction
- Later: `pose_landmarker_lite.task` — upper-body pose
- Later: `face_landmarker.task` — facial expression / blendshape features

The app must load models only from bundled assets. Do not add runtime model downloads or network permissions.

Official Android setup and model links:
- https://developers.google.com/edge/mediapipe/solutions/vision/hand_landmarker/android
- https://developers.google.com/edge/mediapipe/solutions/vision/pose_landmarker/android
- https://developers.google.com/edge/mediapipe/solutions/vision/face_landmarker/android

A landmark detector is not a Japanese Sign Language translation model. The JSL temporal classifier and licensed JSL training data are separate required components.

# YCSM Advanced Camera

A professional hybrid Flutter + Kotlin camera system built directly on the Android Camera2 API.

This project implements a native camera engine inside a Flutter application to allow full hardware-level control and DSLR-style manual features.

This project does NOT use the Flutter `camera` plugin.

---

## 🏗 Architecture

Flutter (UI Layer - upcoming)
↓
FlutterActivity
↓
CameraEngine.kt (Native Kotlin Layer)
↓
Camera2 API
↓
Hardware Camera

---

## 🚀 Implementation Status

### ✅ Stage 1 — Native Base Setup

- Flutter project initialized
- Android minSdkVersion set to 21
- Camera permission added
- Runtime permission handling implemented
- Camera successfully opens without crash

---

### ✅ Stage 2 — Native Camera2 Preview Pipeline

Implemented full preview engine:

- TextureView (programmatically injected)
- Background HandlerThread
- CameraManager
- CameraDevice
- CaptureRequest (TEMPLATE_PREVIEW)
- CameraCaptureSession
- setRepeatingRequest()

Preview Flow:

1. Start background thread
2. Wait for TextureView surface
3. Open CameraDevice
4. Create preview request
5. Create capture session
6. Start repeating preview

Live preview renders smoothly.

---

### ✅ Stage 3 — Manual Exposure Control (Pro Mode)

Auto exposure disabled.

Manual exposure implemented using:

- CONTROL_MODE_OFF
- CONTROL_AE_MODE_OFF
- SENSOR_SENSITIVITY (ISO)
- SENSOR_EXPOSURE_TIME (Shutter)

Dynamic preview updates allow real-time exposure adjustment.

Device ISO Range:
100 → 19200

Device Exposure Range:
100000 ns → 400000000 ns (0.0001s → 0.4s)

---

### ✅ Stage 4 — Hardware Capability Detection

Implemented CameraCharacteristics inspection.

Detected on test device:

- Hardware Level: LEVEL_3
- RAW Support: TRUE
- Full manual exposure supported
- Extended ISO and exposure ranges available

Hardware Level Meaning:

- LEGACY → Limited manual control
- LIMITED → Partial manual control
- FULL → Strong manual support
- LEVEL_3 → Advanced + RAW support

Current device supports LEVEL_3.

---

## 📂 Project Structure

android/app/src/main/kotlin/com/archy/ycsm_cam/

- MainActivity.kt
- CameraEngine.kt

Flutter UI integration via MethodChannel planned next.

---

## ⚙ Requirements

- Android API 21+
- Camera permission (runtime required)
- Device with Camera2 support

LEVEL_3 hardware recommended for full feature set.

---

## 🔥 Current Capabilities

✔ Native Camera2 preview  
✔ Background threading  
✔ Manual ISO control  
✔ Manual shutter control  
✔ Hardware level detection  
✔ RAW support confirmed  

---

## 🎯 Next Planned Features

- JPEG still image capture
- RAW (DNG) capture pipeline
- Manual focus control
- Flutter ↔ Kotlin MethodChannel bridge
- Flutter UI sliders for ISO/Shutter
- Burst mode
- Histogram / exposure analytics

---

## ⚠ Important

Camera2 feature availability depends on device hardware level.

This implementation assumes FULL or LEVEL_3 support for advanced features.
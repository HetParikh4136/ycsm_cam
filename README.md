# YCSM Advanced Camera

A professional hybrid Flutter + Kotlin camera system built directly on Android's Camera2 API.

This project implements a native Camera2 engine integrated into a Flutter UI using PlatformView and MethodChannel communication.

This project does NOT use the Flutter `camera` plugin.

---

## 🏗 Architecture Overview

Flutter UI (Sliders + Capture Button)
        ↓
MethodChannel
        ↓
Shared CameraEngine Instance
        ↓
Camera2 API
        ↓
Hardware Camera

Preview Rendering:
AndroidView → TextureView → Camera2

---

## 🚀 Current Implementation Status

### ✅ Stage 1 — Native Camera2 Preview

- TextureView preview
- CameraManager + CameraDevice
- CaptureRequest (TEMPLATE_PREVIEW)
- CameraCaptureSession
- Background HandlerThread
- Repeating preview request

---

### ✅ Stage 2 — Manual Exposure (Pro Mode)

Auto exposure disabled.

Manual controls implemented:

- ISO (SENSOR_SENSITIVITY)
- Shutter speed (SENSOR_EXPOSURE_TIME)
- CONTROL_MODE_OFF
- CONTROL_AE_MODE_OFF

Live preview updates dynamically with slider input.

---

### ✅ Stage 3 — Hardware Capability Detection

Using CameraCharacteristics:

- Hardware Level: LEVEL_3
- ISO Range: 100 → 19200
- Exposure Range: 100000 ns → 400000000 ns
- RAW Supported: true

Device confirmed as LEVEL_3 (full manual + RAW capable).

---

### ✅ Stage 4 — JPEG Still Capture

- ImageReader (JPEG)
- TEMPLATE_STILL_CAPTURE
- Manual exposure preserved during capture
- File saved to app external storage

---

### ✅ Stage 5 — Stable Hybrid Integration (PlatformView)

Implemented proper Flutter-native integration:

- AndroidView (PlatformView)
- CameraPreviewView
- CameraPreviewFactory
- Shared CameraEngineHolder
- MethodChannel bridge

Removed fragile manual view stacking.

---

## 📂 Project Structure

android/app/src/main/kotlin/com/archy/ycsm_cam/

- MainActivity.kt
- CameraEngine.kt
- CameraPreviewView.kt
- CameraPreviewFactory.kt
- CameraEngineHolder.kt

lib/

- main.dart (UI + sliders + capture button)

---

## ⚙ Requirements

- Android API 21+
- Camera permission
- Device with Camera2 support
- LEVEL_3 hardware recommended

---

## 🔥 Current Capabilities

✔ Native Camera2 preview  
✔ Manual ISO control  
✔ Manual shutter control  
✔ JPEG capture  
✔ Hardware capability detection  
✔ Stable PlatformView integration  
✔ Flutter ↔ Kotlin communication  

---

## 🎯 Planned Next Features

- RAW (DNG) capture
- Manual focus control
- Histogram overlay
- Burst capture mode
- Real-time YUV frame streaming
- ML integration (emotion detection)

---

## ⚠ Important

Camera2 feature availability depends on hardware support.

This implementation assumes FULL or LEVEL_3 hardware for advanced features.

---

## 📌 Goal

Build a production-grade hybrid camera system comparable to advanced Android photography applications, while retaining Flutter UI flexibility.
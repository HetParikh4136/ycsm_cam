# YCSM Advanced Camera Engine

A professional hybrid Flutter + Kotlin camera system built directly on Android’s Camera2 API.

This project implements a fully manual camera pipeline with Flutter UI controls and a native Camera2 engine using PlatformView integration.

This project does NOT use the Flutter `camera` plugin.

---

## 🏗 Architecture Overview

Flutter UI (Sliders + Capture Button)
        ↓
MethodChannel
        ↓
Shared CameraEngine (Kotlin)
        ↓
Camera2 API
        ↓
Hardware Camera

Preview Rendering:
AndroidView → TextureView → Camera2

Storage:
Camera2 → ImageReader → MediaStore (Scoped Storage)

---

## 🚀 Implemented Features

### ✅ 1. Native Camera2 Preview
- TextureView rendering
- CameraManager + CameraDevice
- CaptureRequest (TEMPLATE_PREVIEW)
- CameraCaptureSession
- Background HandlerThread

---

### ✅ 2. Manual Exposure Control (Pro Mode)

Auto exposure disabled.

Manual controls:
- ISO (SENSOR_SENSITIVITY)
- Shutter Speed (SENSOR_EXPOSURE_TIME)
- CONTROL_MODE_OFF
- CONTROL_AE_MODE_OFF

Live preview updates in real-time.

---

### ✅ 3. Manual Focus Control

Manual focus using:

- CONTROL_AF_MODE_OFF
- LENS_FOCUS_DISTANCE (diopters)

Focus slider implemented in Flutter UI.

Hardware minimum focus distance read from:
CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE

---

### ✅ 4. JPEG Capture Pipeline

- ImageReader (JPEG)
- TEMPLATE_STILL_CAPTURE
- Manual ISO, shutter, focus preserved
- Orientation applied via JPEG_ORIENTATION

---

### ✅ 5. Scoped Storage (MediaStore)

Images saved using modern MediaStore API.

Location:
DCIM/YCSM_Camera/

- No storage permission required
- Fully Android 10+ compliant
- Instant gallery visibility
- Uses IS_PENDING workflow

---

### ✅ 6. Auto Orientation Correction

JPEG orientation computed from:
Activity → WindowManager → Display rotation

Applied via:
CaptureRequest.JPEG_ORIENTATION

---

### ✅ 7. EXIF Metadata Injection

After capture, EXIF is written using ExifInterface.

Stored metadata:
- ISO speed rating
- Exposure time
- DateTimeOriginal
- Device manufacturer
- Device model
- Lens focal length

EXIF format compliant:
yyyy:MM:dd HH:mm:ss

---

### ✅ 8. Hardware Capability Detection

Using CameraCharacteristics:

- Hardware level (LEGACY / LIMITED / FULL / LEVEL_3)
- ISO range
- Exposure time range
- RAW support
- Minimum focus distance
- Available focal lengths

---

## 📂 Project Structure

android/app/src/main/kotlin/com/archy/ycsm_cam/

- MainActivity.kt
- CameraEngine.kt
- CameraPreviewView.kt
- CameraPreviewFactory.kt
- CameraEngineHolder.kt

lib/

- main.dart (UI controls)

---

## ⚙ Requirements

- Android API 21+
- Camera2 FULL or LEVEL_3 recommended
- Device supporting manual controls

---

## 🔥 Current Capabilities

✔ Native Camera2 preview  
✔ Manual ISO  
✔ Manual shutter speed  
✔ Manual focus distance  
✔ MediaStore scoped saving  
✔ Auto orientation correction  
✔ EXIF metadata injection  
✔ Flutter ↔ Kotlin MethodChannel bridge  
✔ PlatformView integration  

---

## 🎯 Planned Upgrades

- RAW (DNG) capture via DngCreator
- Histogram overlay
- Focus peaking
- Tap-to-focus region
- Burst mode
- HDR merge pipeline
- Real-time YUV streaming for ML

---

## 📌 Goal

Build a production-grade hybrid camera engine comparable to advanced Android photography apps while retaining Flutter UI flexibility.
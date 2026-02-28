# YCSM Advanced Camera

A hybrid Flutter + Kotlin Camera2 implementation with a native preview engine.

This project builds a professional-level Android camera architecture using:

- Flutter (UI Layer)
- Kotlin (Native Camera Engine)
- Camera2 API (Low-level hardware control)

---

## 🏗 Architecture

Flutter (UI Layer)
↓
MethodChannel (Planned)
↓
CameraEngine.kt (Native)
↓
Camera2 API
↓
Hardware Camera

Currently implemented:
✔ Native Camera2 preview
✔ Background threading
✔ Runtime permission handling
✔ TextureView rendering pipeline

---

## Stage 1 — Base Setup

- Created Flutter project
- Configured Android minSdkVersion 21
- Added CAMERA permission
- Implemented runtime permission request
- Verified camera open without crash

---

## Stage 2 — Native Preview Engine

Implemented:

- TextureView preview (programmatic)
- CameraManager
- CameraDevice
- CameraCaptureSession
- CaptureRequest (TEMPLATE_PREVIEW)
- Background HandlerThread
- Repeating preview request

### Camera Flow

1. Start background thread
2. Wait for TextureView surface
3. Open CameraDevice
4. Create CaptureRequest (Preview)
5. Create CaptureSession
6. Start repeating request

---

## Project Structure (Current)

android/app/src/main/kotlin/com/archy/ycsm_cam/

- MainActivity.kt
- CameraEngine.kt

---

## Requirements

- Android API 21+
- Camera permission (runtime required)
- Physical Android device recommended

---

## What’s Next

Upcoming phases:

- Manual ISO control
- Manual shutter speed
- Still image capture
- RAW (DNG) capture
- Flutter ↔ Kotlin MethodChannel bridge
- Real-time frame processing

---

## Goal

Build a production-level hybrid camera system similar to advanced DSLR-style Android camera apps.

---

## Note

This implementation uses Camera2 API directly (not the Flutter `camera` plugin).

Device hardware capabilities may vary depending on camera support level.
package com.archy.ycsm_cam

import android.content.Context
import android.graphics.SurfaceTexture
import android.hardware.camera2.*
import android.view.Surface
import android.view.TextureView
import android.os.Handler
import android.os.HandlerThread
import android.media.ImageReader
import android.media.Image
import android.graphics.ImageFormat

class CameraEngine(private val context: Context) {

    private var currentISO = 300
    private var currentExposureTime: Long =  40_000_000L // 1/25s

    private lateinit var textureView: TextureView
    private lateinit var cameraManager: CameraManager
    private var cameraDevice: CameraDevice? = null
    private var captureSession: CameraCaptureSession? = null
    private lateinit var previewRequestBuilder: CaptureRequest.Builder

    private lateinit var backgroundThread: HandlerThread
    private lateinit var backgroundHandler: Handler

    private lateinit var imageReader: ImageReader

    fun setTextureView(tv: TextureView) {
        textureView = tv
    }

    fun startCamera() {
        startBackgroundThread()

        if (textureView.isAvailable) {
            openCamera()
        } else {
            textureView.surfaceTextureListener = surfaceTextureListener
        }
    }

    private val surfaceTextureListener =
        object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(
                surface: SurfaceTexture,
                width: Int,
                height: Int
            ) {
                openCamera()
            }

            override fun onSurfaceTextureSizeChanged(
                surface: SurfaceTexture,
                width: Int,
                height: Int
            ) {}

            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture) = true
            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
        }

    private fun openCamera() {
        cameraManager =
            context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

        val cameraId = cameraManager.cameraIdList[0]

        // Check hardware level and capabilities
        checkHardwareLevel(cameraId)

        cameraManager.openCamera(
            cameraId,
            object : CameraDevice.StateCallback() {

                override fun onOpened(camera: CameraDevice) {
                    cameraDevice = camera
                    createPreviewSession()
                }

                override fun onDisconnected(camera: CameraDevice) {
                    camera.close()
                }

                override fun onError(camera: CameraDevice, error: Int) {
                    camera.close()
                }
            },
            backgroundHandler
        )
    }

    private fun createPreviewSession() {
        val texture = textureView.surfaceTexture!!
        texture.setDefaultBufferSize(1920, 1080)

        val surface = Surface(texture)

        previewRequestBuilder =
            cameraDevice!!.createCaptureRequest(
                CameraDevice.TEMPLATE_PREVIEW
            )
        previewRequestBuilder.addTarget(surface)

        cameraDevice!!.createCaptureSession(
            listOf(surface),
            object : CameraCaptureSession.StateCallback() {

                override fun onConfigured(session: CameraCaptureSession) {
                    captureSession = session


                    previewRequestBuilder.set(
                        CaptureRequest.CONTROL_MODE,
                        CameraMetadata.CONTROL_MODE_OFF
                    )

                    previewRequestBuilder.set(
                        CaptureRequest.CONTROL_AE_MODE,
                        CaptureRequest.CONTROL_AE_MODE_OFF
                    )

                    previewRequestBuilder.set(
                        CaptureRequest.SENSOR_SENSITIVITY,
                        currentISO
                    )

                    previewRequestBuilder.set(
                        CaptureRequest.SENSOR_EXPOSURE_TIME,
                        currentExposureTime
                    )

                    captureSession!!.setRepeatingRequest(
                        previewRequestBuilder.build(),
                        null,
                        backgroundHandler
                    )
                }

                override fun onConfigureFailed(session: CameraCaptureSession) {}
            },
            backgroundHandler
        )
    }

    private fun startBackgroundThread() {
        backgroundThread = HandlerThread("CameraBackground")
        backgroundThread.start()
        backgroundHandler = Handler(backgroundThread.looper)
    }
    // Change ISO dynamically
    fun setISO(iso: Int) {
        currentISO = iso
        updatePreview()
    }

    // Change shutter dynamically
    fun setExposureTime(exposureTime: Long) {
        currentExposureTime = exposureTime
        updatePreview()
    }

    // Apply changes to preview
    private fun updatePreview() {

        previewRequestBuilder.set(
            CaptureRequest.SENSOR_SENSITIVITY,
            currentISO
        )

        previewRequestBuilder.set(
            CaptureRequest.SENSOR_EXPOSURE_TIME,
            currentExposureTime
        )

        captureSession?.setRepeatingRequest(
            previewRequestBuilder.build(),
            null,
            backgroundHandler
        )
    }
    private fun checkHardwareLevel(cameraId: String) {
        val characteristics = cameraManager.getCameraCharacteristics(cameraId)

        val level = characteristics.get(
            CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL
        )

        val levelString = when (level) {
            CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> "LEGACY"
            CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "LIMITED"
            CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "FULL"
            CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "LEVEL_3"
            else -> "UNKNOWN"
        }

        println("Camera Hardware Level: $levelString")

        // ISO Range
        val isoRange = characteristics.get(
            CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE
        )
        println("ISO Range: $isoRange")

        // Exposure Range
        val exposureRange = characteristics.get(
            CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE
        )
        println("Exposure Range: $exposureRange")

        // RAW Support
        val capabilities = characteristics.get(
            CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES
        )

        val rawSupported = capabilities?.contains(
            CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW
        ) ?: false

        println("RAW Supported: $rawSupported")
    }
    fun capturePhoto() {

        val captureBuilder =
            cameraDevice!!.createCaptureRequest(
                CameraDevice.TEMPLATE_STILL_CAPTURE
            )

        captureBuilder.addTarget(imageReader.surface)

        captureBuilder.set(
            CaptureRequest.CONTROL_MODE,
            CameraMetadata.CONTROL_MODE_OFF
        )

        captureBuilder.set(
            CaptureRequest.CONTROL_AE_MODE,
            CaptureRequest.CONTROL_AE_MODE_OFF
        )

        captureBuilder.set(
            CaptureRequest.SENSOR_SENSITIVITY,
            currentISO
        )

        captureBuilder.set(
            CaptureRequest.SENSOR_EXPOSURE_TIME,
            currentExposureTime
        )

        captureSession?.capture(
            captureBuilder.build(),
            null,
            backgroundHandler
        )
    }
}
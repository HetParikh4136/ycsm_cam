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
import android.util.Log
import androidx.exifinterface.media.ExifInterface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.app.Activity
import android.content.ContentValues
import android.provider.MediaStore

class CameraEngine(
        private val context: Context,
        private val activity: Activity
    ) {

    private var currentFocusDistance = 0f
    private var minimumFocusDistance = 0f
    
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

    private lateinit var cameraCharacteristics: CameraCharacteristics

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

        cameraCharacteristics = cameraManager.getCameraCharacteristics(cameraId)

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
        texture.setDefaultBufferSize(4096, 2304)

        val surface = Surface(texture)

        imageReader = ImageReader.newInstance(
            4096,
            2304,
            ImageFormat.JPEG,
            1
        )

        imageReader.setOnImageAvailableListener({ reader ->
            val image = reader.acquireLatestImage() ?: return@setOnImageAvailableListener

            val buffer = image.planes[0].buffer
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)

            saveImage(bytes)

            image.close()
        }, backgroundHandler)

        previewRequestBuilder =
            cameraDevice!!.createCaptureRequest(
                CameraDevice.TEMPLATE_PREVIEW
            )
        previewRequestBuilder.addTarget(surface)

        cameraDevice!!.createCaptureSession(
            listOf(surface, imageReader.surface),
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

                    previewRequestBuilder.set(
                        CaptureRequest.CONTROL_AF_MODE,
                        CameraMetadata.CONTROL_AF_MODE_OFF
                    )

                    previewRequestBuilder.set(
                        CaptureRequest.LENS_FOCUS_DISTANCE,
                        currentFocusDistance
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
        android.util.Log.d("CAM_TEST", "Exposure set to: $exposureTime")
        currentExposureTime = exposureTime
        updatePreview()
    }

    fun setFocusDistance(distance: Float) {
        currentFocusDistance = distance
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

        previewRequestBuilder.set(
            CaptureRequest.LENS_FOCUS_DISTANCE,
            currentFocusDistance
        )

        captureSession?.setRepeatingRequest(
            previewRequestBuilder.build(),
            null,
            backgroundHandler
        )
    }
    private fun checkHardwareLevel(cameraId: String) {

        val level = cameraCharacteristics.get(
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
        val isoRange = cameraCharacteristics.get(
            CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE
        )
        println("ISO Range: $isoRange")

        // Exposure Range
        val exposureRange = cameraCharacteristics.get(
            CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE
        )
        println("Exposure Range: $exposureRange")

        // RAW Support
        val capabilities = cameraCharacteristics.get(
            CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES
        )

        val rawSupported = capabilities?.contains(
            CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW
        ) ?: false

        println("RAW Supported: $rawSupported")

        val cameraCharacteristics = cameraManager.getCameraCharacteristics(cameraId)
            
        minimumFocusDistance =
         cameraCharacteristics.get(
                CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE
            ) ?: 0f

        println("Min Focus Distance (diopters): $minimumFocusDistance")
    }

    fun capturePhoto() {

        android.util.Log.d("CAM_TEST", "Inside capturePhoto()")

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

        captureBuilder.set(
            CaptureRequest.JPEG_ORIENTATION,
            getJpegOrientation()
        )

        captureBuilder.set(
            CaptureRequest.CONTROL_AF_MODE,
            CameraMetadata.CONTROL_AF_MODE_OFF
        )

        captureBuilder.set(
            CaptureRequest.LENS_FOCUS_DISTANCE,
            currentFocusDistance
        )

        captureSession?.capture(
            captureBuilder.build(),
            null,
            backgroundHandler
        )
    }

    private fun saveImage(bytes: ByteArray) {
        val resolver = context.contentResolver

        val fileName =
            "YCSM_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"

        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "DCIM/YCSM_Camera")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val collection =
            MediaStore.Images.Media.getContentUri(
                MediaStore.VOLUME_EXTERNAL_PRIMARY
            )

        val itemUri = resolver.insert(collection, contentValues)

        itemUri?.let { uri ->

            resolver.openOutputStream(uri)?.use {
                it.write(bytes)
            }

            resolver.openFileDescriptor(uri, "rw")?.use { pfd ->
                val exif = ExifInterface(pfd.fileDescriptor)

                exif.setAttribute(
                    ExifInterface.TAG_ISO_SPEED_RATINGS,
                    currentISO.toString()
                )

                val exposureSeconds =
                    currentExposureTime / 1_000_000_000.0

                exif.setAttribute(
                    ExifInterface.TAG_EXPOSURE_TIME,
                    exposureSeconds.toString()
                )

                val dateTime = SimpleDateFormat(
                    "yyyy:MM:dd HH:mm:ss",
                    Locale.getDefault()
                ).format(Date())

                exif.setAttribute(
                    ExifInterface.TAG_DATETIME_ORIGINAL,
                    dateTime
                )

                exif.saveAttributes()
            }

            contentValues.clear()
            contentValues.put(
                MediaStore.Images.Media.IS_PENDING,
                0
            )

            resolver.update(uri, contentValues, null, null)

            Log.d("CAM_TEST", "Saved: $fileName")
        }
    }

    private fun getJpegOrientation(): Int {

        val rotation = activity.windowManager
            .defaultDisplay
            .rotation

        return when (rotation) {
            android.view.Surface.ROTATION_0 -> 90
            android.view.Surface.ROTATION_90 -> 0
            android.view.Surface.ROTATION_180 -> 270
            android.view.Surface.ROTATION_270 -> 180
            else -> 0
        }
    }
}
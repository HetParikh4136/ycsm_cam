package com.archy.ycsm_cam

import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {

    private val CHANNEL = "advanced_camera"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        flutterEngine
            .platformViewsController
            .registry
            .registerViewFactory(
                "camera_preview",
                CameraPreviewFactory()
            )

        MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger,
            CHANNEL
        ).setMethodCallHandler { call, result ->

            val engine = CameraEngineHolder.engine

            when (call.method) {

                "setISO" -> {
                    val iso = call.arguments as Int
                    engine?.setISO(iso)
                    result.success(null)
                }

                "setShutter" -> {
                    val exposure = call.arguments as Long
                    engine?.setExposureTime(exposure)
                    result.success(null)
                }

                "capturePhoto" -> {
                    engine?.capturePhoto()
                    result.success(null)
                }

                else -> result.notImplemented()
            }
        }
    }
}
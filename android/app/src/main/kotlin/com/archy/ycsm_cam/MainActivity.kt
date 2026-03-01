package com.archy.ycsm_cam

import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import android.util.Log

class MainActivity : FlutterActivity() {

    private val CHANNEL = "advanced_camera"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        flutterEngine
            .platformViewsController
            .registry
            .registerViewFactory(
                "camera_preview",
                CameraPreviewFactory(this)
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
                    val exposure = (call.arguments as Number).toLong()
                    engine?.setExposureTime(exposure)
                    result.success(null)
                }

                "setFocus" -> {
                    val focus = (call.arguments as Number).toFloat()
                    engine?.setFocusDistance(focus)
                    result.success(null)
                }

                "capturePhoto" -> {
                    val engine = CameraEngineHolder.engine
                    android.util.Log.d("CAM_TEST", "Engine null? ${engine == null}")
                    engine?.capturePhoto()
                    result.success(null)
                }

                else -> result.notImplemented()
            }
        }
    }
}
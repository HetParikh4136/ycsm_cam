package com.archy.ycsm_cam

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.view.TextureView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import io.flutter.plugin.platform.PlatformView

class CameraPreviewView(
    private val context: Context,
    private val activity: android.app.Activity
) : PlatformView {

    private val textureView = TextureView(context)
    private val cameraEngine = CameraEngine(context, activity)

    init {
        CameraEngineHolder.engine = cameraEngine
        cameraEngine.setTextureView(textureView)
        cameraEngine.startCamera()
    }

    override fun getView(): TextureView {
        return textureView
    }

    override fun dispose() {}
}
package com.archy.ycsm_cam

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.view.TextureView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import io.flutter.plugin.platform.PlatformView

class CameraPreviewView(
    private val context: Context
) : PlatformView {

    private val textureView = TextureView(context)
    private val cameraEngine = CameraEngine(context)

    init {
        CameraEngineHolder.engine = cameraEngine
        cameraEngine.setTextureView(textureView)

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            cameraEngine.startCamera()
        }
    }

    override fun getView(): TextureView {
        return textureView
    }

    override fun dispose() {}
}
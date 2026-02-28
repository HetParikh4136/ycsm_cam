// package com.archy.ycsm_cam

// import android.annotation.SuppressLint
// import android.content.Context
// import android.hardware.camera2.CameraDevice
// import android.hardware.camera2.CameraManager

// class CameraEngine(private val context: Context) {

//     private lateinit var cameraManager: CameraManager
//     private var cameraDevice: CameraDevice? = null

//     @SuppressLint("MissingPermission")
//     fun initCamera() {
//         cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
//         val cameraId = cameraManager.cameraIdList[0]

//         cameraManager.openCamera(cameraId, object : CameraDevice.StateCallback() {
//             override fun onOpened(camera: CameraDevice) {
//                 cameraDevice = camera
//             }

//             override fun onDisconnected(camera: CameraDevice) {
//                 camera.close()
//             }

//             override fun onError(camera: CameraDevice, error: Int) {
//                 camera.close()
//             }
//         }, null)
//     }
// }

package com.archy.ycsm_cam

import android.content.Context
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager

class CameraEngine(private val context: Context) {

    private lateinit var cameraManager: CameraManager
    private var cameraDevice: CameraDevice? = null

    fun initCamera() {
        cameraManager =
            context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

        val cameraId = cameraManager.cameraIdList[0]

        cameraManager.openCamera(
            cameraId,
            object : CameraDevice.StateCallback() {

                override fun onOpened(camera: CameraDevice) {
                    cameraDevice = camera
                }

                override fun onDisconnected(camera: CameraDevice) {
                    camera.close()
                }

                override fun onError(camera: CameraDevice, error: Int) {
                    camera.close()
                }
            },
            null
        )
    }
}
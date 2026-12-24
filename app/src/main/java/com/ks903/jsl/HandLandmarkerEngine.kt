package com.ks903.jsl

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker

/**
 * On-device landmark extraction only. This class does NOT translate JSL.
 * A separately trained/licensed JSL sequence model is required for translation.
 */
class HandLandmarkerEngine(
    context: Context,
    private val onHandsDetected: (handCount: Int, pointCount: Int) -> Unit,
    private val onError: (String) -> Unit
) : AutoCloseable {

    private val landmarker: HandLandmarker

    init {
        val options = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath("models/hand_landmarker.task")
                    .build()
            )
            .setRunningMode(RunningMode.VIDEO)
            .setNumHands(2)
            .build()
        landmarker = HandLandmarker.createFromOptions(context, options)
    }

    fun analyze(imageProxy: ImageProxy) {
        var bitmap: Bitmap? = null
        var rotated: Bitmap? = null
        try {
            bitmap = imageProxy.toBitmap()
            val degrees = imageProxy.imageInfo.rotationDegrees
            val input = if (degrees == 0) bitmap else {
                val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            }
            rotated = if (input !== bitmap) input else null
            val mpImage = BitmapImageBuilder(input).build()
            // Synchronous VIDEO mode keeps the bitmap alive until inference finishes.
            val result = landmarker.detectForVideo(mpImage, SystemClock.uptimeMillis())
            val hands = result.landmarks()
            onHandsDetected(hands.size, hands.sumOf { it.size })
        } catch (error: Exception) {
            onError(error.message ?: "フレーム解析に失敗しました")
        } finally {
            rotated?.recycle()
            bitmap?.recycle()
            imageProxy.close()
        }
    }

    override fun close() {
        landmarker.close()
    }
}

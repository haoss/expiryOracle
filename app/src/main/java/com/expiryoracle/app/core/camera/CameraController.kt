package com.expiryoracle.app.core.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.expiryoracle.app.core.privacy.CapturedScanPayload
import com.expiryoracle.app.core.privacy.PrivacyManager
import com.expiryoracle.app.domain.scan.CircleGeometry
import com.expiryoracle.app.domain.scan.CoordinateMapper
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.max

enum class CameraErrorReason {
    UNAVAILABLE,
    IN_USE,
    UNSUPPORTED,
    INIT_FAILED,
    CAPTURE_FAILED
}

/**
 * Manages CameraX lifecycle using ONLY the back camera and no flash.
 * Captures frames strictly into RAM via [ImageCapture.OnImageCapturedCallback]
 * and immediately closes [ImageProxy] buffers.
 */
class CameraController(
    private val context: Context,
    private val privacyManager: PrivacyManager
) {
    private var cameraProvider: ProcessCameraProvider? = null
    private var imageCapture: ImageCapture? = null
    private val captureExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    fun bindBackCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onReady: () -> Unit,
        onError: (CameraErrorReason) -> Unit
    ) {
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val providerFuture = ProcessCameraProvider.getInstance(context)

        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider

                val backCamera = CameraSelector.DEFAULT_BACK_CAMERA
                if (!provider.hasCamera(backCamera)) {
                    onError(CameraErrorReason.UNAVAILABLE)
                    return@addListener
                }

                previewView.scaleType = PreviewView.ScaleType.FILL_CENTER

                val preview = Preview.Builder()
                    .build()
                    .also { it.surfaceProvider = previewView.surfaceProvider }

                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .setFlashMode(ImageCapture.FLASH_MODE_OFF)
                    .build()

                provider.unbindAll()
                val camera = provider.bindToLifecycle(
                    lifecycleOwner,
                    backCamera,
                    preview,
                    capture
                )
                imageCapture = capture

                camera.cameraInfo.cameraState.observe(lifecycleOwner) { state ->
                    when (state.type) {
                        CameraState.Type.OPEN -> onReady()
                        CameraState.Type.CLOSED,
                        CameraState.Type.CLOSING -> Unit
                        CameraState.Type.PENDING_OPEN -> Unit
                        CameraState.Type.OPENING -> Unit
                    }
                    state.error?.let { cameraError ->
                        val reason = when (cameraError.code) {
                            CameraState.ERROR_CAMERA_IN_USE,
                            CameraState.ERROR_MAX_CAMERAS_IN_USE -> CameraErrorReason.IN_USE
                            CameraState.ERROR_CAMERA_DISABLED,
                            CameraState.ERROR_DO_NOT_DISTURB_MODE_ENABLED -> CameraErrorReason.UNAVAILABLE
                            CameraState.ERROR_STREAM_CONFIG -> CameraErrorReason.UNSUPPORTED
                            else -> CameraErrorReason.INIT_FAILED
                        }
                        onError(reason)
                    }
                }
            } catch (_: IllegalArgumentException) {
                onError(CameraErrorReason.UNSUPPORTED)
            } catch (_: IllegalStateException) {
                onError(CameraErrorReason.INIT_FAILED)
            } catch (_: Exception) {
                onError(CameraErrorReason.INIT_FAILED)
            }
        }, mainExecutor)
    }

    fun captureFrameInMemory(
        circle: CircleGeometry,
        previewWidth: Float,
        previewHeight: Float,
        onCaptured: () -> Unit,
        onError: (CameraErrorReason) -> Unit
    ) {
        val capture = imageCapture
        if (capture == null || previewWidth <= 0f || previewHeight <= 0f) {
            onError(CameraErrorReason.CAPTURE_FAILED)
            return
        }

        val mainExecutor = ContextCompat.getMainExecutor(context)
        capture.takePicture(
            captureExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val rotationDegrees = image.imageInfo.rotationDegrees
                        val rawWidth = image.width
                        val rawHeight = image.height
                        val uprightBitmap = imageProxyToUprightBitmap(image, MAX_ANALYSIS_EDGE_PX)

                        val mappedRegion = CoordinateMapper.mapPreviewCircleToUprightImage(
                            circle = circle,
                            previewWidth = previewWidth,
                            previewHeight = previewHeight,
                            rawImageWidth = rawWidth,
                            rawImageHeight = rawHeight,
                            rotationDegrees = rotationDegrees
                        )

                        // Scale mapped region if the upright bitmap was downscaled for RAM safety.
                        val scaleFactor = if (mappedRegion.uprightImageWidth > 0) {
                            uprightBitmap.width.toFloat() / mappedRegion.uprightImageWidth.toFloat()
                        } else {
                            1f
                        }
                        val scaledRegion = mappedRegion.copy(
                            uprightCenterX = mappedRegion.uprightCenterX * scaleFactor,
                            uprightCenterY = mappedRegion.uprightCenterY * scaleFactor,
                            uprightRadiusPx = mappedRegion.uprightRadiusPx * scaleFactor,
                            uprightImageWidth = uprightBitmap.width,
                            uprightImageHeight = uprightBitmap.height
                        )

                        privacyManager.storeInMemoryPayload(
                            CapturedScanPayload(
                                bitmap = uprightBitmap,
                                region = scaledRegion
                            )
                        )
                        mainExecutor.execute { onCaptured() }
                    } catch (_: Exception) {
                        privacyManager.clearActivePayload()
                        mainExecutor.execute { onError(CameraErrorReason.CAPTURE_FAILED) }
                    } catch (_: OutOfMemoryError) {
                        privacyManager.clearActivePayload()
                        mainExecutor.execute { onError(CameraErrorReason.CAPTURE_FAILED) }
                    } finally {
                        image.close()
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    privacyManager.clearActivePayload()
                    mainExecutor.execute { onError(CameraErrorReason.CAPTURE_FAILED) }
                }
            }
        )
    }

    fun unbind() {
        imageCapture = null
        cameraProvider?.unbindAll()
    }

    private fun imageProxyToUprightBitmap(image: ImageProxy, maxEdgePx: Int): Bitmap {
        val sourceBitmap = image.toBitmap()
        val rotation = image.imageInfo.rotationDegrees
        val longestEdge = max(sourceBitmap.width, sourceBitmap.height)
        val scale = if (longestEdge > maxEdgePx) {
            maxEdgePx.toFloat() / longestEdge.toFloat()
        } else {
            1f
        }

        if (rotation == 0 && scale == 1f) {
            return sourceBitmap
        }

        val matrix = Matrix().apply {
            if (scale < 1f) {
                postScale(scale, scale)
            }
            if (rotation != 0) {
                postRotate(rotation.toFloat())
            }
        }

        val transformed = Bitmap.createBitmap(
            sourceBitmap,
            0,
            0,
            sourceBitmap.width,
            sourceBitmap.height,
            matrix,
            true
        )
        if (transformed !== sourceBitmap) {
            sourceBitmap.recycle()
        }
        return transformed
    }

    companion object {
        private const val MAX_ANALYSIS_EDGE_PX = 1280
    }
}

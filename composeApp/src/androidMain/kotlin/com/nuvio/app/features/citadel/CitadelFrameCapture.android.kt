package com.nuvio.app.features.citadel

import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.view.PixelCopy
import android.view.SurfaceView
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayOutputStream
import java.lang.ref.WeakReference
import kotlin.coroutines.resume

internal object CitadelPlayerSurfaceRegistry {
    @Volatile
    private var activeViewRef: WeakReference<View>? = null

    fun register(view: View) {
        activeViewRef = WeakReference(view)
    }

    fun unregister(view: View) {
        if (activeViewRef?.get() === view) {
            activeViewRef = null
        }
    }

    fun get(): View? = activeViewRef?.get()
}

private fun findTextureView(root: View): TextureView? {
    if (root is TextureView && root.isAvailable) return root
    if (root is ViewGroup) {
        for (i in 0 until root.childCount) {
            val hit = findTextureView(root.getChildAt(i))
            if (hit != null) return hit
        }
    }
    return null
}

private fun findSurfaceView(root: View): SurfaceView? {
    if (root is PlayerView) {
        val videoSurface = root.videoSurfaceView
        if (videoSurface is SurfaceView && videoSurface.holder?.surface?.isValid == true) {
            return videoSurface
        }
    }
    if (root is SurfaceView && root.holder?.surface?.isValid == true) return root
    if (root is ViewGroup) {
        for (i in 0 until root.childCount) {
            val hit = findSurfaceView(root.getChildAt(i))
            if (hit != null) return hit
        }
    }
    return null
}

private fun encodeScaledJpegDataUrl(bitmap: Bitmap): String? = runCatching {
    val maxWidth = 960
    val scaled = if (bitmap.width > maxWidth && bitmap.height > 0) {
        val targetH = ((bitmap.height.toFloat() / bitmap.width.toFloat()) * maxWidth).toInt().coerceAtLeast(1)
        Bitmap.createScaledBitmap(bitmap, maxWidth, targetH, true)
    } else {
        bitmap
    }
    val out = ByteArrayOutputStream()
    scaled.compress(Bitmap.CompressFormat.JPEG, 80, out)
    if (scaled !== bitmap) scaled.recycle()
    val bytes = out.toByteArray()
    if (bytes.size < 128) return@runCatching null
    "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
}.getOrNull()

actual suspend fun captureActivePlayerFrameBase64(): String? = withTimeoutOrNull(2500L) {
    val view = CitadelPlayerSurfaceRegistry.get() ?: return@withTimeoutOrNull null

    // TextureView path (works across all API levels)
    val texture = findTextureView(view)
    if (texture != null && texture.width > 0 && texture.height > 0) {
        val bmp = withContext(Dispatchers.Main) {
            runCatching {
                val scale = if (texture.width > 960) 960f / texture.width.toFloat() else 1f
                val tw = (texture.width * scale).toInt().coerceAtLeast(32)
                val th = (texture.height * scale).toInt().coerceAtLeast(32)
                texture.getBitmap(tw, th)
            }.getOrNull()
        }
        if (bmp != null) {
            val encoded = withContext(Dispatchers.Default) { encodeScaledJpegDataUrl(bmp) }
            bmp.recycle()
            if (encoded != null) return@withTimeoutOrNull encoded
        }
    }

    // SurfaceView PixelCopy path (API 24+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        val surfaceView = findSurfaceView(view) ?: return@withTimeoutOrNull null
        val w = surfaceView.width
        val h = surfaceView.height
        if (w < 32 || h < 32) return@withTimeoutOrNull null

        val scale = if (w > 960) 960f / w.toFloat() else 1f
        val tw = (w * scale).toInt().coerceAtLeast(32)
        val th = (h * scale).toInt().coerceAtLeast(32)
        val bitmap = runCatching { Bitmap.createBitmap(tw, th, Bitmap.Config.ARGB_8888) }.getOrNull()
            ?: return@withTimeoutOrNull null

        val copied = suspendCancellableCoroutine<Boolean> { cont ->
            val handler = Handler(Looper.getMainLooper())
            try {
                PixelCopy.request(
                    surfaceView,
                    bitmap,
                    { result ->
                        if (cont.isActive) cont.resume(result == PixelCopy.SUCCESS)
                    },
                    handler,
                )
            } catch (_: Throwable) {
                if (cont.isActive) cont.resume(false)
            }
        }

        if (copied) {
            val encoded = withContext(Dispatchers.Default) { encodeScaledJpegDataUrl(bitmap) }
            bitmap.recycle()
            return@withTimeoutOrNull encoded
        } else {
            bitmap.recycle()
        }
    }

    null
}

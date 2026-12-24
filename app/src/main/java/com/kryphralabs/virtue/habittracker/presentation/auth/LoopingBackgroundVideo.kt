package com.kryphralabs.virtue.habittracker.presentation.auth

import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.provider.Settings
import android.view.Surface
import android.view.TextureView
import androidx.annotation.RawRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury

enum class VideoScaleMode {
    /** Fits the entire video inside the container while preserving its exact aspect ratio (no cropping). */
    FIT_CENTER,

    /** Fills the entire container while preserving aspect ratio, cropping any overflow. */
    CENTER_CROP
}

/**
 * Lifecycle-aware, muted, seamlessly looping video using [TextureView] and [MediaPlayer].
 *
 * Uses [TextureView] instead of [android.view.SurfaceView] so Compose alpha animations, scrim
 * overlays, and NavHost fade transitions render cleanly with zero clipped dark-box artifacts.
 *
 * @param scaleMode Controls whether the video is fitted completely inside the container
 * ([VideoScaleMode.FIT_CENTER]) or center-cropped to fill it ([VideoScaleMode.CENTER_CROP]).
 * @param zoomFactor Extra uniform scale applied in [VideoScaleMode.CENTER_CROP] (>= 1f).
 * @param verticalShiftFraction Optional vertical translation as a fraction of view height
 * (negative shifts content upward, positive shifts content downward).
 * @param defaultAspectRatio Initial width/height ratio used before [MediaPlayer] reports video size
 * (and in Compose previews).
 * @param edgeFadeColor Optional background color used to softly feather the video edges into the
 * surrounding surface.
 */
@Composable
fun LoopingBackgroundVideo(
    @RawRes rawResId: Int,
    modifier: Modifier = Modifier,
    scaleMode: VideoScaleMode = VideoScaleMode.CENTER_CROP,
    zoomFactor: Float = 1f,
    verticalShiftFraction: Float = 0f,
    defaultAspectRatio: Float = 1080f / 1350f,
    edgeFadeColor: Color = Color.Transparent
) {
    val isInPreview = LocalInspectionMode.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var videoAspectRatio by remember(rawResId, defaultAspectRatio) {
        mutableFloatStateOf(defaultAspectRatio.coerceAtLeast(0.1f))
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val boxRatio = if (maxHeight > 0.dp) maxWidth / maxHeight else videoAspectRatio
        val videoFrameModifier = when (scaleMode) {
            VideoScaleMode.FIT_CENTER -> {
                if (videoAspectRatio > boxRatio) {
                    Modifier.size(width = maxWidth, height = maxWidth / videoAspectRatio)
                } else {
                    Modifier.size(width = maxHeight * videoAspectRatio, height = maxHeight)
                }
            }
            VideoScaleMode.CENTER_CROP -> Modifier.fillMaxSize()
        }

        if (isInPreview) {
            Box(
                modifier = videoFrameModifier.background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            VirtueLuxury.HearthGlow.copy(alpha = 0.28f),
                            VirtueLuxury.BannerTintStart,
                            VirtueLuxury.ForestNight
                        ),
                        center = Offset(540f, 520f),
                        radius = 860f
                    )
                )
            )
            return@BoxWithConstraints
        }

        var isFirstFrameRendered by remember(rawResId) { mutableStateOf(false) }
        val videoAlpha by animateFloatAsState(
            targetValue = if (isFirstFrameRendered) 1f else 0f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            label = "authVideoFadeIn"
        )

        val holder = remember(rawResId, scaleMode, zoomFactor, verticalShiftFraction) {
            VideoPlayerHolder(
                scaleMode = scaleMode,
                zoomFactor = zoomFactor.coerceAtLeast(1f),
                verticalShiftFraction = verticalShiftFraction
            )
        }

        DisposableEffect(lifecycleOwner, holder) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> holder.resume()
                    Lifecycle.Event.ON_PAUSE -> holder.pause()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                holder.release()
            }
        }

        Box(modifier = videoFrameModifier) {
            // Poster Art background layer (always present so black box never appears)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                VirtueLuxury.HearthGlow.copy(alpha = 0.28f),
                                VirtueLuxury.BannerTintStart,
                                VirtueLuxury.ForestNight
                            ),
                            center = Offset(540f, 520f),
                            radius = 860f
                        )
                    )
            )

            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(videoAlpha),
                factory = { context ->
                    TextureView(context).apply {
                        isOpaque = false
                        addOnLayoutChangeListener { view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
                            val newWidth = right - left
                            val newHeight = bottom - top
                            val oldWidth = oldRight - oldLeft
                            val oldHeight = oldBottom - oldTop
                            if (newWidth > 0 && newHeight > 0 && (newWidth != oldWidth || newHeight != oldHeight)) {
                                holder.updateViewSize(view as TextureView, newWidth, newHeight)
                            }
                        }
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                holder.attachAndStart(
                                    textureView = this@apply,
                                    surfaceTexture = surfaceTexture,
                                    viewWidth = width,
                                    viewHeight = height,
                                    rawResId = rawResId,
                                    shouldAutoStart = {
                                        lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                                    },
                                    onVideoSizeDetected = { vw, vh ->
                                        if (vw > 0 && vh > 0) {
                                            post { videoAspectRatio = vw.toFloat() / vh.toFloat() }
                                        }
                                    },
                                    onFirstFrame = {
                                        post { isFirstFrameRendered = true }
                                    }
                                )
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                holder.updateViewSize(this@apply, width, height)
                            }

                            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                                holder.release()
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                        }
                    }
                }
            )

            if (edgeFadeColor != Color.Transparent) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .align(Alignment.TopCenter)
                        .background(Brush.verticalGradient(listOf(edgeFadeColor, Color.Transparent)))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, edgeFadeColor)))
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(12.dp)
                        .align(Alignment.CenterStart)
                        .background(Brush.horizontalGradient(listOf(edgeFadeColor, Color.Transparent)))
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(12.dp)
                        .align(Alignment.CenterEnd)
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, edgeFadeColor)))
                )
            }
        }
    }
}

private class VideoPlayerHolder(
    private val scaleMode: VideoScaleMode,
    private val zoomFactor: Float,
    private val verticalShiftFraction: Float
) {
    private var mediaPlayer: MediaPlayer? = null
    private var surface: Surface? = null
    private var videoWidth: Int = 0
    private var videoHeight: Int = 0
    @Volatile
    private var isPrepared: Boolean = false
    @Volatile
    private var generation: Long = 0L
    private var reducedMotion: Boolean = false

    @Synchronized
    fun attachAndStart(
        textureView: TextureView,
        surfaceTexture: SurfaceTexture,
        viewWidth: Int,
        viewHeight: Int,
        @RawRes rawResId: Int,
        shouldAutoStart: () -> Boolean,
        onVideoSizeDetected: (Int, Int) -> Unit,
        onFirstFrame: () -> Unit
    ) {
        release()
        val currentGeneration = ++generation
        try {
            reducedMotion = isReducedMotionEnabled(textureView.context)
            val newSurface = Surface(surfaceTexture)
            surface = newSurface
            val player = MediaPlayer()
            mediaPlayer = player

            textureView.context.resources.openRawResourceFd(rawResId).use { afd ->
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }

            player.setSurface(newSurface)
            player.isLooping = !reducedMotion
            player.setVolume(0f, 0f)

            player.setOnVideoSizeChangedListener { _, vw, vh ->
                if (generation != currentGeneration) return@setOnVideoSizeChangedListener
                if (vw > 0 && vh > 0) {
                    videoWidth = vw
                    videoHeight = vh
                    onVideoSizeDetected(vw, vh)
                    textureView.post {
                        if (generation != currentGeneration) return@post
                        applyVideoTransform(
                            textureView = textureView,
                            viewWidth = if (textureView.width > 0) textureView.width else viewWidth,
                            viewHeight = if (textureView.height > 0) textureView.height else viewHeight,
                            videoWidth = vw,
                            videoHeight = vh,
                            scaleMode = scaleMode,
                            zoomFactor = zoomFactor,
                            verticalShiftFraction = verticalShiftFraction
                        )
                    }
                }
            }

            player.setOnInfoListener { _, what, _ ->
                if (generation != currentGeneration) return@setOnInfoListener false
                if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                    onFirstFrame()
                }
                false
            }

            player.setOnPreparedListener { mp ->
                if (generation != currentGeneration || mediaPlayer !== mp) return@setOnPreparedListener
                isPrepared = true
                if (mp.videoWidth > 0 && mp.videoHeight > 0) {
                    videoWidth = mp.videoWidth
                    videoHeight = mp.videoHeight
                    onVideoSizeDetected(videoWidth, videoHeight)
                    textureView.post {
                        if (generation != currentGeneration) return@post
                        applyVideoTransform(
                            textureView = textureView,
                            viewWidth = if (textureView.width > 0) textureView.width else viewWidth,
                            viewHeight = if (textureView.height > 0) textureView.height else viewHeight,
                            videoWidth = videoWidth,
                            videoHeight = videoHeight,
                            scaleMode = scaleMode,
                            zoomFactor = zoomFactor,
                            verticalShiftFraction = verticalShiftFraction
                        )
                    }
                }
                if (reducedMotion) {
                    try {
                        mp.seekTo(1)
                        onFirstFrame()
                    } catch (_: IllegalStateException) {
                        // Player was released before seek completed.
                    }
                } else if (shouldAutoStart()) {
                    try {
                        mp.start()
                        onFirstFrame()
                    } catch (_: IllegalStateException) {
                        // Player was released before start completed.
                    }
                }
            }

            player.setOnErrorListener { _, _, _ -> true }
            player.prepareAsync()
        } catch (_: Exception) {
            release()
        }
    }

    fun updateViewSize(textureView: TextureView, width: Int, height: Int) {
        if (videoWidth > 0 && videoHeight > 0) {
            applyVideoTransform(
                textureView = textureView,
                viewWidth = width,
                viewHeight = height,
                videoWidth = videoWidth,
                videoHeight = videoHeight,
                scaleMode = scaleMode,
                zoomFactor = zoomFactor,
                verticalShiftFraction = verticalShiftFraction
            )
        }
    }

    @Synchronized
    fun resume() {
        if (reducedMotion) return
        val player = mediaPlayer ?: return
        if (isPrepared && !player.isPlaying) {
            try {
                player.start()
            } catch (_: IllegalStateException) {
                // Ignore concurrent state transition.
            }
        }
    }

    @Synchronized
    fun pause() {
        val player = mediaPlayer ?: return
        if (isPrepared && player.isPlaying) {
            try {
                player.pause()
            } catch (_: IllegalStateException) {
                // Ignore concurrent state transition.
            }
        }
    }

    @Synchronized
    fun release() {
        generation++
        isPrepared = false
        mediaPlayer?.let { player ->
            try {
                player.setOnPreparedListener(null)
                player.setOnVideoSizeChangedListener(null)
                player.setOnInfoListener(null)
                player.setOnErrorListener(null)
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Exception) {
                // Ignore teardown races.
            }
            try {
                player.release()
            } catch (_: Exception) {
                // Ignore teardown races.
            }
        }
        mediaPlayer = null
        try {
            surface?.release()
        } catch (_: Exception) {
            // Ignore surface teardown races.
        }
        surface = null
    }
}

private fun applyVideoTransform(
    textureView: TextureView,
    viewWidth: Int,
    viewHeight: Int,
    videoWidth: Int,
    videoHeight: Int,
    scaleMode: VideoScaleMode,
    zoomFactor: Float,
    verticalShiftFraction: Float
) {
    if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return
    val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()

    val baseScaleX: Float
    val baseScaleY: Float
    when (scaleMode) {
        VideoScaleMode.FIT_CENTER -> {
            if (videoRatio > viewRatio) {
                baseScaleX = 1f
                baseScaleY = viewRatio / videoRatio
            } else {
                baseScaleX = videoRatio / viewRatio
                baseScaleY = 1f
            }
        }
        VideoScaleMode.CENTER_CROP -> {
            if (videoRatio > viewRatio) {
                baseScaleX = videoRatio / viewRatio
                baseScaleY = 1f
            } else {
                baseScaleX = 1f
                baseScaleY = viewRatio / videoRatio
            }
        }
    }

    val appliedZoom = if (scaleMode == VideoScaleMode.CENTER_CROP) zoomFactor else 1f
    val matrix = Matrix().apply {
        setScale(
            baseScaleX * appliedZoom,
            baseScaleY * appliedZoom,
            viewWidth / 2f,
            viewHeight / 2f
        )
        if (verticalShiftFraction != 0f) {
            postTranslate(0f, viewHeight * verticalShiftFraction)
        }
    }
    textureView.setTransform(matrix)
}

private fun isReducedMotionEnabled(context: Context): Boolean = try {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    ) == 0f
} catch (_: Exception) {
    false
}

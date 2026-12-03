package com.example.ui.screens

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    var isFadingOut by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var firstFrameRendered by remember { mutableStateOf(false) }
    val mediaPlayerHolder = remember { arrayOfNulls<MediaPlayer>(1) }

    val splashAlpha by animateFloatAsState(
        targetValue = if (isFadingOut) 0f else 1f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "splash_fade_out"
    )

    fun startFadeOut() {
        if (!isFadingOut) {
            isFadingOut = true
        }
    }

    LaunchedEffect(isFadingOut) {
        if (isFadingOut && !finished) {
            delay(560L)
            finished = true
            runCatching {
                mediaPlayerHolder[0]?.let { mp ->
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                }
                mediaPlayerHolder[0] = null
            }
            onFinished()
        }
    }

    // Fallback timeout (~6.5s) in case completion callback doesn't fire on some devices
    LaunchedEffect(Unit) {
        delay(6500L)
        startFadeOut()
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                mediaPlayerHolder[0]?.let { mp ->
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                }
                mediaPlayerHolder[0] = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = splashAlpha }
            .background(Color.White)
    ) {
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = true
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(
                            surfaceTexture: SurfaceTexture,
                            viewWidth: Int,
                            viewHeight: Int
                        ) {
                            runCatching {
                                val surface = Surface(surfaceTexture)
                                val afd = ctx.resources.openRawResourceFd(R.raw.splash_video)
                                val mp = MediaPlayer()
                                mediaPlayerHolder[0] = mp
                                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                afd.close()
                                mp.setSurface(surface)
                                mp.isLooping = false
                                mp.setVolume(0f, 0f)
                                mp.setOnPreparedListener { player ->
                                    applyFitCenterTransform(
                                        textureView = this@apply,
                                        viewWidth = viewWidth,
                                        viewHeight = viewHeight,
                                        videoWidth = player.videoWidth,
                                        videoHeight = player.videoHeight
                                    )
                                    player.start()
                                }
                                mp.setOnInfoListener { _, what, _ ->
                                    if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                        firstFrameRendered = true
                                    }
                                    false
                                }
                                mp.setOnCompletionListener {
                                    startFadeOut()
                                }
                                mp.setOnErrorListener { _, _, _ ->
                                    firstFrameRendered = false
                                    true
                                }
                                mp.prepareAsync()
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(
                            surfaceTexture: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            val mp = mediaPlayerHolder[0] ?: return
                            if (mp.videoWidth > 0 && mp.videoHeight > 0) {
                                applyFitCenterTransform(
                                    textureView = this@apply,
                                    viewWidth = width,
                                    viewHeight = height,
                                    videoWidth = mp.videoWidth,
                                    videoHeight = mp.videoHeight
                                )
                            }
                        }

                        override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                            runCatching {
                                mediaPlayerHolder[0]?.let { mp ->
                                    if (mp.isPlaying) mp.stop()
                                    mp.release()
                                }
                                mediaPlayerHolder[0] = null
                            }
                            return true
                        }

                        override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) {
                            if (!firstFrameRendered) {
                                firstFrameRendered = true
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Fallback static logo on white background visible only until first video frame renders
        AnimatedVisibility(
            visible = !firstFrameRendered,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(250)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_bytemind_full),
                    contentDescription = "Logo ByteMind",
                    modifier = Modifier.size(156.dp)
                )
            }
        }

        // Bottom loading bar
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 36.dp, vertical = 24.dp)
        ) {
            Text(
                text = "Memuat ByteMind...",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                color = BrandBlue,
                trackColor = BrandBlue.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

private fun applyFitCenterTransform(
    textureView: TextureView,
    viewWidth: Int,
    viewHeight: Int,
    videoWidth: Int,
    videoHeight: Int
) {
    if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return

    val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()

    val scaleX: Float
    val scaleY: Float
    if (videoRatio > viewRatio) {
        scaleX = 1f
        scaleY = viewRatio / videoRatio
    } else {
        scaleX = videoRatio / viewRatio
        scaleY = 1f
    }

    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    textureView.setTransform(matrix)
}

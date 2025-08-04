@file:Suppress("DEPRECATION")

package com.sentuh.dsv2.presenter.ui.component.item.content

import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.FileDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SimpleExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import java.io.File

/**
 * @author riezky maisyar
 */

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    modifier: Modifier = Modifier,
    videoFile: File?,
    playerView: (Player) -> Unit,
    duration: (Long) -> Unit
) {
    val context = LocalContext.current
    val lifeCycleOwner = LocalLifecycleOwner.current

    val exoplayer = remember {
        SimpleExoPlayer.Builder(context).build()
    }

    DisposableEffect(key1 = lifeCycleOwner) {
        val mediaItem = MediaItem.fromUri(Uri.fromFile(videoFile))
        val mediaSource = ProgressiveMediaSource.Factory(FileDataSource.Factory())
            .createMediaSource(mediaItem)

        exoplayer.setMediaSource(mediaSource)
        exoplayer.repeatMode = ExoPlayer.REPEAT_MODE_ALL
        exoplayer.videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
        exoplayer.prepare()

        val observer = LifecycleEventObserver { _, event ->
            when(event) {
                Lifecycle.Event.ON_PAUSE -> {
//                    exoplayer.pause()
                    exoplayer.playWhenReady = false
                    exoplayer.stop()
                    exoplayer.clearMediaItems()
                    exoplayer.release()
                }
                Lifecycle.Event.ON_STOP -> {
                    exoplayer.playWhenReady = false
                    exoplayer.stop()
                    exoplayer.clearMediaItems()
                    exoplayer.release()
                }
                else -> Unit
            }
        }

        lifeCycleOwner.lifecycle.addObserver(observer)

        onDispose {
            exoplayer.stop()
            exoplayer.release()
            lifeCycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(key1 = exoplayer, key2 = videoFile?.name) {
        exoplayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    val duration = exoplayer.duration
                    if (duration != C.TIME_UNSET) {
                        duration(duration)
                    }
                }
            }
        })
    }

    AndroidView(
        factory = {
            PlayerView(context).apply {
                player = exoplayer
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
//                useController = false
                playerView(exoplayer)
            }

        },
        modifier = modifier
    )
}
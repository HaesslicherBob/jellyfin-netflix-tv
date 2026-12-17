package com.haesslicherbob.jellyfinnetflixtv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.haesslicherbob.jellyfinnetflixtv.ui.NetflixBackground
import com.haesslicherbob.jellyfinnetflixtv.ui.NetflixTheme

class PlayerActivity : ComponentActivity() {
    companion object {
        const val EXTRA_STREAM_URL = "stream_url"
        const val EXTRA_NAME = "name"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = intent.getStringExtra(EXTRA_STREAM_URL).orEmpty()
        setContent {
            NetflixTheme {
                Player(url)
            }
        }
    }
}

@Composable
fun Player(url: String) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }
    Box(Modifier.fillMaxSize().background(NetflixBackground), Alignment.Center) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply { player = exoPlayer }
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

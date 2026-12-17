package com.haesslicherbob.jellyfinnetflixtv

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.haesslicherbob.jellyfinnetflixtv.data.ApiClient
import com.haesslicherbob.jellyfinnetflixtv.data.User
import com.haesslicherbob.jellyfinnetflixtv.ui.HomeScreen
import com.haesslicherbob.jellyfinnetflixtv.ui.NetflixTheme
import com.haesslicherbob.jellyfinnetflixtv.ui.ProfileScreen

const val SERVER_URL = "http://192.168.1.110:8090"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NetflixTheme {
                App()
            }
        }
    }
}

@Composable
fun App() {
    val api = remember { ApiClient(SERVER_URL) }
    var users by remember { mutableStateOf<List<User>?>(null) }
    var selected by remember { mutableStateOf<User?>(null) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        runCatching { api.users() }.onSuccess { users = it }
    }

    val current = selected
    if (current == null) {
        ProfileScreen(users = users, onSelect = { selected = it })
    } else {
        HomeScreen(
            api = api,
            user = current,
            onChangeProfile = { selected = null },
            onPlay = { playInfo ->
                context.startActivity(
                    Intent(context, PlayerActivity::class.java).apply {
                        putExtra(PlayerActivity.EXTRA_STREAM_URL, playInfo.streamUrl)
                        putExtra(PlayerActivity.EXTRA_NAME, playInfo.name)
                    },
                )
            },
        )
    }
}

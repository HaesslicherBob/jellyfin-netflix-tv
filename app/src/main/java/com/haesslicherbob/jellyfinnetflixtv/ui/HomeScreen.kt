package com.haesslicherbob.jellyfinnetflixtv.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.haesslicherbob.jellyfinnetflixtv.data.ApiClient
import com.haesslicherbob.jellyfinnetflixtv.data.Item
import com.haesslicherbob.jellyfinnetflixtv.data.PlayInfo
import com.haesslicherbob.jellyfinnetflixtv.data.Row
import com.haesslicherbob.jellyfinnetflixtv.data.User
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    api: ApiClient,
    user: User,
    onChangeProfile: () -> Unit,
    onPlay: (PlayInfo) -> Unit,
) {
    var rows by remember { mutableStateOf<List<Row>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableStateOf(0) }

    LaunchedEffect(user.id, reloadKey) {
        rows = null
        error = null
        runCatching { api.rows(user.id) }
            .onSuccess { rows = it }
            .onFailure { error = it.message }
    }

    Box(Modifier.fillMaxSize().background(NetflixBackground)) {
        when {
            error != null -> ErrorBox(error!!) { reloadKey++ }
            rows == null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("Lädt…", color = NetflixMuted, fontSize = 18.sp)
            }
            else -> HomeContent(rows!!, user, onChangeProfile, api, onPlay)
        }
    }
}

@Composable
private fun HomeContent(
    rows: List<Row>,
    user: User,
    onChangeProfile: () -> Unit,
    api: ApiClient,
    onPlay: (PlayInfo) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val hero = rows.asSequence().flatMap { it.items.asSequence() }.firstOrNull { it.backdropUrl != null }
        ?: rows.asSequence().flatMap { it.items.asSequence() }.firstOrNull()

    Column(Modifier.fillMaxSize()) {
        TopBar(user, onChangeProfile)
        LazyColumn(Modifier.fillMaxSize()) {
            if (hero != null) {
                item {
                    HeroBanner(hero, onPlayClick = {
                        scope.launch {
                            runCatching { api.play(hero.id, user.id) }
                                .onSuccess { onPlay(it) }
                        }
                    })
                }
            }
            items(rows) { row ->
                if (row.items.isNotEmpty()) {
                    RowSection(row, onItemClick = { item ->
                        scope.launch {
                            runCatching { api.play(item.id, user.id) }
                                .onSuccess { onPlay(it) }
                        }
                    })
                }
            }
        }
    }
}

@Composable
private fun TopBar(user: User, onChangeProfile: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color(0xCC141414))
            .padding(horizontal = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            "JELLYFIN-NETFLIX",
            color = NetflixRed,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(user.name, color = NetflixText, fontSize = 16.sp)
            Spacer(Modifier.width(16.dp))
            Text(
                "Profil wechseln",
                color = NetflixMuted,
                fontSize = 14.sp,
                modifier = Modifier
                    .focusable()
                    .clickable { onChangeProfile() }
                    .padding(8.dp),
            )
        }
    }
}

@Composable
private fun HeroBanner(item: Item, onPlayClick: () -> Unit) {
    var playFocused by remember { mutableStateOf(false) }
    Box(
        Modifier
            .fillMaxWidth()
            .height(420.dp)
            .clip(RoundedCornerShape(0.dp)),
    ) {
        if (item.backdropUrl != null) {
            AsyncImage(
                model = item.backdropUrl,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(Modifier.fillMaxSize().background(NetflixCard))
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f to NetflixBackground,
                    )
                ),
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 48.dp, vertical = 40.dp),
        ) {
            Text(
                item.name,
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
            )
            if (item.year != null) {
                Text("${item.year}", color = NetflixMuted, fontSize = 18.sp)
            }
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(NetflixRed)
                    .border(
                        width = if (playFocused) 3.dp else 0.dp,
                        color = Color.White,
                        shape = RoundedCornerShape(6.dp),
                    )
                    .focusable()
                    .onFocusChanged { playFocused = it.isFocused }
                    .clickable { onPlayClick() }
                    .padding(horizontal = 28.dp, vertical = 14.dp),
            ) {
                Text("▶  Abspielen", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RowSection(row: Row, onItemClick: (Item) -> Unit) {
    Column(Modifier.padding(vertical = 12.dp)) {
        Text(
            row.title,
            color = NetflixText,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 4.dp),
        )
        LazyRow(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(row.items, key = { it.id }) { item ->
                FocusablePoster(item, onItemClick)
            }
        }
    }
}

@Composable
private fun FocusablePoster(item: Item, onItemClick: (Item) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.12f else 1f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(150.dp),
    ) {
        Box(
            Modifier
                .width(150.dp)
                .height(225.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .border(
                    width = if (focused) 3.dp else 0.dp,
                    color = Color.White,
                    shape = RoundedCornerShape(8.dp),
                )
                .clip(RoundedCornerShape(8.dp))
                .background(NetflixCard)
                .focusable()
                .onFocusChanged { focused = it.isFocused }
                .clickable { onItemClick(item) },
        ) {
            if (item.imageUrl != null) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    item.name,
                    color = NetflixText,
                    fontSize = 14.sp,
                    modifier = Modifier.align(Alignment.Center).padding(8.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            item.name,
            color = if (focused) Color.White else NetflixMuted,
            fontSize = 13.sp,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun ErrorBox(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Fehler beim Laden", color = NetflixRed, fontSize = 20.sp)
            Text(message, color = NetflixMuted, fontSize = 14.sp)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry) { Text("Erneut versuchen") }
        }
    }
}

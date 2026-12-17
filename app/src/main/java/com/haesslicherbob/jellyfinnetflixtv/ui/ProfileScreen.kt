package com.haesslicherbob.jellyfinnetflixtv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haesslicherbob.jellyfinnetflixtv.data.User

private val AvatarColors = listOf(
    Color(0xFFE50914), Color(0xFF1E90FF), Color(0xFF32CD32),
    Color(0xFFFFA500), Color(0xFF9B59B6), Color(0xFF00BCD4),
)

@Composable
fun ProfileScreen(users: List<User>?, onSelect: (User) -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(NetflixBackground),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Wer schaut gerade?",
                color = NetflixText,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(48.dp))
            if (users == null) {
                Text(text = "Lädt…", color = NetflixMuted, fontSize = 18.sp)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    users.forEachIndexed { i, u ->
                        ProfileAvatar(u, AvatarColors[i % AvatarColors.size], onSelect)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatar(user: User, color: Color, onSelect: (User) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .border(if (focused) 4.dp else 0.dp, Color.White, CircleShape)
                .clip(CircleShape)
                .background(color)
                .focusable()
                .onFocusChanged { focused = it.isFocused }
                .clickable { onSelect(user) },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = user.name.take(1).uppercase(),
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = user.name,
            color = if (focused) Color.White else NetflixText,
            fontSize = 17.sp,
        )
    }
}

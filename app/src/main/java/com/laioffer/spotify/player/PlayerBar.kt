package com.laioffer.spotify.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.laioffer.spotify.R
import com.laioffer.spotify.ui.theme.TransparentBlack

// 全局播放器组件：固定在 MainActivity 底部，显示当前播放状态

// 这是播放器的入口 UI。
@Composable
fun PlayerBar(viewModel: PlayerViewModel) {
    // 订阅播放器状态：当状态变化时自动重新渲染
    val uiState by viewModel.uiState.collectAsState()
    // 控制播放器显示：只有当有歌曲加载时才显示播放器
    val isVisible = uiState.album != null && uiState.song != null

    // 使用动画显示/隐藏播放器，提供流畅的用户体验
    AnimatedVisibility(isVisible) {
        PlayerBarContent(uiState = uiState,
            togglePlay = {
                // 播放/暂停切换：调用全局播放器控制方法
                if (uiState.isPlaying) {
                    viewModel.pause()
                } else {
                    viewModel.play()
                }
            },
            seekTo = {
                // 进度跳转：用户拖拽进度条时调用
                viewModel.seekTo(it)
            }
        )
    }
}

@Composable
private fun PlayerBarContent(
    uiState: PlayerUiState,
    togglePlay: () -> Unit,
    seekTo: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(TransparentBlack)
    ) {
        Row(
            modifier = Modifier.padding(
                start = 16.dp,
                end = 16.dp, top = 8.dp, bottom = 8.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = uiState.album?.cover,
                contentDescription = null,
                modifier = Modifier
                    .width(60.dp)
                    .aspectRatio(1.0f)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.FillBounds
            )

            Column(modifier = Modifier.weight(1.0f)) {
                Text(
                    text = uiState.song?.name ?: "",
                    style = MaterialTheme.typography.body2,
                    color = Color.White,
                )
                Text(
                    text = uiState.song?.lyric ?: "",
                    style = MaterialTheme.typography.caption,
                    color = Color.White,
                )
            }

            Icon(
                modifier = Modifier
                    .size(40.dp)
                    .clickable {
                        togglePlay()
                    },
                painter = painterResource(
                    id = if (uiState.isPlaying) {
                        R.drawable.ic_pause_24
                    } else {
                        R.drawable.ic_play_arrow_24
                    }
                ),
                tint = Color.White,
                contentDescription = ""
            )
        }

        SeekBar(
            uiState.currentMs.toFloat(),
            uiState.durationMs.toFloat()
        ) {
            seekTo(it)
        }
    }
}

@Composable
private fun SeekBar(currentMs: Float, durationValue: Float, seekTo: (Long) -> Unit) {
    var seekBarPosition by remember { mutableStateOf(0f) }
    var seeking by remember { mutableStateOf(false) }
    if (!seeking) {
        seekBarPosition = currentMs
    }
    Slider(
        modifier = Modifier.height(24.dp),
        value = seekBarPosition,
        valueRange = 0f..durationValue,
        onValueChange = {
            seeking = true
            seekBarPosition = it

        },
        onValueChangeFinished = {
            seekTo(seekBarPosition.toLong())
            seeking = false
        },
        colors = SliderDefaults.colors(
            thumbColor = Color.Transparent,
            inactiveTrackColor = Color.LightGray,
            activeTrackColor = Color.Green
        )
    )
}
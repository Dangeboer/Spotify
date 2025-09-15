package com.laioffer.spotify.player

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.laioffer.spotify.datamodel.Album
import com.laioffer.spotify.datamodel.Song
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val exoPlayer: ExoPlayer // 注入全局单例的 ExoPlayer 实例
) : ViewModel(), Player.Listener  {
    // 播放状态管理：使用 StateFlow 实现响应式状态管理
    // 所有 UI 组件都可以订阅这个状态来获取最新的播放信息
    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        // 把 PlayerViewModel 注册成监听器，监听播放状态变化。this 就是 PlayerViewModel
        // 通过 player.addListener(this)，它告诉 ExoPlayer：“有事请通知我”。
        exoPlayer.addListener(this)
        
        // 启动协程定时更新播放进度
        // 这是全局播放状态管理的核心：实时同步播放进度到 UI
        viewModelScope.launch {
            flow {
                while (true) {
                    if (exoPlayer.isPlaying) {
                        // 每秒发射当前播放位置和总时长
                        emit(exoPlayer.currentPosition to exoPlayer.duration)
                    }
                    delay(1000) // 每秒更新一次，类似音乐软件一秒进度条就走一下
                }
            }.collect {
                // 更新 UI 状态，触发所有订阅的 UI 组件重新渲染
                _uiState.value = uiState.value.copy(currentMs = it.first, durationMs = it.second)
                Log.d("SpotifyPlayer", "CurrentMs: ${it.first}, DurationMs: ${it.second}")
            }
        }
    }

    // 加载新歌曲：从任何页面调用此方法加载并准备播放新歌曲
    fun load(song: Song, album: Album) {
        // 立即更新 UI 状态，显示新歌曲信息
        _uiState.value = PlayerUiState(album = album, song = song, isPlaying = false)
        val mediaItem = MediaItem.Builder().setUri(song.src).build()
        exoPlayer.setMediaItem(mediaItem) // 设置新的媒体项
        exoPlayer.prepare() // 准备播放（但不自动开始）
    }

    // 播放控制：全局播放/暂停操作
    fun play() {
        exoPlayer.play() // 调用 ExoPlayer 的播放方法
    }

    fun pause() {
        exoPlayer.pause() // 调用 ExoPlayer 的暂停方法
    }

    // ViewModel 清理：移除监听器避免内存泄漏
    override fun onCleared() {
        exoPlayer.removeListener(this)
        super.onCleared()
    }

    // 这是重写的 Player.Listener 接口的方法
    // ExoPlayer 状态监听：当播放状态改变时自动调用
    // 这是全局状态同步的关键：ExoPlayer 状态变化会自动更新到 UI
    override fun onIsPlayingChanged(isPlaying: Boolean) {
        super.onIsPlayingChanged(isPlaying)
        Log.d("SpotifyPlayer", isPlaying.toString())
        // 更新 UI 状态，所有订阅的 UI 组件会自动重新渲染
        _uiState.value = _uiState.value.copy(
            isPlaying = isPlaying
        )
    }

    // 这是重写的 Player.Listener 接口的方法
    // 播放错误处理
    override fun onPlayerError(error: PlaybackException) {
        super.onPlayerError(error)
        Log.d("spotify", error.toString())
    }

    // 进度跳转：用户拖拽进度条时调用
    fun seekTo(positionMs: Long) {
        // 立即更新 UI 状态，提供即时反馈
        _uiState.value = uiState.value.copy(
            currentMs = positionMs
        )
        exoPlayer.seekTo(positionMs) // 实际跳转到指定位置
    }

}

// 播放器 UI 状态数据类：封装所有播放相关的状态信息
// 这个状态会在整个应用中共享，确保所有 UI 组件显示一致的播放信息
data class PlayerUiState(
    val album: Album? = null,        // 当前播放的专辑信息
    val song: Song? = null,          // 当前播放的歌曲信息
    val isPlaying: Boolean = false,  // 播放状态：true=播放中，false=暂停
    val currentMs: Long = 0,         // 当前播放位置（毫秒）
    val durationMs: Long = 0,        // 歌曲总时长（毫秒）
)

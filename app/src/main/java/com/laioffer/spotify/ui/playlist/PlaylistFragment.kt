package com.laioffer.spotify.ui.playlist

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.laioffer.spotify.player.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PlaylistFragment : Fragment() {
    private val navArgs by navArgs<PlaylistFragmentArgs>()
    private val viewModel: PlaylistViewModel by viewModels() // 专门管理播放列表，获取专辑的歌曲数据

    // 全局播放器共享：使用 activityViewModels() 获取与 MainActivity 相同的 PlayerViewModel 实例
    // 这样确保播放状态在整个 Activity 范围内保持一致，实现真正的全局播放
    private val playerViewModel: PlayerViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        return ComposeView(requireContext()).apply {
            setContent {
                MaterialTheme(colors = darkColors()) {
                    PlaylistScreen(
                        playlistViewModel = viewModel,
                        playerViewModel = playerViewModel
                    )
                }
            }
        }
    }

    // 在 onCreateView 之后执行
    // 获取导航参数：navArgs.album - 从上一个页面传递过来的专辑信息
    // 发起数据请求：viewModel.fetchPlaylist(navArgs.album) - 告诉 ViewModel 去获取这个专辑的歌曲列表
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("PlaylistFragment", navArgs.album.toString())
        viewModel.fetchPlaylist(navArgs.album)
    }
    // PlaylistFragment：需要外部参数（album），需要 onViewCreated 来初始化
    // FavoriteFragment：数据自动加载，不需要 onViewCreated
}
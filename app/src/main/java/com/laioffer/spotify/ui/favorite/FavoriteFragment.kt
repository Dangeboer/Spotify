package com.laioffer.spotify.ui.favorite

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint // Hilt 的注解，表示这个 Fragment 里可以注入依赖（比如拿到用 Hilt 管理的 ViewModel）。
class FavoriteFragment : Fragment() { // Kotlin 的类定义，: 表示继承自 Fragment。
    private val viewModel: FavoriteViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        return ComposeView(requireContext()).apply {
            setContent {
                MaterialTheme(colors = darkColors()) {
                    // 这里能直接用 FavoriteScreen 是因为在同一个包里，是 FavoriteScreen 类里的第一个函数
                    // 这里的 onTap 也是一个函数，回调函数，lambda
                    FavoriteScreen(viewModel, onTap = {
                        val direction =
                            FavoriteFragmentDirections.actionFavoriteFragmentToPlaylistFragment(it)
                        findNavController().navigate(direction)
                    })
                }
            }
        }

    }
}

// 关于 FavoriteFragmentDirections.actionFavoriteFragmentToPlaylistFragment(it)：
// 1. 在 nav_graph.xml 导航图中定义了 action
// 2. Safe Args 会根据导航图（navigation graph）自动生成 Directions 类
//    类名格式：[FragmentName]Directions
//    方法名格式：action[FromFragment]To[ToFragment]


// 正确的执行顺序（时间顺序）
// 1. FavoriteFragment 启动
// ↓
// 2. FavoriteFragment 创建 onTap 函数
// ↓
// 3. FavoriteFragment 调用 FavoriteScreen，传入 onTap
// ↓
// 4. FavoriteScreen 接收 onTap，传递给 FavoriteScreenContent
// ↓
// 5. FavoriteScreenContent 接收 onTap，传递给 FavoriteAlbumRow
// ↓
// 6. FavoriteAlbumRow 设置点击监听器
// ↓
// 7. 用户点击专辑
// ↓
// 8. FavoriteAlbumRow 调用 onTap(album)  ← 这里开始回调
// ↓
// 9. FavoriteFragment 的 onTap 函数被执行  ← 最后执行
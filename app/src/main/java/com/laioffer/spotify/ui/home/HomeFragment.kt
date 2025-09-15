package com.laioffer.spotify.ui.home

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import com.laioffer.spotify.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint // 表示 HomeFragment 需要依赖注入
class HomeFragment : Fragment() {
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        return ComposeView(requireContext()).apply {
            setContent {
                MaterialTheme(colors = darkColors())
                {
                    HomeScreen(viewModel, onTap = {
                        Log.d("HomeFragment", "We tapped ${it.name}")
                        val direction = HomeFragmentDirections.actionHomeFragmentToPlaylistFragment(it)
                        findNavController().navigate(directions = direction) // 让 Fragment 跳转到 PlaylistFragment
                    })
                }
            }
        }
    }

    // 在 onCreateView 之后执行
    // 如果 ViewModel 里数据还没加载完，就调用 fetchHomeScreen() 去加载数据
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (viewModel.uiState.value.isLoading) { // isLoading 为 true 就说明是初始状态
            viewModel.fetchHomeScreen()
        }
    }
    // 情况1：首次进入 HomeFragment
    // uiState.isLoading = true → 需要加载数据
    //
    // 情况2：从其他页面返回 HomeFragment
    // uiState.isLoading = false → 数据已存在，不需要重新加载
}


package com.laioffer.spotify.ui.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laioffer.spotify.datamodel.Album
import com.laioffer.spotify.repository.FavoriteAlbumRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val favoriteAlbumRepository: FavoriteAlbumRepository
) : ViewModel() {

    // MutableStateFlow：可变的响应式数据流，可以读写
    // FavoriteUiState(emptyList())：创建初始状态，空列表
    // _uiState：私有变量，下划线表示内部使用
    private val _uiState = MutableStateFlow(FavoriteUiState(emptyList()))

    // uiState：公开的只读属性，外部只能读取不能修改
    // StateFlow：不可变的数据流，只能读取，不能写
    // 这里的冒号后面是类型，表示 _uiState 的类型，_uiState不需要的原因是通过返回值能够直接判断出来，但这里做了个类型转换
    val uiState: StateFlow<FavoriteUiState> = _uiState

    // _uiState 是 MutableStateFlow，可以读写
    // uiState 是 StateFlow，只能读取
    // 但它们的数据内容完全一致

    // 1. 类创建时，init 块执行
    init {
        // 2. 启动协程
        viewModelScope.launch {
            // 3. 订阅数据库变化
            favoriteAlbumRepository.fetchFavoriteAlbums().collect { albums ->
                // 4. 每当数据库变化，更新UI状态
                _uiState.value = FavoriteUiState(albums)
            }
        }
    }

}

data class FavoriteUiState(
    val albums: List<Album>
)

// 具体过程：
// 用户收藏/取消收藏专辑
// 数据库更新
// fetchFavoriteAlbums() 返回新的数据流
// collect 接收到新数据
// _uiState.value 更新
// UI 自动重新渲染

// 1. Room 数据库 (Album 表)
// ↓
// 2. FavoriteAlbumRepository.fetchFavoriteAlbums()
// ↓
// 3. FavoriteViewModel.init() 订阅数据流
// ↓
// 4. FavoriteViewModel.uiState (StateFlow)
// ↓
// 5. FavoriteScreen 通过 collectAsState() 获取数据
// ↓
// 6. FavoriteScreenContent 接收 albums 列表
// ↓
// 7. LazyColumn.items(albums) 遍历渲染
// ↓
// 8. FavoriteAlbumRow 显示每个专辑
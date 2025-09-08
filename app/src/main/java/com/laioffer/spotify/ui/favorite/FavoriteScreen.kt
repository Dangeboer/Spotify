package com.laioffer.spotify.ui.favorite

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.laioffer.spotify.R
import com.laioffer.spotify.datamodel.Album

@Composable
fun FavoriteScreen(viewModel: FavoriteViewModel, onTap: (Album) -> Unit) {
    val uiState by viewModel.uiState.collectAsState() // 这里从 FavoriteViewModel 获取专辑的数据，by的意思就是等于 uiState = viewModel.uiState.collectAsState()
    FavoriteScreenContent(uiState.albums, onTap) // 这里就传给 FavoriteFragment
}


@Composable
private fun FavoriteScreenContent(albums: List<Album>, onTap: (Album) -> Unit) {
    LazyColumn(modifier = Modifier.padding(16.dp)) {
        item {
            Text(
                stringResource(id = R.string.menu_favorite),
                style = MaterialTheme.typography.h4,
                color = Color.White
            )
        }
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        items(albums) { album ->
            FavoriteAlbumRow(
                album = album,
                onTap = onTap // 继续往上传，传到 FavoriteScreen
            )
        }

    }
}

@Composable
private fun FavoriteAlbumRow(album: Album, onTap: (Album) -> Unit) {
    Row(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .clickable {
                onTap(album) // 这是用户真正点击的地方，点了之后往上传，先传到 FavoriteScreenContent
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = album.cover,
            contentDescription = null,
            modifier = Modifier
                .width(60.dp)
                .aspectRatio(1.0f)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.FillBounds
        )
        Column(
            modifier = Modifier
                .weight(1.0f)
                .padding(start = 8.dp)
        ) {
            Text(
                text = album.name,
                style = MaterialTheme.typography.body2,
                color = Color.White,
            )

            Text(
                text = stringResource(id = R.string.album_info, album.artists, album.year),
                style = MaterialTheme.typography.caption,
                color = Color.Gray,
            )
        }
    }
}

// () 圆括号：配置组件的属性和行为
//  必需参数（如 text、model）
//  可选参数（如 modifier、color、style）
//  回调函数参数（如 onTap、onClick）
// {} 花括号：定义组件的内容和子组件
//  容器组件的子组件
//  回调函数的实现代码
//  列表项的内容

// 就这些组件叫做 Jetpack Compose
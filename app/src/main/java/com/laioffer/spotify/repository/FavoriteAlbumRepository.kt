package com.laioffer.spotify.repository

import com.laioffer.spotify.database.DatabaseDao
import com.laioffer.spotify.datamodel.Album
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FavoriteAlbumRepository @Inject constructor(private val databaseDao: DatabaseDao) {

    fun isFavoriteAlbum(id: Int): Flow<Boolean> =
        databaseDao.isFavoriteAlbum(id).flowOn(Dispatchers.IO)
    // flowOn：指定 Flow 中的某个操作在哪个线程或调度器上执行，
    // 通常用于指定耗时操作应在后台线程（如 Dispatchers.IO）上执行，以避免主线程阻塞。

    // 为什么这个和第四个不需要设置为suspend挂起函数？
//    Flow 是冷流（cold stream），它本身不会立即执行数据库查询。
//    数据库查询会在 收集（collect）Flow 时才发生，而且我们用 flowOn(Dispatchers.IO) 指定了查询在 IO 线程。
//    因为函数只是返回一个 Flow 对象，并没有“立即挂起等待结果”，所以 不需要 suspend。

    suspend fun favoriteAlbum(album: Album) = withContext(Dispatchers.IO) {
        databaseDao.favoriteAlbum(album)
    }

    // 这些方法都在后台线程（Dispatchers.IO）上执行，以避免阻塞主线程，保证应用的流畅性
    suspend fun unFavoriteAlbum(album: Album) = withContext(Dispatchers.IO) {
        databaseDao.unFavoriteAlbum(album)
    }

    fun fetchFavoriteAlbums(): Flow<List<Album>> =
        databaseDao.fetchFavoriteAlbums().flowOn(Dispatchers.IO)
}
package com.laioffer.spotify.database

import androidx.room.*
import com.laioffer.spotify.datamodel.Album
import kotlinx.coroutines.flow.Flow

@Dao // 标记数据访问对象（DAO），定义与数据库交互的方法
interface DatabaseDao {
    // 将一个 Album 对象插入到数据库中。如果该条数据已存在，它将替换掉原有的记录
    @Insert(onConflict = OnConflictStrategy.REPLACE) // 数据库操作
    fun favoriteAlbum(album: Album)

    // 根据传入的 id，检查数据库中是否已存在该专辑的记录，返回一个 Flow，
    // 这意味着这个方法是异步的，会返回一个数据流，适用于观察数据变化。
    @Query("SELECT EXISTS(SELECT * FROM Album WHERE id = :id)") // 定义 SQL 查询
    fun isFavoriteAlbum(id : Int) : Flow<Boolean>

    @Delete // 删除指定的 Album 对象
    fun unFavoriteAlbum(album: Album)

    // 获取所有收藏的专辑，返回一个 Flow<List>，也是异步操作，返回专辑列表的变化
    @Query("select * from Album") // 定义 SQL 查询
    fun fetchFavoriteAlbums(): Flow<List<Album>>
}


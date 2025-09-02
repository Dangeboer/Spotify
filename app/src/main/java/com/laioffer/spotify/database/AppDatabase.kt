package com.laioffer.spotify.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.laioffer.spotify.datamodel.Album

// 告诉 Room 这个数据库包含哪些实体类。这里的实体类是 Album，表示数据库中将有一张与 Album 数据模型对应的表
@Database(entities = [Album::class], version = 1)
abstract class AppDatabase: RoomDatabase() { // 继承Room
    abstract fun databaseDao(): DatabaseDao
}

// 这段代码定义了一个 Room 数据库类，名为 AppDatabase，
// 它使用了 Room 数据库库来存储和管理应用的数据
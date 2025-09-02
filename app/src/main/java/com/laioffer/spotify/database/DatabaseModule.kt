package com.laioffer.spotify.database

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module // 标记 Hilt 模块，用于提供依赖
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides // 提供一个 依赖实例（通常用于 @Module）
    @Singleton // 单例模式，在整个应用生命周期内只创建一次
    fun provideDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "spotify_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideDatabaseDao(database: AppDatabase): DatabaseDao {
        return database.databaseDao()
    }
}

// Hilt 是一个帮助我们自动管理和提供依赖的工具。
// 在这个模块里，我们告诉 Hilt 如何创建 AppDatabase 和 DatabaseDao，并且它会确保整个应用中只有一个数据库实例。
// provideDatabase: 这个方法告诉 Hilt 如何创建 AppDatabase（数据库）。它会确保在整个应用中只有一个数据库实例。
// provideDatabaseDao: 这个方法告诉 Hilt 如何创建 DatabaseDao，让我们可以用它来操作数据库。
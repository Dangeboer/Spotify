package com.laioffer.spotify.network

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module // @Module 表明这个类是一个 Hilt 模块，用于提供依赖项。
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // 10.0.2.2 是Android模拟器中的一个特殊IP地址，它指向运行模拟器的宿主机（也就是你的电脑）。规定死的
    
    // 你的电脑 (宿主机)
    // ├── 后端服务器运行在 localhost:8080
    // └── Android模拟器
    //      └── 应用通过 10.0.2.2:8080 访问后端
    private const val BASE_URL = "http://10.0.2.2:8080/"

    @Provides // @Provides 表示这是一个提供依赖的函数。
    @Singleton // @Singleton 确保这个 Retrofit 实例是单例的，整个应用中只有一个实例
    fun provideRetrofit(): Retrofit { // 提供 Retrofit 实例：通过 provideRetrofit() 方法，构建一个 Retrofit 实例
        return Retrofit.Builder()
            .baseUrl(BASE_URL) // 这里是你的后端服务器地址
            .addConverterFactory(GsonConverterFactory.create()) // 使用 Gson 转换器来解析 JSON
            .client(OkHttpClient()) // 使用 OkHttp 客户端处理请求
            .build() // 构建 Retrofit 实例
    }

    @Provides
    @Singleton // 通过 provideApi() 方法，提供 NetworkApi 的实例，网络请求通过它来实现
    fun provideApi(retrofit: Retrofit): NetworkApi {
        return retrofit.create(NetworkApi::class.java)
    }
}


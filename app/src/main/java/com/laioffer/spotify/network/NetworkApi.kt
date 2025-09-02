package com.laioffer.spotify.network

import com.laioffer.spotify.datamodel.Playlist
import com.laioffer.spotify.datamodel.Section
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

// 这是一个 Kotlin 接口（interface），用于 Retrofit 网络请求，定义了如何与服务器 API 交互
interface NetworkApi {
    @GET("feed") // 通过 注解（@GET） 指定 请求方法和路径，Retrofit 会自动生成实现代码，执行网络请求
    fun getHomeFeed(): Call<List<Section>>

    @GET("playlist/{id}")
    fun getPlaylist(@Path("id") id: Int): Call<Playlist>

}

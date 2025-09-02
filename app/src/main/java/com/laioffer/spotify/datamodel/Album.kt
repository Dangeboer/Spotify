package com.laioffer.spotify.datamodel

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable

@Entity // 表示 Album 是 Room 数据库的一个表
data class Album(
    @PrimaryKey
    val id: Int,
    @SerializedName("album") // @SerializedName("album")：告诉 Gson 在 JSON 解析时，把 "album" 字段映射到 name 变量。
    val name: String,
    val year: String,
    val cover: String,
    val artists: String,
    val description: String
): Serializable { // 让 Album 类实现 Serializable
    companion object {
        fun empty(): Album {
            return Album(
                id = -1,
                "",
                "",
                "",
                "",
                "",
            )
        }
    }
}


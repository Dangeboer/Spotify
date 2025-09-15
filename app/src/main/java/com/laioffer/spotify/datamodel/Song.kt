package com.laioffer.spotify.datamodel

data class Song(
    val name: String,
    val lyric: String,
    val src: String, // src字段存储的是音频文件的URL地址，后端Json里存的："http://10.0.2.2:8080/songs/(G)I-DLE_Nxde.mp3",
    val length: String
)
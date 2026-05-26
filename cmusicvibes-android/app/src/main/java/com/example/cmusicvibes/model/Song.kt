package com.example.cmusicvibes.model

data class Song(
    val videoId: String,
    val title: String,
    val artist: String,
    val album: String? = null,
    val thumbnail: String? = null,
    val duration: Int? = null,
    val streamUrl: String? = null,
    val lyrics: String? = null
)

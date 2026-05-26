package com.example.cmusicvibes.network.dto

import com.example.cmusicvibes.model.Song

data class SearchResponse(
    val results: List<Song>
)

data class StreamResponse(
    val url: String,
    val format: String
)

data class LyricsResponse(
    val lyrics: String,
    val source: String
)

data class SongMetadataResponse(
    val videoId: String,
    val title: String,
    val artist: String,
    val album: String? = null,
    val thumbnail: String? = null,
    val duration: String? = null
)

data class HomeSection(
    val title: String,
    val items: List<Song>
)

data class HomeResponse(
    val sections: List<HomeSection>
)

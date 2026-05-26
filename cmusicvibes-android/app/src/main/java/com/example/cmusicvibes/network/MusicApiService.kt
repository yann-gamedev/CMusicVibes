package com.example.cmusicvibes.network

import com.example.cmusicvibes.network.dto.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MusicApiService {
    @GET("api/search")
    suspend fun searchSongs(@Query("q") query: String): SearchResponse

    @GET("api/home")
    suspend fun getHome(): HomeResponse

    @GET("api/song/{videoId}")
    suspend fun getSongMetadata(@Path("videoId") videoId: String): SongMetadataResponse

    @GET("api/stream/{videoId}")
    suspend fun getAudioStream(@Path("videoId") videoId: String): StreamResponse

    @GET("api/lyrics/{videoId}")
    suspend fun getLyrics(@Path("videoId") videoId: String): LyricsResponse

    @GET("health")
    suspend fun healthCheck(): HealthResponse
}

data class HealthResponse(
    val status: String
)

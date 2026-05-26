package com.example.cmusicvibes.repository

import com.example.cmusicvibes.model.Song
import com.example.cmusicvibes.network.MusicApiService
import com.example.cmusicvibes.network.dto.HomeSection
import com.example.cmusicvibes.network.dto.SongMetadataResponse
import javax.inject.Inject

interface MusicRepository {
    suspend fun searchSongs(query: String): Result<List<Song>>
    suspend fun getTrendingSongs(): Result<List<HomeSection>>
    suspend fun getSongMetadata(videoId: String): Result<SongMetadataResponse>
    suspend fun getAudioStream(videoId: String): Result<String>
    suspend fun getLyrics(videoId: String): Result<String?>
}

class MusicRepositoryImpl @Inject constructor(
    private val apiService: MusicApiService
) : MusicRepository {

    override suspend fun searchSongs(query: String): Result<List<Song>> {
        return try {
            val response = apiService.searchSongs(query)
            Result.success(response.results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTrendingSongs(): Result<List<HomeSection>> {
        return try {
            val response = apiService.getHome()
            Result.success(response.sections)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSongMetadata(videoId: String): Result<SongMetadataResponse> {
        return try {
            val response = apiService.getSongMetadata(videoId)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAudioStream(videoId: String): Result<String> {
        return try {
            val response = apiService.getAudioStream(videoId)
            Result.success(response.url)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLyrics(videoId: String): Result<String?> {
        return try {
            val response = apiService.getLyrics(videoId)
            Result.success(response.lyrics)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

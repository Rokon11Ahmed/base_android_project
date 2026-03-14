package com.interview.baseapp.data.remote.api

import com.interview.baseapp.data.remote.dto.ItemDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * API service that defines all network calls.
 * TODO: Update endpoints to match your interview task API.
 */
interface ApiService {
    suspend fun getItems(): List<ItemDto>
    suspend fun getItemById(id: Int): ItemDto
    suspend fun getItemsByPage(page: Int, limit: Int = 20): List<ItemDto>
}

@Singleton
class ApiServiceImpl @Inject constructor(
    private val client: HttpClient
) : ApiService {

    override suspend fun getItems(): List<ItemDto> {
        return client.get("posts").body()
    }

    override suspend fun getItemById(id: Int): ItemDto {
        return client.get("posts/$id").body()
    }

    override suspend fun getItemsByPage(page: Int, limit: Int): List<ItemDto> {
        return client.get("posts") {
            parameter("_page", page)
            parameter("_limit", limit)
        }.body()
    }
}

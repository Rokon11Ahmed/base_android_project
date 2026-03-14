package com.interview.baseapp.data.remote.dto

import com.interview.baseapp.data.local.entity.ItemEntity
import com.interview.baseapp.domain.model.Item
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO = Data Transfer Object.
 * This represents the raw JSON shape from the API.
 * Map it to domain models before passing to the UI.
 *
 * TODO: Replace fields with your actual API response structure.
 * Using JSONPlaceholder /posts as a sample.
 */
@Serializable
data class ItemDto(
    @SerialName("id") val id: Int,
    @SerialName("userId") val userId: Int,
    @SerialName("title") val title: String,
    @SerialName("body") val body: String
) {
    /** Map DTO → Domain Model */
    fun toDomain(): Item = Item(
        id = id,
        title = title,
        description = body,
        imageUrl = "https://picsum.photos/seed/$id/400/300" // placeholder image
    )

    /** Map DTO → Room Entity */
    fun toEntity(): ItemEntity = ItemEntity(
        id = id,
        title = title,
        description = body,
        imageUrl = "https://picsum.photos/seed/$id/400/300"
    )
}

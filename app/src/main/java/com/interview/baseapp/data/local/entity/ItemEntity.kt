package com.interview.baseapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.interview.baseapp.domain.model.Item

/**
 * Room entity for local caching.
 * TODO: Update fields to match your data model.
 */
@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val cachedAt: Long = System.currentTimeMillis()
) {
    /** Map Entity → Domain Model */
    fun toDomain(): Item = Item(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl
    )
}

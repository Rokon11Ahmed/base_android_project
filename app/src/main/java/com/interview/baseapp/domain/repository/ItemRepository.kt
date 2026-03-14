package com.interview.baseapp.domain.repository

import com.interview.baseapp.domain.model.Item
import com.interview.baseapp.util.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract in the domain layer.
 * The data layer provides the implementation.
 */
interface ItemRepository {

    /** Get all items — tries network first, falls back to cache */
    fun getItems(forceRefresh: Boolean = false): Flow<Resource<List<Item>>>

    /** Get single item by ID */
    fun getItemById(id: Int): Flow<Resource<Item>>

    /** Refresh data from remote source */
    suspend fun refreshItems(): Resource<List<Item>>
}

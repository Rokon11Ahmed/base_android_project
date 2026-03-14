package com.interview.baseapp.domain.usecase

import com.interview.baseapp.domain.model.Item
import com.interview.baseapp.domain.repository.ItemRepository
import com.interview.baseapp.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for getting all items.
 * Keeps ViewModel thin — business logic lives here.
 * TODO: Add filtering, sorting, or transformation logic as needed.
 */
class GetItemsUseCase @Inject constructor(
    private val repository: ItemRepository
) {
    operator fun invoke(forceRefresh: Boolean = false): Flow<Resource<List<Item>>> =
        repository.getItems(forceRefresh)
}

/**
 * Use case for getting a single item by ID.
 */
class GetItemByIdUseCase @Inject constructor(
    private val repository: ItemRepository
) {
    operator fun invoke(id: Int): Flow<Resource<Item>> =
        repository.getItemById(id)
}

/**
 * Use case for refreshing data (pull-to-refresh).
 */
class RefreshItemsUseCase @Inject constructor(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(): Resource<List<Item>> =
        repository.refreshItems()
}

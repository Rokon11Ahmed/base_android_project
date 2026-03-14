package com.interview.baseapp.data.repository

import com.interview.baseapp.data.local.dao.ItemDao
import com.interview.baseapp.data.remote.api.ApiService
import com.interview.baseapp.data.remote.api.safeApiCall
import com.interview.baseapp.domain.model.Item
import com.interview.baseapp.domain.repository.ItemRepository
import com.interview.baseapp.util.AppException
import com.interview.baseapp.util.NetworkMonitor
import com.interview.baseapp.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth implementation.
 * Strategy: Network first → cache result → fallback to local on error.
 */
@Singleton
class ItemRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val itemDao: ItemDao,
    private val networkMonitor: NetworkMonitor
) : ItemRepository {

    override fun getItems(forceRefresh: Boolean): Flow<Resource<List<Item>>> = flow {
        emit(Resource.Loading)

        // If offline, serve from cache immediately
        if (!networkMonitor.isOnline) {
            Timber.d("Offline — serving from cache")
            val cached = itemDao.observeAll().let { flow ->
                // Collect first emission
                var items: List<Item> = emptyList()
                flow.collect { entities ->
                    items = entities.map { it.toDomain() }
                    return@collect
                }
                items
            }
            if (cached.isNotEmpty()) {
                emit(Resource.Success(cached))
            } else {
                emit(Resource.Error(AppException.NoInternet()))
            }
            return@flow
        }

        // Try network
        val apiResult = safeApiCall { apiService.getItems() }

        when (apiResult) {
            is Resource.Success -> {
                // Cache the fresh data
                val entities = apiResult.data.map { it.toEntity() }
                itemDao.deleteAll()
                itemDao.insertAll(entities)
                val domainItems = apiResult.data.map { it.toDomain() }
                emit(Resource.Success(domainItems))
            }

            is Resource.Error -> {
                // Network failed — try local fallback
                Timber.w("API failed, falling back to cache")
                val cachedEntities = itemDao.observeAll().let { flow ->
                    var items: List<Item> = emptyList()
                    flow.collect { entities ->
                        items = entities.map { it.toDomain() }
                        return@collect
                    }
                    items
                }
                if (cachedEntities.isNotEmpty()) {
                    emit(Resource.Success(cachedEntities))
                } else {
                    emit(apiResult)
                }
            }

            is Resource.Loading -> { /* won't happen from safeApiCall */ }
        }
    }

    override fun getItemById(id: Int): Flow<Resource<Item>> = flow {
        emit(Resource.Loading)

        if (!networkMonitor.isOnline) {
            val cached = itemDao.getById(id)
            if (cached != null) {
                emit(Resource.Success(cached.toDomain()))
            } else {
                emit(Resource.Error(AppException.NoInternet()))
            }
            return@flow
        }

        val result = safeApiCall { apiService.getItemById(id) }
        when (result) {
            is Resource.Success -> {
                itemDao.insert(result.data.toEntity())
                emit(Resource.Success(result.data.toDomain()))
            }
            is Resource.Error -> {
                val cached = itemDao.getById(id)
                if (cached != null) {
                    emit(Resource.Success(cached.toDomain()))
                } else {
                    emit(result)
                }
            }
            is Resource.Loading -> {}
        }
    }

    override suspend fun refreshItems(): Resource<List<Item>> {
        val result = safeApiCall { apiService.getItems() }
        if (result is Resource.Success) {
            itemDao.deleteAll()
            itemDao.insertAll(result.data.map { it.toEntity() })
        }
        return result.map { dtos -> dtos.map { it.toDomain() } }
    }
}

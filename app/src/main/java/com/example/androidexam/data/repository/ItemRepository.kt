package com.example.androidexam.data.repository

import com.example.androidexam.data.Item
import com.example.androidexam.data.ItemDetail
import com.example.androidexam.data.local.ItemDao
import com.example.androidexam.data.remote.ApiService
import com.example.androidexam.data.remote.FavoriteState
import com.example.androidexam.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException

class ItemRepository(
    private val apiService: ApiService,
    private val itemDao: ItemDao
) {
    // Get all items with offline support
    fun getItems(): Flow<Resource<List<Item>>> = flow {
        emit(Resource.Loading())
        
        try {
            // First try to load from database
            val localItemsFlow = itemDao.getAllItems()
            localItemsFlow.collect { localItems ->
                emit(Resource.Success(localItems))
                
                try {
                    // Fetch from network
                    val response = apiService.getItems()
                    if (response.success) {
                        val remoteItems = response.items
                        
                        // Save new items to database
                        itemDao.insertItems(remoteItems)
                        
                        // Log success
                        android.util.Log.d("ItemRepository", "Successfully fetched ${remoteItems.size} items from API")
                    } else {
                        val errorMessage = "API returned success=false"
                        android.util.Log.e("ItemRepository", errorMessage)
                        emit(Resource.Error(errorMessage))
                    }
                } catch (e: Exception) {
                    // If network fetch fails but we have local data, we're still good
                    val errorMessage = "Network error: ${e.javaClass.simpleName} - ${e.message}"
                    android.util.Log.e("ItemRepository", errorMessage, e)
                    emit(Resource.Error(errorMessage))
                }
            }
        } catch (e: Exception) {
            val errorMessage = "Database error: ${e.javaClass.simpleName} - ${e.message}"
            android.util.Log.e("ItemRepository", errorMessage, e)
            emit(Resource.Error(errorMessage))
        }
    }
    
    // Get item detail by ID
    suspend fun getItemDetail(id: Int): Resource<ItemDetail> {
        return try {
            val response = apiService.getItemDetail(id)
            if (response.success) {
                android.util.Log.d("ItemRepository", "Successfully fetched item detail for ID $id")
                Resource.Success(response.item)
            } else {
                val errorMessage = "API returned success=false for item detail"
                android.util.Log.e("ItemRepository", errorMessage)
                Resource.Error(errorMessage)
            }
        } catch (e: Exception) {
            // Log the detailed error
            val errorMessage = "Network error in getItemDetail: ${e.javaClass.simpleName} - ${e.message}"
            android.util.Log.e("ItemRepository", errorMessage, e)
            
            // Try to get from local database if network fails
            val localItem = itemDao.getItemById(id)
            if (localItem != null) {
                // Convert Item to ItemDetail
                val itemDetail = ItemDetail(
                    id = localItem.id,
                    title = localItem.title,
                    imageUrl = localItem.imageUrl,
                    isFavorite = localItem.isFavorite
                )
                Resource.Success(itemDetail)
            } else {
                Resource.Error(errorMessage)
            }
        }
    }
    
    // Update item favorite status
    suspend fun updateItemFavoriteStatus(id: Int, isFavorite: Boolean) {
        try {
            // Try to update favorite status on the server
            apiService.updateItemFavoriteState(id, FavoriteState(isFavorite))
            android.util.Log.d("ItemRepository", "Successfully updated favorite status on server for item $id to $isFavorite")
            
            // Update local database
            val item = itemDao.getItemById(id)
            if (item != null) {
                val updatedItem = item.copy(isFavorite = isFavorite)
                itemDao.updateItem(updatedItem)
            }
        } catch (e: Exception) {
            // Log the detailed error
            val errorMessage = "Error updating favorite status: ${e.javaClass.simpleName} - ${e.message}"
            android.util.Log.e("ItemRepository", errorMessage, e)
            
            // If server update fails, still update local database
            val item = itemDao.getItemById(id)
            if (item != null) {
                val updatedItem = item.copy(isFavorite = isFavorite)
                itemDao.updateItem(updatedItem)
            }
        }
    }
}

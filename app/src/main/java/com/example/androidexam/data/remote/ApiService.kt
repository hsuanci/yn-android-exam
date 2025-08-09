package com.example.androidexam.data.remote

import com.example.androidexam.data.Item
import com.example.androidexam.data.ItemDetail
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class ItemsResponse(
    val success: Boolean,
    val items: List<Item>
)

data class ItemDetailResponse(
    val success: Boolean,
    val item: ItemDetail
)

data class FavoriteState(val state: Boolean)

interface ApiService {
    @GET("items")
    suspend fun getItems(): ItemsResponse
    
    @GET("items/{id}")
    suspend fun getItemDetail(@Path("id") id: Int): ItemDetailResponse
    
    @POST("items/{id}")
    suspend fun updateItemFavoriteState(@Path("id") id: Int, @Body favoriteState: FavoriteState)
}

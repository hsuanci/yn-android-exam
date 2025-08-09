package com.example.androidexam.data

import com.google.gson.annotations.SerializedName

data class ItemDetail(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val title: String,
    @SerializedName("thumbnail") val imageUrl: String,
    @SerializedName("state") var isFavorite: Boolean
)

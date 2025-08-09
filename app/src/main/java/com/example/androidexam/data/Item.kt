package com.example.androidexam.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "items")
data class Item(
    @PrimaryKey
    @SerializedName("id") val id: Int,
    @SerializedName("name") val title: String,
    @SerializedName("thumbnail") val imageUrl: String,
    @SerializedName("state") var isFavorite: Boolean
)

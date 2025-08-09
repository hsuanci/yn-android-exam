package com.example.androidexam.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.androidexam.data.Item

@Database(entities = [Item::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
}

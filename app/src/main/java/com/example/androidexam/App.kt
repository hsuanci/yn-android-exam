package com.example.androidexam

import android.app.Application
import androidx.room.Room
import com.example.androidexam.data.local.AppDatabase
import com.example.androidexam.data.remote.ApiService
import com.example.androidexam.data.repository.ItemRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class App : Application() {

    companion object {
        lateinit var instance: App
            private set
    }

    // Lazy initialization of database
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "app_database"
        ).fallbackToDestructiveMigration() // 允許在模式變更時重新創建數據庫
        .build()
    }

    // Create API service with Retrofit
    private val apiService: ApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
            
        Retrofit.Builder()
            .baseUrl("https://yn.gohoya.net/") // YN API
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
    
    // Repository that will handle data operations
    val repository: ItemRepository by lazy {
        ItemRepository(apiService, database.itemDao())
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}

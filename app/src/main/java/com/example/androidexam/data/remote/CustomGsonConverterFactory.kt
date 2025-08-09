package com.example.androidexam.data.remote

import com.google.gson.Gson
import com.google.gson.JsonIOException
import com.google.gson.TypeAdapter
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Converter
import retrofit2.Retrofit
import java.io.IOException
import java.io.StringReader
import java.lang.reflect.Type

/**
 * 自定義 Gson 轉換器工廠，處理 API 響應結構不匹配的情況
 */
class CustomGsonConverterFactory private constructor(private val gson: Gson) : Converter.Factory() {
    
    companion object {
        private val MEDIA_TYPE: MediaType = "application/json; charset=UTF-8".toMediaType()
        
        fun create(gson: Gson = Gson()): CustomGsonConverterFactory {
            return CustomGsonConverterFactory(gson)
        }
    }
    
    override fun responseBodyConverter(
        type: Type,
        annotations: Array<out Annotation>,
        retrofit: Retrofit
    ): Converter<ResponseBody, *>? {
        val adapter = gson.getAdapter(TypeToken.get(type))
        return CustomGsonResponseBodyConverter(gson, adapter)
    }
    
    override fun requestBodyConverter(
        type: Type,
        parameterAnnotations: Array<out Annotation>,
        methodAnnotations: Array<out Annotation>,
        retrofit: Retrofit
    ): Converter<*, RequestBody>? {
        val adapter = gson.getAdapter(TypeToken.get(type))
        return GsonRequestBodyConverter(gson, adapter)
    }
    
    private class CustomGsonResponseBodyConverter<T>(
        private val gson: Gson,
        private val adapter: TypeAdapter<T>
    ) : Converter<ResponseBody, T> {
        
        @Throws(IOException::class)
        override fun convert(value: ResponseBody): T {
            val jsonString = value.string()
            val jsonReader = JsonReader(StringReader(jsonString))
            
            try {
                val result = adapter.read(jsonReader)
                if (jsonReader.peek() != JsonToken.END_DOCUMENT) {
                    throw JsonIOException("JSON document was not fully consumed.")
                }
                return result
            } catch (e: Exception) {
                // 如果解析失敗，記錄錯誤並嘗試處理不同的結構
                android.util.Log.e("CustomGsonConverter", "Error parsing JSON: ${e.message}")
                android.util.Log.d("CustomGsonConverter", "JSON content: $jsonString")
                
                // 如果是因為結構不匹配（數組與對象），嘗試提取相關部分
                if (jsonString.startsWith("{") && 
                    (e.message?.contains("Expected BEGIN_ARRAY") == true || 
                     e.message?.contains("BEGIN_OBJECT") == true)) {
                    
                    try {
                        // 創建包裝響應並重新解析
                        val jsonObj = gson.fromJson(jsonString, com.google.gson.JsonObject::class.java)
                        
                        // 檢查是否有 items 字段（列表請求）
                        if (jsonObj.has("items")) {
                            val itemsJson = jsonObj.get("items").toString()
                            android.util.Log.d("CustomGsonConverter", "Extracted items: $itemsJson")
                            
                            // 重新以正確的類型解析
                            val itemsReader = JsonReader(StringReader(itemsJson))
                            return adapter.read(itemsReader)
                        }
                        // 檢查是否有 item 字段（詳情請求）
                        else if (jsonObj.has("item")) {
                            val itemJson = jsonObj.get("item").toString()
                            android.util.Log.d("CustomGsonConverter", "Extracted item: $itemJson")
                            
                            // 重新以正確的類型解析
                            val itemReader = JsonReader(StringReader(itemJson))
                            return adapter.read(itemReader)
                        }
                    } catch (innerE: Exception) {
                        android.util.Log.e("CustomGsonConverter", "Error handling JSON structure: ${innerE.message}")
                    }
                }
                
                throw e
            } finally {
                value.close()
            }
        }
    }
    
    private class GsonRequestBodyConverter<T>(
        private val gson: Gson,
        private val adapter: TypeAdapter<T>
    ) : Converter<T, RequestBody> {
        
        @Throws(IOException::class)
        override fun convert(value: T): RequestBody {
            val jsonString = gson.toJson(value)
            return RequestBody.create(MEDIA_TYPE, jsonString)
        }
    }
}

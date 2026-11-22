package com.example.sanraksha

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import java.util.concurrent.TimeUnit

object retrofitInstance {
    private const val BASE_URL = "http://192.168.6.104:8000/"




    val api : healthApiService by lazy{
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(healthApiService::class.java)
    }
}
package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {


    // Dev Url
//    private const val BASE_URL = "https://demoerp.fefdygo.com/api-v1/"


     //Live Url
    private const val BASE_URL = "https://fefdygo.com/api-v1/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiInterface by lazy {
        retrofit.create(ApiInterface::class.java)
    }

}

package com.ifpb.gamecatalogmobile.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val retrofitRawg: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.rawg.io/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val retrofitMockApi: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://6b1061fcc997849d0c51be9e.mockapi.io/api/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val rawgService: JogosApiService by lazy {
        retrofitRawg.create(JogosApiService::class.java)
    }

    val mockApiService: JogosApiService by lazy {
        retrofitMockApi.create(JogosApiService::class.java)
    }
}
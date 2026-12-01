package com.ifpb.gamecatalogmobile.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // 1. Instância para a RAWG (API pública de leitura de jogos)
    private val retrofitRawg: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.rawg.io/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // 2. Instância para o seu MockAPI (Substitua a URL pela URL do seu projeto no MockAPI)
    private val retrofitMockApi: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://SUA_API_KEY_MOCKAPI.mockapi.io/api/v1/") // Cole aqui o link do seu MockAPI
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
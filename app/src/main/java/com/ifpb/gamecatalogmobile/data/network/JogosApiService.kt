package com.ifpb.gamecatalogmobile.data.network

import com.ifpb.gamecatalogmobile.data.model.JogoColecao
import com.ifpb.gamecatalogmobile.data.model.RawgResponse
import retrofit2.http.*

interface JogosApiService {


    @GET("https://api.rawg.io/api/games")
    suspend fun buscarJogos(
        @Query("key") apiKey: String,
        @Query("search") busca: String? = null,
        @Query("ordering") ordenacao: String? = null,
        @Query("page") pagina: Int = 1,
        @Query("page_size") pageSize: Int = 15
    ): RawgResponse

    @GET("colecao")
    suspend fun obterMinhaColecao(): List<JogoColecao>

    @POST("colecao")
    suspend fun adicionarAosFavoritos(@Body jogo: JogoColecao): JogoColecao

    @PUT("colecao/{id}")
    suspend fun atualizarJogo(
        @Path("id") id: String,
        @Body jogo: JogoColecao
    ): JogoColecao

    @DELETE("colecao/{id}")
    suspend fun removerDaColecao(@Path("id") id: String)
}
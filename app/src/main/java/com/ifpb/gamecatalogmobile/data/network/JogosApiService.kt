package com.ifpb.gamecatalogmobile.data.network

import com.ifpb.gamecatalogmobile.data.model.JogoColecao
import com.ifpb.gamecatalogmobile.data.model.RawgResponse
import retrofit2.http.*

interface JogosApiService {

    // 1. GET (RAWG): Busca lista de jogos populares públicos
    @GET("https://api.rawg.io/api/games")
    suspend fun buscarJogos(
        @Query("key") apiKey: String,
        @Query("search") busca: String? = null,
        @Query("ordering") ordenacao: String? = null,
        @Query("page") pagina: Int = 1,
        @Query("page_size") pageSize: Int = 15
    ): RawgResponse

    // 2. GET (MockAPI): Lista a coleção pessoal salva na nuvem
    @GET("colecao")
    suspend fun obterMinhaColecao(): List<JogoColecao>

    // 3. POST (MockAPI): Adiciona um jogo à sua coleção
    @POST("colecao")
    suspend fun adicionarAosFavoritos(@Body jogo: JogoColecao): JogoColecao

    // 4. PUT (MockAPI): Atualiza o status/nota de um jogo existente
    @PUT("colecao/{id}")
    suspend fun atualizarJogo(
        @Path("id") id: String,
        @Body jogo: JogoColecao
    ): JogoColecao

    // 5. DELETE (MockAPI): Remove um jogo da coleção
    @DELETE("colecao/{id}")
    suspend fun removerDaColecao(@Path("id") id: String)
}
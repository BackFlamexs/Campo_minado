package com.example.campominado_p2

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @GET("historico.php")
    fun getHistorico(@Query("nome") nome: String): Call<List<Partida>>

    @POST("salvar_partida.php")
    fun salvarPartida(@Body partida: Partida): Call<RespostaApi>
}
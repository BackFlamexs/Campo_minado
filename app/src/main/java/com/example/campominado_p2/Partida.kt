package com.example.campominado_p2

data class Partida(
    val nome: String,
    val pontuacao: Int,
    val resultado: String,
    val data: String? = null   // nullable: GSON preenche corretamente quando a API retorna o campo
)
package br.com.lanternamagica.model

data class Filme(
    val id: Long = 0,
    val titulo: String,
    val tipo: String,
    val ano: Int,
    val plataforma: String,
    val nota: Int = 0,
    val assistido: Boolean = false,
    val posterUrl: String = ""
)

package com.example.selecao

import java.io.Serializable
import java.net.URLEncoder

// Define o modelo de dados para um Jogo
data class Jogo(
    val nome: String, // Ex: "Brasil x Argentina – 2022"
    val data: String // Ex: "18 de Dezembro"
) : Serializable
data class Selecao(
    val nome: String,
    val jogos: List<Jogo>
) : Serializable

// Função utilitária para gerar a URL de pesquisa do Google
fun generateGoogleSearchUrl(query: String): String {
    // Codifica a query para garantir que espaços e caracteres especiais funcionem no URL
    val encodedQuery = URLEncoder.encode(query, "UTF-8")
    return "https://www.google.com/search?q=$encodedQuery"
}

// Função para gerar a lista de seleções de exemplo
fun getSampleSelections(): List<Selecao> {
    return listOf(
        Selecao(
            nome = "Palmeiras",
            jogos = listOf(
                Jogo("Atlético MG x Palmeiras – Brasileirão rodada 37", "03 de Dezembro, 2025"),
                Jogo("Ceará SC x Palmeiras – Brasileirão rodada 38", "07 de Dezembro, 2025")
            )
        ),
        Selecao(
            nome = "Flamengo",
            jogos = listOf(
                Jogo("Flamengo x Ceará SC – Brasileirão rodada 37", "03 de Dezembro, 2025"),
                Jogo("Mirasol x Flamengo – Brasileirão rodada 38", "07 de Dezembro, 2025")
            )
        ),
        Selecao(
            nome = "Fluminense",
            jogos = listOf(
                Jogo("Vasco x Fluminense – Copa do Brasil Semifinal", "11 de Dezembro, 2025"),
                Jogo("Fluminense x Vasco – Copa do Brasil Semifinal", "14 de Dezembro, 2025")
            )
        ),
        Selecao(
            nome = "Vasco",
            jogos = listOf(
                Jogo("Vasco x Fluminense – Copa do Brasil Semifinal", "11 de Dezembro, 2025"),
                Jogo("Fluminense x Vasco – Copa do Brasil Semifinal", "14 de Dezembro, 2025")
            )
        ),
        Selecao(
            nome = "Cruzeiro",
            jogos = listOf(
                Jogo("Cruzeiro x Corinthians – Copa do Brasil Semifinal", "10 de Dezembro, 2025"),
                Jogo("Corinthians x Cruzeiro – Copa do Brasil Semifinal", "14 de Dezembro, 2025")
            )
        ),
        Selecao(
            nome = "Corinthians",
            jogos = listOf(
                Jogo("Cruzeiro x Corinthians – Copa do Brasil Semifinal", "10 de Dezembro, 2025"),
                Jogo("Corinthians x Cruzeiro – Copa do Brasil Semifinal", "14 de Dezembro, 2025")
            )
        )
    )
}
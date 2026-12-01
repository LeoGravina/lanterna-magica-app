package br.com.lanternamagica.data

import br.com.lanternamagica.model.Filme

interface FilmeDao {
    fun listarTodos(): List<Filme>
    fun listarPorAssistido(assistido: Boolean): List<Filme>
    fun buscarPorId(id: Long): Filme?
    fun inserir(filme: Filme): Long
    fun atualizar(filme: Filme): Int
    fun excluir(id: Long): Int
}

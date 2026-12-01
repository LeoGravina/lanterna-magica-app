package br.com.lanternamagica.ui

import br.com.lanternamagica.model.Filme

interface FilmeListener {
    fun aoClicar(filme: Filme)
    fun aoMarcarAssistido(filme: Filme, assistido: Boolean)
    fun aoExcluir(filme: Filme)
}

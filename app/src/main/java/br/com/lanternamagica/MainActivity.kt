package br.com.lanternamagica

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.com.lanternamagica.model.Filme
import br.com.lanternamagica.ui.FilmeAdapter
import br.com.lanternamagica.ui.FilmeListener

class MainActivity : AppCompatActivity(), FilmeListener {

    // Lista provisória em memória, até o banco de dados ficar pronto
    private val filmesDeExemplo = listOf(
        Filme(1, "Cidade de Deus", "Filme", 2002, "Netflix", 5, true),
        Filme(2, "Interestelar", "Filme", 2014, "Prime Video"),
        Filme(3, "Dark", "Série", 2017, "Netflix", 4, true),
        Filme(4, "Breaking Bad", "Série", 2008, "Netflix")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val assistidos = filmesDeExemplo.count { it.assistido }
        findViewById<TextView>(R.id.txtResumo).text =
            getString(R.string.resumo_lista, filmesDeExemplo.size, assistidos)

        // A própria Activity é o listener, porque implementa FilmeListener
        val adapter = FilmeAdapter(this)
        val rvFilmes = findViewById<RecyclerView>(R.id.rvFilmes)
        rvFilmes.layoutManager = LinearLayoutManager(this)
        rvFilmes.adapter = adapter
        adapter.atualizar(filmesDeExemplo)
    }

    override fun aoClicar(filme: Filme) {
        Toast.makeText(this, "Clicou em ${filme.titulo}", Toast.LENGTH_SHORT).show()
    }

    override fun aoMarcarAssistido(filme: Filme, assistido: Boolean) {
        Toast.makeText(this, "${filme.titulo}: assistido = $assistido", Toast.LENGTH_SHORT).show()
    }

    override fun aoExcluir(filme: Filme) {
        Toast.makeText(this, "Excluir ${filme.titulo}", Toast.LENGTH_SHORT).show()
    }
}

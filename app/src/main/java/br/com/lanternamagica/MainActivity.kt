package br.com.lanternamagica

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.com.lanternamagica.model.Filme
import br.com.lanternamagica.ui.FilmeAdapter

class MainActivity : AppCompatActivity() {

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

        val rvFilmes = findViewById<RecyclerView>(R.id.rvFilmes)
        rvFilmes.layoutManager = LinearLayoutManager(this)
        rvFilmes.adapter = FilmeAdapter(filmesDeExemplo)
    }
}

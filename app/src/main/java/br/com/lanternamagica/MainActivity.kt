package br.com.lanternamagica

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.com.lanternamagica.data.FilmeDao
import br.com.lanternamagica.data.FilmeDaoSQLite
import br.com.lanternamagica.model.Filme
import br.com.lanternamagica.ui.FilmeAdapter
import br.com.lanternamagica.ui.FilmeListener
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity(), FilmeListener {

    // O tipo é a interface: para trocar de banco, só a linha do onCreate muda
    private lateinit var dao: FilmeDao
    private lateinit var adapter: FilmeAdapter
    private lateinit var txtResumo: TextView
    private lateinit var txtVazio: TextView

    // null = todos, false = para assistir, true = assistidos
    private var filtroAssistido: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dao = FilmeDaoSQLite(this)
        txtResumo = findViewById(R.id.txtResumo)
        txtVazio = findViewById(R.id.txtVazio)

        adapter = FilmeAdapter(this)
        val rvFilmes = findViewById<RecyclerView>(R.id.rvFilmes)
        rvFilmes.layoutManager = LinearLayoutManager(this)
        rvFilmes.adapter = adapter

        findViewById<ChipGroup>(R.id.chipGroupFiltro).setOnCheckedStateChangeListener { _, ids ->
            filtroAssistido = when (ids.firstOrNull()) {
                R.id.chipParaAssistir -> false
                R.id.chipAssistidos -> true
                else -> null
            }
            carregarFilmes()
        }

        // Sem extra: o formulário abre para cadastrar
        findViewById<FloatingActionButton>(R.id.fabAdicionar).setOnClickListener {
            startActivity(Intent(this, FormFilmeActivity::class.java))
        }
    }

    // Recarrega sempre que a tela volta a aparecer (ex.: ao voltar do formulário)
    override fun onResume() {
        super.onResume()
        carregarFilmes()
    }

    private fun carregarFilmes() {
        val todos = dao.listarTodos()
        val filtro = filtroAssistido
        val exibidos = if (filtro == null) todos else dao.listarPorAssistido(filtro)
        adapter.atualizar(exibidos)

        // O resumo conta sempre a lista inteira, independente do filtro
        val assistidos = todos.count { it.assistido }
        txtResumo.text = getString(R.string.resumo_lista, todos.size, assistidos)
        txtVazio.visibility = if (exibidos.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun aoClicar(filme: Filme) {
        // Com o id no extra: o formulário abre para editar
        val intent = Intent(this, FormFilmeActivity::class.java)
        intent.putExtra(FormFilmeActivity.EXTRA_ID, filme.id)
        startActivity(intent)
    }

    override fun aoMarcarAssistido(filme: Filme, assistido: Boolean) {
        // copy() cria um Filme igual, mudando só o campo assistido
        dao.atualizar(filme.copy(assistido = assistido))
        carregarFilmes()
    }

    override fun aoExcluir(filme: Filme) {
        // Excluir não tem volta, então o app pede confirmação
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.titulo_excluir)
            .setMessage(getString(R.string.mensagem_excluir, filme.titulo))
            .setNegativeButton(R.string.botao_cancelar, null)
            .setPositiveButton(R.string.botao_excluir) { _, _ ->
                dao.excluir(filme.id)
                carregarFilmes()
                Toast.makeText(this, R.string.filme_excluido, Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}

package br.com.lanternamagica

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import br.com.lanternamagica.data.FilmeDao
import br.com.lanternamagica.data.FilmeDaoSQLite
import br.com.lanternamagica.model.Filme
import coil.dispose
import coil.load
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class FormFilmeActivity : AppCompatActivity() {

    private lateinit var dao: FilmeDao

    private lateinit var tilTitulo: TextInputLayout
    private lateinit var edtTitulo: TextInputEditText
    private lateinit var rbFilme: RadioButton
    private lateinit var rbSerie: RadioButton
    private lateinit var tilAno: TextInputLayout
    private lateinit var edtAno: TextInputEditText
    private lateinit var edtPlataforma: TextInputEditText
    private lateinit var tilPoster: TextInputLayout
    private lateinit var edtPoster: TextInputEditText
    private lateinit var rbNota: RatingBar
    private lateinit var swtAssistido: MaterialSwitch

    private lateinit var imgFundo: ImageView
    private lateinit var imgCapa: ImageView
    private lateinit var txtInicialCapa: TextView
    private lateinit var txtSubtitulo: TextView

    // 0L = cadastro novo; qualquer outro valor = edição
    private var idFilme = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_form_filme)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dao = FilmeDaoSQLite(this)

        tilTitulo = findViewById(R.id.tilTitulo)
        edtTitulo = findViewById(R.id.edtTitulo)
        rbFilme = findViewById(R.id.rbFilme)
        rbSerie = findViewById(R.id.rbSerie)
        tilAno = findViewById(R.id.tilAno)
        edtAno = findViewById(R.id.edtAno)
        edtPlataforma = findViewById(R.id.edtPlataforma)
        tilPoster = findViewById(R.id.tilPoster)
        edtPoster = findViewById(R.id.edtPoster)
        rbNota = findViewById(R.id.rbNota)
        swtAssistido = findViewById(R.id.swtAssistido)
        imgFundo = findViewById(R.id.imgFundo)
        imgCapa = findViewById(R.id.imgCapa)
        txtInicialCapa = findViewById(R.id.txtInicialCapa)
        txtSubtitulo = findViewById(R.id.txtSubtitulo)

        // O banner acompanha o que é digitado no nome e no link do pôster
        edtTitulo.doAfterTextChanged { atualizarNomeBanner() }
        edtPoster.doAfterTextChanged { atualizarPosterBanner() }

        idFilme = intent.getLongExtra(EXTRA_ID, 0L)
        if (idFilme != 0L) {
            findViewById<TextView>(R.id.txtTituloTela).setText(R.string.titulo_editar)
            preencherCampos()
        }

        findViewById<Button>(R.id.btnSalvar).setOnClickListener { salvar() }
        findViewById<Button>(R.id.btnCancelar).setOnClickListener { finish() }
    }

    private fun atualizarNomeBanner() {
        val titulo = edtTitulo.text.toString().trim()
        txtInicialCapa.text = titulo.take(1).uppercase().ifEmpty { "?" }
        txtSubtitulo.text = titulo.ifEmpty { getString(R.string.subtitulo_novo) }
    }

    private fun atualizarPosterBanner() {
        val link = edtPoster.text.toString().trim()
        if (link.startsWith("https://")) {
            imgCapa.load(link) { crossfade(true) }
            imgFundo.load(link) { crossfade(true) }
        } else {
            // Sem link válido: cancela o carregamento e volta para a inicial
            imgCapa.dispose()
            imgCapa.setImageDrawable(null)
            imgFundo.dispose()
            imgFundo.setImageDrawable(null)
        }
    }

    private fun preencherCampos() {
        val filme = dao.buscarPorId(idFilme) ?: return
        edtTitulo.setText(filme.titulo)
        if (filme.tipo == getString(R.string.tipo_serie)) {
            rbSerie.isChecked = true
        } else {
            rbFilme.isChecked = true
        }
        edtAno.setText(filme.ano.toString())
        edtPlataforma.setText(filme.plataforma)
        edtPoster.setText(filme.posterUrl)
        rbNota.rating = filme.nota.toFloat()
        swtAssistido.isChecked = filme.assistido
    }

    private fun salvar() {
        val titulo = edtTitulo.text.toString().trim()
        val ano = edtAno.text.toString().toIntOrNull()
        val plataforma = edtPlataforma.text.toString().trim()
        val posterUrl = edtPoster.text.toString().trim()

        // 1888 é o ano do filme mais antigo que se conhece
        val anoValido = ano != null && ano in 1888..2100
        // Pôster é opcional; se vier, precisa ser https:// porque o Android bloqueia http:// por padrão
        val posterValido = posterUrl.isEmpty() || posterUrl.startsWith("https://")

        tilTitulo.error = if (titulo.isEmpty()) getString(R.string.erro_obrigatorio) else null
        tilAno.error = if (!anoValido) getString(R.string.erro_ano) else null
        tilPoster.error = if (!posterValido) getString(R.string.erro_link) else null

        if (titulo.isEmpty() || ano == null || !anoValido || !posterValido) return

        val tipo = if (rbSerie.isChecked) R.string.tipo_serie else R.string.tipo_filme

        val filme = Filme(
            id = idFilme,
            titulo = titulo,
            tipo = getString(tipo),
            ano = ano,
            plataforma = plataforma.ifEmpty { getString(R.string.sem_plataforma) },
            nota = rbNota.rating.toInt(),
            assistido = swtAssistido.isChecked,
            posterUrl = posterUrl
        )

        if (idFilme == 0L) {
            dao.inserir(filme)
        } else {
            dao.atualizar(filme)
        }
        Toast.makeText(this, R.string.filme_salvo, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        const val EXTRA_ID = "extra_id"
    }
}

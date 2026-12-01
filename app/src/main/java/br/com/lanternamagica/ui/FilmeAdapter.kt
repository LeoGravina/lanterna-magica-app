package br.com.lanternamagica.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import br.com.lanternamagica.R
import br.com.lanternamagica.model.Filme

class FilmeAdapter(
    private val listener: FilmeListener
) : RecyclerView.Adapter<FilmeAdapter.FilmeViewHolder>() {

    private var filmes: List<Filme> = emptyList()

    @SuppressLint("NotifyDataSetChanged")
    fun atualizar(novaLista: List<Filme>) {
        filmes = novaLista
        notifyDataSetChanged()
    }

    class FilmeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtPoster: TextView = itemView.findViewById(R.id.txtPoster)
        val txtTitulo: TextView = itemView.findViewById(R.id.txtTitulo)
        val txtTipoAno: TextView = itemView.findViewById(R.id.txtTipoAno)
        val rbNota: RatingBar = itemView.findViewById(R.id.rbNota)
        val txtPlataforma: TextView = itemView.findViewById(R.id.txtPlataforma)
        val chkAssistido: CheckBox = itemView.findViewById(R.id.chkAssistido)
        val btnExcluir: ImageButton = itemView.findViewById(R.id.btnExcluir)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_filme, parent, false)
        return FilmeViewHolder(view)
    }

    override fun onBindViewHolder(holder: FilmeViewHolder, position: Int) {
        val filme = filmes[position]
        val contexto = holder.itemView.context

        holder.txtPoster.text = filme.titulo.take(1).uppercase()
        holder.txtTitulo.text = filme.titulo
        holder.txtTipoAno.text = contexto.getString(R.string.tipo_ano, filme.tipo, filme.ano)
        holder.rbNota.rating = filme.nota.toFloat()
        holder.txtPlataforma.text = filme.plataforma

        // Tira o listener antigo antes de mudar o isChecked (a casca é reciclada)
        holder.chkAssistido.setOnCheckedChangeListener(null)
        holder.chkAssistido.isChecked = filme.assistido
        holder.chkAssistido.setOnCheckedChangeListener { _, marcado ->
            listener.aoMarcarAssistido(filme, marcado)
        }

        holder.itemView.setOnClickListener { listener.aoClicar(filme) }
        holder.btnExcluir.setOnClickListener { listener.aoExcluir(filme) }
    }

    override fun getItemCount(): Int = filmes.size
}

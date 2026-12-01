package br.com.lanternamagica.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import br.com.lanternamagica.model.Filme

class FilmeDaoSQLite(context: Context) : FilmeDao {

    private val banco = BancoHelper(context)

    override fun listarTodos(): List<Filme> {
        return consultar(null, null)
    }

    override fun listarPorAssistido(assistido: Boolean): List<Filme> {
        // O SQLite guarda booleano como 0 ou 1
        return consultar(
            "${BancoHelper.COL_ASSISTIDO} = ?",
            arrayOf(if (assistido) "1" else "0")
        )
    }

    // As duas listagens usam esta função: o que muda entre elas é só o WHERE
    private fun consultar(where: String?, argumentos: Array<String>?): List<Filme> {
        val filmes = mutableListOf<Filme>()
        val db = banco.readableDatabase
        val cursor = db.query(
            BancoHelper.TABELA_FILMES,          // tabela
            null,                               // colunas (null = todas)
            where, argumentos,                  // WHERE e seus argumentos
            null, null,                         // GROUP BY e HAVING
            "${BancoHelper.COL_TITULO} COLLATE NOCASE ASC"   // ORDER BY
        )
        // use { } fecha o cursor no final, mesmo se der erro
        cursor.use {
            while (it.moveToNext()) {
                filmes.add(cursorParaFilme(it))
            }
        }
        return filmes
    }

    override fun buscarPorId(id: Long): Filme? {
        val db = banco.readableDatabase
        val cursor = db.query(
            BancoHelper.TABELA_FILMES,
            null,
            "${BancoHelper.COL_ID} = ?",
            arrayOf(id.toString()),
            null, null, null
        )
        return cursor.use {
            if (it.moveToFirst()) cursorParaFilme(it) else null
        }
    }

    override fun inserir(filme: Filme): Long {
        val db = banco.writableDatabase
        return db.insert(BancoHelper.TABELA_FILMES, null, paraContentValues(filme))
    }

    override fun atualizar(filme: Filme): Int {
        val db = banco.writableDatabase
        return db.update(
            BancoHelper.TABELA_FILMES,
            paraContentValues(filme),
            "${BancoHelper.COL_ID} = ?",
            arrayOf(filme.id.toString())
        )
    }

    override fun excluir(id: Long): Int {
        val db = banco.writableDatabase
        return db.delete(
            BancoHelper.TABELA_FILMES,
            "${BancoHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }

    private fun paraContentValues(filme: Filme) = ContentValues().apply {
        put(BancoHelper.COL_TITULO, filme.titulo)
        put(BancoHelper.COL_TIPO, filme.tipo)
        put(BancoHelper.COL_ANO, filme.ano)
        put(BancoHelper.COL_PLATAFORMA, filme.plataforma)
        put(BancoHelper.COL_NOTA, filme.nota)
        put(BancoHelper.COL_ASSISTIDO, if (filme.assistido) 1 else 0)
        put(BancoHelper.COL_POSTER, filme.posterUrl)
    }

    private fun cursorParaFilme(cursor: Cursor) = Filme(
        id = cursor.getLong(cursor.getColumnIndexOrThrow(BancoHelper.COL_ID)),
        titulo = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_TITULO)),
        tipo = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_TIPO)),
        ano = cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.COL_ANO)),
        plataforma = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_PLATAFORMA)),
        nota = cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.COL_NOTA)),
        assistido = cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.COL_ASSISTIDO)) == 1,
        posterUrl = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_POSTER))
    )
}

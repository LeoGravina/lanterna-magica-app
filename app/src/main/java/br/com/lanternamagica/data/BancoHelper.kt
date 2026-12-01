package br.com.lanternamagica.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class BancoHelper(context: Context) :
    SQLiteOpenHelper(context, NOME_BANCO, null, VERSAO_BANCO) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABELA_FILMES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITULO TEXT NOT NULL,
                $COL_TIPO TEXT NOT NULL,
                $COL_ANO INTEGER NOT NULL,
                $COL_PLATAFORMA TEXT NOT NULL,
                $COL_NOTA INTEGER NOT NULL DEFAULT 0,
                $COL_ASSISTIDO INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        inserirExemplo(db, "Cidade de Deus", "Filme", 2002, "Netflix", 5, true)
        inserirExemplo(db, "Interestelar", "Filme", 2014, "Prime Video", 0, false)
        inserirExemplo(db, "Dark", "Série", 2017, "Netflix", 4, true)
        inserirExemplo(db, "Central do Brasil", "Filme", 1998, "Globoplay", 0, false)
        inserirExemplo(db, "Breaking Bad", "Série", 2008, "Netflix", 0, false)
        inserirExemplo(db, "O Auto da Compadecida", "Filme", 2000, "Globoplay", 5, true)
        inserirExemplo(db, "Parasita", "Filme", 2019, "Max", 0, false)
        inserirExemplo(db, "A Viagem de Chihiro", "Filme", 2001, "Netflix", 5, true)
        inserirExemplo(db, "Stranger Things", "Série", 2016, "Netflix", 3, true)
        inserirExemplo(db, "Duna", "Filme", 2021, "Max", 0, false)
    }

    // Estratégia simples: apaga e recria a tabela. Num app publicado, o certo seria ALTER TABLE
    override fun onUpgrade(db: SQLiteDatabase, versaoAntiga: Int, versaoNova: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABELA_FILMES")
        onCreate(db)
    }

    private fun inserirExemplo(
        db: SQLiteDatabase, titulo: String, tipo: String, ano: Int,
        plataforma: String, nota: Int, assistido: Boolean
    ) {
        val valores = ContentValues().apply {
            put(COL_TITULO, titulo)
            put(COL_TIPO, tipo)
            put(COL_ANO, ano)
            put(COL_PLATAFORMA, plataforma)
            put(COL_NOTA, nota)
            put(COL_ASSISTIDO, if (assistido) 1 else 0)
        }
        db.insert(TABELA_FILMES, null, valores)
    }

    companion object {
        const val NOME_BANCO = "lanterna.db"
        const val VERSAO_BANCO = 1

        const val TABELA_FILMES = "filmes"
        const val COL_ID = "id"
        const val COL_TITULO = "titulo"
        const val COL_TIPO = "tipo"
        const val COL_ANO = "ano"
        const val COL_PLATAFORMA = "plataforma"
        const val COL_NOTA = "nota"
        const val COL_ASSISTIDO = "assistido"
    }
}

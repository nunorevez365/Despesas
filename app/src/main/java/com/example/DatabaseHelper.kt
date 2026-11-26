package com.example

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.Calendar

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION,
) {

    companion object {
        private const val DATABASE_NAME = "despesas_pessoais.db"
        private const val DATABASE_VERSION = 1

        private const val TABELA_DESPESAS = "despesas"
        private const val COL_ID = "id"
        private const val COL_VALOR = "valor"
        private const val COL_CATEGORIA = "categoria"
        private const val COL_DESCRICAO = "descricao"
        private const val COL_DATA_MILLIS = "data_millis"
        private const val COL_CRIADO_EM = "criado_em"

        private const val TABELA_CATEGORIAS = "categorias_personalizadas"
        private const val COL_CAT_ID = "id"
        private const val COL_CAT_NOME = "nome"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABELA_DESPESAS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_VALOR REAL NOT NULL,
                $COL_CATEGORIA TEXT NOT NULL,
                $COL_DESCRICAO TEXT NOT NULL,
                $COL_DATA_MILLIS INTEGER NOT NULL,
                $COL_CRIADO_EM INTEGER NOT NULL
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE INDEX idx_despesas_data
            ON $TABELA_DESPESAS ($COL_DATA_MILLIS DESC, $COL_CRIADO_EM DESC)
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE $TABELA_CATEGORIAS (
                $COL_CAT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CAT_NOME TEXT NOT NULL UNIQUE COLLATE NOCASE
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABELA_DESPESAS")
        db.execSQL("DROP TABLE IF EXISTS $TABELA_CATEGORIAS")
        onCreate(db)
    }

    fun inserirDespesa(despesa: Despesa): Long {
        val valores = ContentValues().apply {
            put(COL_VALOR, despesa.valor)
            put(COL_CATEGORIA, despesa.categoria.trim())
            put(COL_DESCRICAO, despesa.descricao.trim())
            put(COL_DATA_MILLIS, despesa.dataMillis)
            put(COL_CRIADO_EM, despesa.criadoEm)
        }
        return writableDatabase.insert(TABELA_DESPESAS, null, valores)
    }

    fun listarDespesasPorMes(
        ano: Int,
        mesZeroBased: Int,
        categoria: String? = null,
    ): List<Despesa> {
        val (inicioMes, inicioProximoMes) = limitesDoMes(ano, mesZeroBased)
        val selecaoBuilder = StringBuilder("$COL_DATA_MILLIS >= ? AND $COL_DATA_MILLIS < ?")
        val args = mutableListOf(inicioMes.toString(), inicioProximoMes.toString())

        if (!categoria.isNullOrBlank() && categoria != DespesasFormatador.CATEGORIA_TODAS) {
            selecaoBuilder.append(" AND $COL_CATEGORIA = ?")
            args.add(categoria)
        }

        return consultarDespesas(
            selecao = selecaoBuilder.toString(),
            selecaoArgs = args.toTypedArray(),
        )
    }

    fun listarTodasDespesas(): List<Despesa> {
        return consultarDespesas(selecao = null, selecaoArgs = null)
    }

    fun eliminarDespesa(id: Long): Int {
        return writableDatabase.delete(
            TABELA_DESPESAS,
            "$COL_ID = ?",
            arrayOf(id.toString()),
        )
    }

    fun inserirCategoriaPersonalizada(nome: String): Long {
        val limpo = nome.trim()
        if (limpo.isEmpty()) return -1L
        val valores = ContentValues().apply {
            put(COL_CAT_NOME, limpo)
        }
        return writableDatabase.insertWithOnConflict(
            TABELA_CATEGORIAS,
            null,
            valores,
            SQLiteDatabase.CONFLICT_IGNORE,
        )
    }

    fun obterCategoriasPersonalizadas(): List<String> {
        val categorias = linkedSetOf<String>()

        readableDatabase.query(
            TABELA_CATEGORIAS,
            arrayOf(COL_CAT_NOME),
            null,
            null,
            null,
            null,
            "$COL_CAT_NOME COLLATE NOCASE ASC",
        ).use { cursor ->
            val idxNome = cursor.getColumnIndexOrThrow(COL_CAT_NOME)
            while (cursor.moveToNext()) {
                val nome = cursor.getString(idxNome).trim()
                if (nome.isNotEmpty()) categorias.add(nome)
            }
        }

        readableDatabase.query(
            true,
            TABELA_DESPESAS,
            arrayOf(COL_CATEGORIA),
            null,
            null,
            null,
            null,
            "$COL_CATEGORIA COLLATE NOCASE ASC",
            null,
        ).use { cursor ->
            val idxCat = cursor.getColumnIndexOrThrow(COL_CATEGORIA)
            while (cursor.moveToNext()) {
                val nome = cursor.getString(idxCat).trim()
                if (nome.isNotEmpty() && DespesasFormatador.CATEGORIAS_PADRAO.none { it.equals(nome, ignoreCase = true) }) {
                    categorias.add(nome)
                }
            }
        }

        return categorias.filter { custom ->
            DespesasFormatador.CATEGORIAS_PADRAO.none { it.equals(custom, ignoreCase = true) }
        }
    }

    private fun consultarDespesas(
        selecao: String?,
        selecaoArgs: Array<String>?,
    ): List<Despesa> {
        val resultado = mutableListOf<Despesa>()
        readableDatabase.query(
            TABELA_DESPESAS,
            arrayOf(
                COL_ID,
                COL_VALOR,
                COL_CATEGORIA,
                COL_DESCRICAO,
                COL_DATA_MILLIS,
                COL_CRIADO_EM,
            ),
            selecao,
            selecaoArgs,
            null,
            null,
            "$COL_DATA_MILLIS DESC, $COL_CRIADO_EM DESC, $COL_ID DESC",
        ).use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(COL_ID)
            val idxValor = cursor.getColumnIndexOrThrow(COL_VALOR)
            val idxCategoria = cursor.getColumnIndexOrThrow(COL_CATEGORIA)
            val idxDescricao = cursor.getColumnIndexOrThrow(COL_DESCRICAO)
            val idxData = cursor.getColumnIndexOrThrow(COL_DATA_MILLIS)
            val idxCriado = cursor.getColumnIndexOrThrow(COL_CRIADO_EM)

            while (cursor.moveToNext()) {
                resultado.add(
                    Despesa(
                        id = cursor.getLong(idxId),
                        valor = cursor.getDouble(idxValor),
                        categoria = cursor.getString(idxCategoria),
                        descricao = cursor.getString(idxDescricao),
                        dataMillis = cursor.getLong(idxData),
                        criadoEm = cursor.getLong(idxCriado),
                    ),
                )
            }
        }
        return resultado
    }

    private fun limitesDoMes(ano: Int, mesZeroBased: Int): Pair<Long, Long> {
        val inicio = Calendar.getInstance().apply {
            set(Calendar.YEAR, ano)
            set(Calendar.MONTH, mesZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val fim = (inicio.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }
        return inicio.timeInMillis to fim.timeInMillis
    }
}

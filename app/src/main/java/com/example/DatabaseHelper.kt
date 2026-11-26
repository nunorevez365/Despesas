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
        private const val DATABASE_VERSION = 2

        private const val TABELA_DESPESAS = "despesas"
        private const val COL_ID = "id"
        private const val COL_VALOR = "valor"
        private const val COL_CATEGORIA = "categoria"
        private const val COL_DESCRICAO = "descricao"
        private const val COL_DATA_MILLIS = "data_millis"
        private const val COL_CRIADO_EM = "criado_em"
        private const val COL_CARTAO_ID = "cartao_id"

        private const val TABELA_CATEGORIAS = "categorias_personalizadas"
        private const val COL_CAT_ID = "id"
        private const val COL_CAT_NOME = "nome"

        private const val TABELA_CARTOES = "cartoes"
        private const val COL_CAR_ID = "id"
        private const val COL_CAR_NOME = "nome"
        private const val COL_CAR_PLAFOND = "plafond"
        private const val COL_CAR_LIMIAR = "limiar_alerta_pct"
        private const val COL_CAR_COR = "cor_index"
        private const val COL_CAR_CRIADO_EM = "criado_em"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABELA_CARTOES (
                $COL_CAR_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CAR_NOME TEXT NOT NULL UNIQUE COLLATE NOCASE,
                $COL_CAR_PLAFOND REAL NOT NULL,
                $COL_CAR_LIMIAR INTEGER NOT NULL DEFAULT 80,
                $COL_CAR_COR INTEGER NOT NULL DEFAULT 0,
                $COL_CAR_CRIADO_EM INTEGER NOT NULL
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE $TABELA_DESPESAS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_VALOR REAL NOT NULL,
                $COL_CATEGORIA TEXT NOT NULL,
                $COL_DESCRICAO TEXT NOT NULL,
                $COL_DATA_MILLIS INTEGER NOT NULL,
                $COL_CRIADO_EM INTEGER NOT NULL,
                $COL_CARTAO_ID INTEGER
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
            CREATE INDEX idx_despesas_cartao
            ON $TABELA_DESPESAS ($COL_CARTAO_ID, $COL_DATA_MILLIS)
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
        if (oldVersion < 2) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS $TABELA_CARTOES (
                    $COL_CAR_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COL_CAR_NOME TEXT NOT NULL UNIQUE COLLATE NOCASE,
                    $COL_CAR_PLAFOND REAL NOT NULL,
                    $COL_CAR_LIMIAR INTEGER NOT NULL DEFAULT 80,
                    $COL_CAR_COR INTEGER NOT NULL DEFAULT 0,
                    $COL_CAR_CRIADO_EM INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL("ALTER TABLE $TABELA_DESPESAS ADD COLUMN $COL_CARTAO_ID INTEGER")
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS idx_despesas_cartao
                ON $TABELA_DESPESAS ($COL_CARTAO_ID, $COL_DATA_MILLIS)
                """.trimIndent(),
            )
        }
    }

    fun inserirDespesa(despesa: Despesa): Long {
        val valores = ContentValues().apply {
            put(COL_VALOR, despesa.valor)
            put(COL_CATEGORIA, despesa.categoria.trim())
            put(COL_DESCRICAO, despesa.descricao.trim())
            put(COL_DATA_MILLIS, despesa.dataMillis)
            put(COL_CRIADO_EM, despesa.criadoEm)
            if (despesa.cartaoId != null) {
                put(COL_CARTAO_ID, despesa.cartaoId)
            } else {
                putNull(COL_CARTAO_ID)
            }
        }
        return writableDatabase.insert(TABELA_DESPESAS, null, valores)
    }

    fun listarDespesasPorMes(
        ano: Int,
        mesZeroBased: Int,
        categoria: String? = null,
        cartaoId: Long? = null,
    ): List<Despesa> {
        val (inicioMes, inicioProximoMes) = limitesDoMes(ano, mesZeroBased)
        val clausulas = mutableListOf(
            "d.$COL_DATA_MILLIS >= ?",
            "d.$COL_DATA_MILLIS < ?",
        )
        val args = mutableListOf(inicioMes.toString(), inicioProximoMes.toString())

        if (!categoria.isNullOrBlank() && categoria != DespesasFormatador.CATEGORIA_TODAS) {
            clausulas.add("d.$COL_CATEGORIA = ?")
            args.add(categoria)
        }
        if (cartaoId != null) {
            clausulas.add("d.$COL_CARTAO_ID = ?")
            args.add(cartaoId.toString())
        }

        return consultarDespesas(
            clausulaWhere = clausulas.joinToString(" AND "),
            args = args.toTypedArray(),
        )
    }

    fun listarTodasDespesas(): List<Despesa> {
        return consultarDespesas(clausulaWhere = null, args = null)
    }

    fun eliminarDespesa(id: Long): Int {
        return writableDatabase.delete(
            TABELA_DESPESAS,
            "$COL_ID = ?",
            arrayOf(id.toString()),
        )
    }

    fun inserirCartao(cartao: CartaoPlafond): Long {
        val valores = ContentValues().apply {
            put(COL_CAR_NOME, cartao.nome.trim())
            put(COL_CAR_PLAFOND, cartao.plafond)
            put(COL_CAR_LIMIAR, cartao.limiarAlertaPct.coerceIn(50, 99))
            put(COL_CAR_COR, cartao.corIndex)
            put(COL_CAR_CRIADO_EM, cartao.criadoEm)
        }
        return writableDatabase.insert(TABELA_CARTOES, null, valores)
    }

    fun atualizarCartao(cartao: CartaoPlafond): Int {
        val valores = ContentValues().apply {
            put(COL_CAR_NOME, cartao.nome.trim())
            put(COL_CAR_PLAFOND, cartao.plafond)
            put(COL_CAR_LIMIAR, cartao.limiarAlertaPct.coerceIn(50, 99))
            put(COL_CAR_COR, cartao.corIndex)
        }
        return writableDatabase.update(
            TABELA_CARTOES,
            valores,
            "$COL_CAR_ID = ?",
            arrayOf(cartao.id.toString()),
        )
    }

    fun eliminarCartao(cartaoId: Long): Int {
        val db = writableDatabase
        db.beginTransaction()
        return try {
            val desvincular = ContentValues().apply { putNull(COL_CARTAO_ID) }
            db.update(
                TABELA_DESPESAS,
                desvincular,
                "$COL_CARTAO_ID = ?",
                arrayOf(cartaoId.toString()),
            )
            val removidos = db.delete(
                TABELA_CARTOES,
                "$COL_CAR_ID = ?",
                arrayOf(cartaoId.toString()),
            )
            db.setTransactionSuccessful()
            removidos
        } finally {
            db.endTransaction()
        }
    }

    fun listarResumosCartoesNoMes(ano: Int, mesZeroBased: Int): List<CartaoResumo> {
        val cartoes = listarCartoes()
        if (cartoes.isEmpty()) return emptyList()
        val gastos = obterGastoPorCartaoNoMes(ano, mesZeroBased)
        return cartoes.map { cartao ->
            CartaoResumo(
                cartao = cartao,
                gastoMes = gastos[cartao.id] ?: 0.0,
            )
        }
    }

    fun obterResumoCartaoNoMes(cartaoId: Long, ano: Int, mesZeroBased: Int): CartaoResumo? {
        val cartao = obterCartaoPorId(cartaoId) ?: return null
        val (inicioMes, inicioProximoMes) = limitesDoMes(ano, mesZeroBased)
        var gasto = 0.0
        readableDatabase.rawQuery(
            """
            SELECT COALESCE(SUM($COL_VALOR), 0.0)
            FROM $TABELA_DESPESAS
            WHERE $COL_CARTAO_ID = ? AND $COL_DATA_MILLIS >= ? AND $COL_DATA_MILLIS < ?
            """.trimIndent(),
            arrayOf(cartaoId.toString(), inicioMes.toString(), inicioProximoMes.toString()),
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                gasto = cursor.getDouble(0)
            }
        }
        return CartaoResumo(cartao = cartao, gastoMes = gasto)
    }

    private fun obterCartaoPorId(cartaoId: Long): CartaoPlafond? {
        readableDatabase.query(
            TABELA_CARTOES,
            arrayOf(
                COL_CAR_ID,
                COL_CAR_NOME,
                COL_CAR_PLAFOND,
                COL_CAR_LIMIAR,
                COL_CAR_COR,
                COL_CAR_CRIADO_EM,
            ),
            "$COL_CAR_ID = ?",
            arrayOf(cartaoId.toString()),
            null,
            null,
            null,
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return CartaoPlafond(
                    id = cursor.getLong(0),
                    nome = cursor.getString(1),
                    plafond = cursor.getDouble(2),
                    limiarAlertaPct = cursor.getInt(3),
                    corIndex = cursor.getInt(4),
                    criadoEm = cursor.getLong(5),
                )
            }
        }
        return null
    }

    private fun listarCartoes(): List<CartaoPlafond> {
        val lista = mutableListOf<CartaoPlafond>()
        readableDatabase.query(
            TABELA_CARTOES,
            arrayOf(
                COL_CAR_ID,
                COL_CAR_NOME,
                COL_CAR_PLAFOND,
                COL_CAR_LIMIAR,
                COL_CAR_COR,
                COL_CAR_CRIADO_EM,
            ),
            null,
            null,
            null,
            null,
            "$COL_CAR_CRIADO_EM ASC, $COL_CAR_ID ASC",
        ).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    CartaoPlafond(
                        id = cursor.getLong(0),
                        nome = cursor.getString(1),
                        plafond = cursor.getDouble(2),
                        limiarAlertaPct = cursor.getInt(3),
                        corIndex = cursor.getInt(4),
                        criadoEm = cursor.getLong(5),
                    ),
                )
            }
        }
        return lista
    }

    private fun obterGastoPorCartaoNoMes(ano: Int, mesZeroBased: Int): Map<Long, Double> {
        val (inicioMes, inicioProximoMes) = limitesDoMes(ano, mesZeroBased)
        val mapa = mutableMapOf<Long, Double>()
        readableDatabase.rawQuery(
            """
            SELECT $COL_CARTAO_ID, COALESCE(SUM($COL_VALOR), 0.0)
            FROM $TABELA_DESPESAS
            WHERE $COL_CARTAO_ID IS NOT NULL AND $COL_DATA_MILLIS >= ? AND $COL_DATA_MILLIS < ?
            GROUP BY $COL_CARTAO_ID
            """.trimIndent(),
            arrayOf(inicioMes.toString(), inicioProximoMes.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                mapa[cursor.getLong(0)] = cursor.getDouble(1)
            }
        }
        return mapa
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
        clausulaWhere: String?,
        args: Array<String>?,
    ): List<Despesa> {
        val sql = buildString {
            append(
                """
                SELECT d.$COL_ID, d.$COL_VALOR, d.$COL_CATEGORIA, d.$COL_DESCRICAO,
                       d.$COL_DATA_MILLIS, d.$COL_CRIADO_EM, d.$COL_CARTAO_ID, c.$COL_CAR_NOME
                FROM $TABELA_DESPESAS d
                LEFT JOIN $TABELA_CARTOES c ON d.$COL_CARTAO_ID = c.$COL_CAR_ID
                """.trimIndent(),
            )
            if (!clausulaWhere.isNullOrBlank()) {
                append(" WHERE ")
                append(clausulaWhere)
            }
            append(" ORDER BY d.$COL_DATA_MILLIS DESC, d.$COL_CRIADO_EM DESC, d.$COL_ID DESC")
        }

        val resultado = mutableListOf<Despesa>()
        readableDatabase.rawQuery(sql, args).use { cursor ->
            while (cursor.moveToNext()) {
                val cartaoId = if (cursor.isNull(6)) null else cursor.getLong(6)
                val cartaoNome = if (cursor.isNull(7)) null else cursor.getString(7)
                resultado.add(
                    Despesa(
                        id = cursor.getLong(0),
                        valor = cursor.getDouble(1),
                        categoria = cursor.getString(2),
                        descricao = cursor.getString(3),
                        dataMillis = cursor.getLong(4),
                        criadoEm = cursor.getLong(5),
                        cartaoId = cartaoId,
                        cartaoNome = cartaoNome,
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

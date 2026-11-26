package com.example

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.CatAguaColor
import com.example.ui.theme.CatCafeColor
import com.example.ui.theme.CatCombustivelColor
import com.example.ui.theme.CatGasColor
import com.example.ui.theme.CatLazerColor
import com.example.ui.theme.CatLuzColor
import com.example.ui.theme.CatOutrosColor
import com.example.ui.theme.CatSaudeColor
import com.example.ui.theme.CatSupermercadoColor
import com.example.ui.theme.CustomCategoryPalette
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class Despesa(
    val id: Long = 0L,
    val valor: Double,
    val categoria: String,
    val descricao: String,
    val dataMillis: Long,
    val criadoEm: Long = System.currentTimeMillis(),
    val cartaoId: Long? = null,
    val cartaoNome: String? = null,
)

data class CartaoPlafond(
    val id: Long = 0L,
    val nome: String,
    val plafond: Double,
    val limiarAlertaPct: Int = 80,
    val corIndex: Int = 0,
    val criadoEm: Long = System.currentTimeMillis(),
)

data class CartaoResumo(
    val cartao: CartaoPlafond,
    val gastoMes: Double,
) {
    val restante: Double
        get() = cartao.plafond - gastoMes

    val percentagemReal: Double
        get() = if (cartao.plafond > 0.0) (gastoMes / cartao.plafond) * 100.0 else 0.0

    val percentagemArredondada: Int
        get() = percentagemReal.toInt().coerceAtLeast(0)

    val progressoVisual: Float
        get() = if (cartao.plafond > 0.0) (gastoMes / cartao.plafond).toFloat().coerceIn(0f, 1f) else 0f

    val estaEsgotado: Boolean
        get() = cartao.plafond > 0.0 && restante <= 0.0001

    val estaEmAlerta: Boolean
        get() = !estaEsgotado && cartao.plafond > 0.0 && percentagemReal >= cartao.limiarAlertaPct
}

data class EstiloCategoria(
    val icone: ImageVector,
    val cor: Color,
)

object DespesasFormatador {

    const val CATEGORIA_TODAS = "Todas"

    val CATEGORIAS_PADRAO: List<String> = listOf(
        "Água",
        "Luz",
        "Gás",
        "Supermercado",
        "Combustível",
        "Café/Restaurante",
        "Saúde",
        "Lazer",
        "Outros",
    )

    val LIMIARES_ALERTA: List<Int> = listOf(70, 80, 90)

    private val MESES_PT = arrayOf(
        "Janeiro",
        "Fevereiro",
        "Março",
        "Abril",
        "Maio",
        "Junho",
        "Julho",
        "Agosto",
        "Setembro",
        "Outubro",
        "Novembro",
        "Dezembro",
    )

    private val LOCALE_PT = Locale.forLanguageTag("pt-PT")

    fun formatarEuros(valor: Double): String {
        val simbolos = DecimalFormatSymbols(LOCALE_PT).apply {
            decimalSeparator = ','
            groupingSeparator = ' '
        }
        val formato = DecimalFormat("#,##0.00", simbolos)
        return "${formato.format(valor)} €"
    }

    fun formatarDataPt(millis: Long): String {
        val formato = SimpleDateFormat("dd/MM/yyyy", LOCALE_PT)
        return formato.format(Date(millis))
    }

    fun formatarMesAnoPt(ano: Int, mesZeroBased: Int): String {
        val indice = mesZeroBased.coerceIn(0, 11)
        return "${MESES_PT[indice]} $ano"
    }

    fun parseValorEuro(entrada: String): Double? {
        val limpo = entrada.trim().replace(',', '.')
        if (limpo.isEmpty()) return null
        val valor = limpo.toDoubleOrNull() ?: return null
        return if (valor.isFinite() && valor > 0.0) valor else null
    }

    fun sanitizarEntradaMonetaria(atual: String, nova: String): String {
        if (nova.isEmpty()) return ""
        val filtrada = buildString {
            var separadorEncontrado = false
            var casasDecimais = 0
            for (c in nova) {
                when {
                    c.isDigit() -> {
                        if (!separadorEncontrado) {
                            if (length < 9) append(c)
                        } else if (casasDecimais < 2) {
                            append(c)
                            casasDecimais++
                        }
                    }
                    (c == ',' || c == '.') && !separadorEncontrado -> {
                        if (isEmpty()) append('0')
                        append(c)
                        separadorEncontrado = true
                    }
                }
            }
        }
        return filtrada.ifEmpty { if (nova.all { it.isWhitespace() }) "" else atual }
    }

    fun normalizarDataMeioDia(ano: Int, mesZeroBased: Int, dia: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, ano)
            set(Calendar.MONTH, mesZeroBased)
            set(Calendar.DAY_OF_MONTH, dia)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun hojeMeioDiaMillis(): Long {
        val cal = Calendar.getInstance()
        return normalizarDataMeioDia(
            ano = cal.get(Calendar.YEAR),
            mesZeroBased = cal.get(Calendar.MONTH),
            dia = cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun eHoje(millis: Long): Boolean {
        val hoje = Calendar.getInstance()
        val alvo = Calendar.getInstance().apply { timeInMillis = millis }
        return hoje.get(Calendar.YEAR) == alvo.get(Calendar.YEAR) &&
            hoje.get(Calendar.DAY_OF_YEAR) == alvo.get(Calendar.DAY_OF_YEAR)
    }

    fun corCartao(corIndex: Int): Color {
        val idx = abs(corIndex) % CustomCategoryPalette.size
        return CustomCategoryPalette[idx]
    }

    fun estiloCategoria(categoria: String): EstiloCategoria {
        return when (categoria.trim().lowercase(LOCALE_PT)) {
            "água", "agua" -> EstiloCategoria(Icons.Rounded.Home, CatAguaColor)
            "luz" -> EstiloCategoria(Icons.Rounded.Star, CatLuzColor)
            "gás", "gas" -> EstiloCategoria(Icons.Rounded.Build, CatGasColor)
            "supermercado" -> EstiloCategoria(Icons.Rounded.ShoppingCart, CatSupermercadoColor)
            "combustível", "combustivel" -> EstiloCategoria(Icons.Rounded.LocationOn, CatCombustivelColor)
            "café/restaurante", "cafe/restaurante" -> EstiloCategoria(Icons.Rounded.Favorite, CatCafeColor)
            "saúde", "saude" -> EstiloCategoria(Icons.Rounded.Add, CatSaudeColor)
            "lazer" -> EstiloCategoria(Icons.Rounded.ThumbUp, CatLazerColor)
            "outros" -> EstiloCategoria(Icons.AutoMirrored.Rounded.List, CatOutrosColor)
            else -> {
                val indiceCor = abs(categoria.lowercase(LOCALE_PT).hashCode()) % CustomCategoryPalette.size
                EstiloCategoria(Icons.Rounded.Create, CustomCategoryPalette[indiceCor])
            }
        }
    }
}

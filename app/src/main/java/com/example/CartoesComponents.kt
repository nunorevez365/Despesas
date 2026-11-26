package com.example

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.AccountBox
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CatLuzColor
import com.example.ui.theme.CustomCategoryPalette
import com.example.ui.theme.HeroAccentMint
import com.example.ui.theme.HeroGradientEndDark
import com.example.ui.theme.HeroGradientEndLight
import com.example.ui.theme.HeroGradientStartDark
import com.example.ui.theme.HeroGradientStartLight
import com.example.ui.theme.HeroTextLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyHeroTextStyle
import com.example.ui.theme.MoneyItemTextStyle
import java.util.Locale
import kotlin.math.abs

@Composable
fun EcraCartoesPlafond(
    uiState: DespesasUiState,
    precisaPermissaoNotificacao: Boolean,
    onPedirPermissaoNotificacao: () -> Unit,
    onMesAnterior: () -> Unit,
    onMesSeguinte: () -> Unit,
    onVoltarMesAtual: () -> Unit,
    onNovoCartao: () -> Unit,
    onEditarCartao: (CartaoPlafond) -> Unit,
    onAbaterNoCartao: (Long) -> Unit,
    onVerDespesasDoCartao: (Long) -> Unit,
) {
    val totalPlafond = uiState.cartoesResumos.sumOf { it.cartao.plafond }
    val totalGasto = uiState.cartoesResumos.sumOf { it.gastoMes }
    val totalRestante = totalPlafond - totalGasto

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "resumo_global_cartoes") {
                CartaoResumoGlobalPlafond(
                    ano = uiState.anoSelecionado,
                    mesZeroBased = uiState.mesSelecionado,
                    estaNoMesAtual = uiState.estaNoMesAtual,
                    totalPlafond = totalPlafond,
                    totalGasto = totalGasto,
                    totalRestante = totalRestante,
                    numCartoes = uiState.cartoesResumos.size,
                    onMesAnterior = onMesAnterior,
                    onMesSeguinte = onMesSeguinte,
                    onVoltarMesAtual = onVoltarMesAtual,
                )
            }

            if (uiState.cartoesResumos.isNotEmpty() && precisaPermissaoNotificacao) {
                item(key = "banner_notificacoes_cartoes") {
                    BannerPermissaoNotificacoes(
                        onPedirPermissaoNotificacao = onPedirPermissaoNotificacao,
                    )
                }
            }

            if (uiState.cartoesResumos.isEmpty()) {
                item(key = "cartoes_vazio_ecra") {
                    Surface(
                        onClick = onNovoCartao,
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("cards_tab_empty_state"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBox,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text = stringResource(R.string.cards_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.cards_empty_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onNovoCartao,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("cards_tab_empty_add_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.cards_new_button))
                            }
                        }
                    }
                }
            } else {
                items(
                    items = uiState.cartoesResumos,
                    key = { "full_card_${it.cartao.id}" },
                ) { resumo ->
                    CartaoPlafondDetalheCard(
                        resumo = resumo,
                        onEditar = { onEditarCartao(resumo.cartao) },
                        onAbaterGasto = { onAbaterNoCartao(resumo.cartao.id) },
                        onVerHistorico = { onVerDespesasDoCartao(resumo.cartao.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CartaoResumoGlobalPlafond(
    ano: Int,
    mesZeroBased: Int,
    estaNoMesAtual: Boolean,
    totalPlafond: Double,
    totalGasto: Double,
    totalRestante: Double,
    numCartoes: Int,
    onMesAnterior: () -> Unit,
    onMesSeguinte: () -> Unit,
    onVoltarMesAtual: () -> Unit,
) {
    val escuro = isSystemInDarkTheme()
    val gradiente = remember(escuro) {
        Brush.linearGradient(
            colors = if (escuro) {
                listOf(HeroGradientStartDark, HeroGradientEndDark)
            } else {
                listOf(HeroGradientStartLight, HeroGradientEndLight)
            },
        )
    }

    val saldoTexto = if (totalRestante < -0.005) {
        "-${DespesasFormatador.formatarEuros(abs(totalRestante))}"
    } else {
        DespesasFormatador.formatarEuros(totalRestante.coerceAtLeast(0.0))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 2.dp,
        color = Color.Transparent,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = gradiente)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onMesAnterior,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(HeroTextLight.copy(alpha = 0.12f)),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.cd_previous_month),
                        tint = HeroTextLight,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !estaNoMesAtual, onClick = onVoltarMesAtual)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = DespesasFormatador.formatarMesAnoPt(ano, mesZeroBased),
                        style = MaterialTheme.typography.titleMedium,
                        color = HeroTextLight,
                    )
                    if (!estaNoMesAtual) {
                        Text(
                            text = stringResource(R.string.summary_return_today),
                            style = MaterialTheme.typography.labelSmall,
                            color = HeroAccentMint,
                        )
                    }
                }

                IconButton(
                    onClick = onMesSeguinte,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(HeroTextLight.copy(alpha = 0.12f)),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.cd_next_month),
                        tint = HeroTextLight,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.cards_overview_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = HeroTextLight.copy(alpha = 0.78f),
                )
                Text(
                    text = saldoTexto,
                    style = MoneyHeroTextStyle,
                    color = HeroTextLight,
                    modifier = Modifier.testTag("cards_total_remaining"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = HeroTextLight.copy(alpha = 0.15f),
                ) {
                    Text(
                        text = when (numCartoes) {
                            0 -> "Sem cartões"
                            1 -> "1 cartão"
                            else -> "$numCartoes cartões"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = HeroTextLight,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }

                if (totalPlafond > 0.0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = HeroAccentMint.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = "${stringResource(R.string.cards_spent_label)}: ${DespesasFormatador.formatarEuros(totalGasto)} / ${DespesasFormatador.formatarEuros(totalPlafond)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = HeroAccentMint,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaoPlafondDetalheCard(
    resumo: CartaoResumo,
    onEditar: () -> Unit,
    onAbaterGasto: () -> Unit,
    onVerHistorico: () -> Unit,
) {
    val corDestaque = DespesasFormatador.corCartao(resumo.cartao.corIndex)
    val progressoAnimado by animateFloatAsState(
        targetValue = resumo.progressoVisual,
        animationSpec = tween(durationMillis = 350),
        label = "progresso_plafond_detalhe",
    )

    val corEstado = when {
        resumo.estaEsgotado -> MaterialTheme.colorScheme.error
        resumo.estaEmAlerta -> CatLuzColor
        else -> corDestaque
    }

    val textoEstado = when {
        resumo.estaEsgotado -> stringResource(R.string.cards_status_exhausted)
        resumo.estaEmAlerta -> stringResource(R.string.cards_status_warning)
        else -> stringResource(R.string.cards_status_ok)
    }

    val borda = when {
        resumo.estaEsgotado -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.75f))
        resumo.estaEmAlerta -> BorderStroke(1.5.dp, CatLuzColor.copy(alpha = 0.75f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = borda,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("full_card_plafond_${resumo.cartao.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(corDestaque.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBox,
                            contentDescription = null,
                            tint = corDestaque,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = resumo.cartao.nome,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(R.string.cards_alert_at_label, resumo.cartao.limiarAlertaPct),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                IconButton(
                    onClick = onEditar,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("full_edit_card_${resumo.cartao.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.cd_edit_card),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val rotuloSaldo = if (resumo.restante < -0.005) {
                        stringResource(R.string.cards_exceeded_label)
                    } else {
                        stringResource(R.string.cards_remaining_label)
                    }
                    val valorSaldoFmt = if (resumo.restante < -0.005) {
                        "-${DespesasFormatador.formatarEuros(abs(resumo.restante))}"
                    } else {
                        DespesasFormatador.formatarEuros(resumo.restante.coerceAtLeast(0.0))
                    }
                    Text(
                        text = rotuloSaldo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = valorSaldoFmt,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (resumo.estaEsgotado) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${resumo.percentagemArredondada}% usado",
                        style = MoneyItemTextStyle,
                        color = corEstado,
                    )
                    Text(
                        text = "${DespesasFormatador.formatarEuros(resumo.gastoMes)} / ${DespesasFormatador.formatarEuros(resumo.cartao.plafond)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressoAnimado)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(corEstado),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = corEstado.copy(alpha = 0.14f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (resumo.estaEsgotado || resumo.estaEmAlerta) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = corEstado,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = textoEstado,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = corEstado,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onAbaterGasto,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("spend_from_card_${resumo.cartao.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.cards_action_spend),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = onVerHistorico,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("history_card_${resumo.cartao.id}"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.List,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.cards_action_history),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerPermissaoNotificacoes(
    onPedirPermissaoNotificacao: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Notifications,
                contentDescription = stringResource(R.string.cd_notification_alert),
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.notif_permission_banner),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onPedirPermissaoNotificacao,
                modifier = Modifier.testTag("enable_notifications_button"),
            ) {
                Text(
                    text = stringResource(R.string.notif_permission_action),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun SeccaoCartoesPlafond(
    resumos: List<CartaoResumo>,
    cartaoFiltroId: Long?,
    precisaPermissaoNotificacao: Boolean,
    onPedirPermissaoNotificacao: () -> Unit,
    onNovoCartao: () -> Unit,
    onEditarCartao: (CartaoPlafond) -> Unit,
    onAlternarFiltroCartao: (Long) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.cards_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            TextButton(
                onClick = onNovoCartao,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("add_card_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.cards_new_button),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        if (resumos.isNotEmpty() && precisaPermissaoNotificacao) {
            BannerPermissaoNotificacoes(
                onPedirPermissaoNotificacao = onPedirPermissaoNotificacao,
            )
        }

        if (resumos.isEmpty()) {
            Surface(
                onClick = onNovoCartao,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("empty_cards_banner"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBox,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.cards_empty_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.cards_empty_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = resumos, key = { it.cartao.id }) { resumo ->
                    CartaoPlafondTile(
                        resumo = resumo,
                        selecionadoComoFiltro = cartaoFiltroId == resumo.cartao.id,
                        onClick = { onAlternarFiltroCartao(resumo.cartao.id) },
                        onEditar = { onEditarCartao(resumo.cartao) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CartaoPlafondTile(
    resumo: CartaoResumo,
    selecionadoComoFiltro: Boolean,
    onClick: () -> Unit,
    onEditar: () -> Unit,
) {
    val corDestaque = DespesasFormatador.corCartao(resumo.cartao.corIndex)
    val progressoAnimado by animateFloatAsState(
        targetValue = resumo.progressoVisual,
        animationSpec = tween(durationMillis = 350),
        label = "progresso_plafond",
    )

    val corEstado = when {
        resumo.estaEsgotado -> MaterialTheme.colorScheme.error
        resumo.estaEmAlerta -> CatLuzColor
        else -> corDestaque
    }

    val textoEstado = when {
        resumo.estaEsgotado -> stringResource(R.string.cards_status_exhausted)
        resumo.estaEmAlerta -> stringResource(R.string.cards_status_warning)
        else -> stringResource(R.string.cards_status_ok)
    }

    val borda = if (selecionadoComoFiltro) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else if (resumo.estaEsgotado) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
    } else if (resumo.estaEmAlerta) {
        BorderStroke(1.5.dp, CatLuzColor.copy(alpha = 0.75f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = borda,
        modifier = Modifier
            .width(256.dp)
            .testTag("card_plafond_${resumo.cartao.id}"),
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(corDestaque),
                    )
                    Text(
                        text = resumo.cartao.nome,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = onEditar,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("edit_card_${resumo.cartao.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.cd_edit_card),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val rotuloSaldo = if (resumo.restante < -0.005) {
                    stringResource(R.string.cards_exceeded_label)
                } else {
                    stringResource(R.string.cards_remaining_label)
                }
                val valorSaldoFmt = if (resumo.restante < -0.005) {
                    "-${DespesasFormatador.formatarEuros(abs(resumo.restante))}"
                } else {
                    DespesasFormatador.formatarEuros(resumo.restante.coerceAtLeast(0.0))
                }

                Text(
                    text = rotuloSaldo,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = valorSaldoFmt,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (resumo.estaEsgotado) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                Text(
                    text = "${stringResource(R.string.cards_spent_label)}: ${DespesasFormatador.formatarEuros(resumo.gastoMes)} / ${DespesasFormatador.formatarEuros(resumo.cartao.plafond)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressoAnimado)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(corEstado),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = corEstado.copy(alpha = 0.14f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (resumo.estaEsgotado || resumo.estaEmAlerta) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = corEstado,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                        Text(
                            text = textoEstado,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = corEstado,
                        )
                    }
                }

                Text(
                    text = "${resumo.percentagemArredondada}%",
                    style = MoneyItemTextStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                    color = corEstado,
                )
            }
        }
    }
}

@Composable
fun DialogoCartaoPlafond(
    cartaoParaEditar: CartaoPlafond?,
    onDismiss: () -> Unit,
    onGuardar: (id: Long, nome: String, plafond: Double, limiarPct: Int, corIndex: Int) -> Unit,
    onEliminar: ((CartaoPlafond) -> Unit)? = null,
) {
    val aEditar = cartaoParaEditar != null
    var nome by remember(cartaoParaEditar) { mutableStateOf(cartaoParaEditar?.nome ?: "") }
    var plafondTexto by remember(cartaoParaEditar) {
        mutableStateOf(
            cartaoParaEditar?.plafond?.let {
                String.format(Locale.forLanguageTag("pt-PT"), "%.2f", it)
            } ?: "",
        )
    }
    var limiarPct by remember(cartaoParaEditar) { mutableIntStateOf(cartaoParaEditar?.limiarAlertaPct ?: 80) }
    var corIndex by remember(cartaoParaEditar) { mutableIntStateOf(cartaoParaEditar?.corIndex ?: 0) }
    var erroNome by remember { mutableStateOf(false) }
    var erroPlafond by remember { mutableStateOf(false) }
    var confirmarEliminacao by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (aEditar) {
                    stringResource(R.string.dialog_card_title_edit)
                } else {
                    stringResource(R.string.dialog_card_title_new)
                },
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = {
                        nome = it
                        if (erroNome) erroNome = false
                    },
                    label = { Text(stringResource(R.string.dialog_card_name_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_card_name_placeholder)) },
                    singleLine = true,
                    isError = erroNome,
                    supportingText = if (erroNome) {
                        { Text(stringResource(R.string.dialog_card_name_error)) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_name_input"),
                )

                OutlinedTextField(
                    value = plafondTexto,
                    onValueChange = { entrada ->
                        plafondTexto = DespesasFormatador.sanitizarEntradaMonetaria(plafondTexto, entrada)
                        if (erroPlafond) erroPlafond = false
                    },
                    label = { Text(stringResource(R.string.dialog_card_plafond_label)) },
                    placeholder = { Text("200,00") },
                    trailingIcon = {
                        Text(
                            text = "€",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                    singleLine = true,
                    isError = erroPlafond,
                    supportingText = if (erroPlafond) {
                        { Text(stringResource(R.string.dialog_card_plafond_error)) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_plafond_input"),
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.dialog_card_threshold_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DespesasFormatador.LIMIARES_ALERTA.forEach { pct ->
                            FilterChip(
                                selected = limiarPct == pct,
                                onClick = { limiarPct = pct },
                                label = { Text("$pct%") },
                                leadingIcon = if (limiarPct == pct) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier.testTag("card_threshold_$pct"),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.dialog_card_color_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CustomCategoryPalette.forEachIndexed { idx, cor ->
                            val selecionada = corIndex == idx
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(cor)
                                    .then(
                                        if (selecionada) {
                                            Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .clickable { corIndex = idx }
                                    .testTag("card_color_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selecionada) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (cartaoParaEditar != null && onEliminar != null) {
                    TextButton(
                        onClick = { confirmarEliminacao = true },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        modifier = Modifier.testTag("delete_card_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.dialog_card_delete))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val nomeLimpo = nome.trim()
                    val valorPlafond = DespesasFormatador.parseValorEuro(plafondTexto)
                    erroNome = nomeLimpo.isEmpty()
                    erroPlafond = valorPlafond == null
                    if (!erroNome && valorPlafond != null) {
                        onGuardar(
                            cartaoParaEditar?.id ?: 0L,
                            nomeLimpo,
                            valorPlafond,
                            limiarPct,
                            corIndex,
                        )
                    }
                },
                modifier = Modifier.testTag("save_card_button"),
            ) {
                Text(stringResource(R.string.dialog_card_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )

    if (confirmarEliminacao && cartaoParaEditar != null && onEliminar != null) {
        AlertDialog(
            onDismissRequest = { confirmarEliminacao = false },
            title = { Text(stringResource(R.string.dialog_card_delete_title)) },
            text = { Text(stringResource(R.string.dialog_card_delete_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmarEliminacao = false
                        onEliminar(cartaoParaEditar)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("confirm_delete_card_button"),
                ) {
                    Text(stringResource(R.string.dialog_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminacao = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
}

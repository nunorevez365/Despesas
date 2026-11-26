package com.example

import android.Manifest
import android.app.Application
import android.app.DatePickerDialog
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.AccountBox
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.ui.theme.CatLuzColor
import com.example.ui.theme.DateMonoTextStyle
import com.example.ui.theme.DespesasTheme
import com.example.ui.theme.HeroAccentMint
import com.example.ui.theme.HeroGradientEndDark
import com.example.ui.theme.HeroGradientEndLight
import com.example.ui.theme.HeroGradientStartDark
import com.example.ui.theme.HeroGradientStartLight
import com.example.ui.theme.HeroTextLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyHeroTextStyle
import com.example.ui.theme.MoneyItemTextStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

data class ResumoCategoria(
    val categoria: String,
    val total: Double,
    val fracao: Float,
)

data class DespesasUiState(
    val anoSelecionado: Int = Calendar.getInstance().get(Calendar.YEAR),
    val mesSelecionado: Int = Calendar.getInstance().get(Calendar.MONTH),
    val categoriaFiltro: String = DespesasFormatador.CATEGORIA_TODAS,
    val cartaoFiltroId: Long? = null,
    val despesas: List<Despesa> = emptyList(),
    val cartoesResumos: List<CartaoResumo> = emptyList(),
    val categoriasPersonalizadas: List<String> = emptyList(),
    val totalGasto: Double = 0.0,
    val topCategorias: List<ResumoCategoria> = emptyList(),
) {
    val todasCategoriasSemFiltro: List<String>
        get() = DespesasFormatador.CATEGORIAS_PADRAO + categoriasPersonalizadas

    val filtrosDisponiveis: List<String>
        get() = listOf(DespesasFormatador.CATEGORIA_TODAS) + todasCategoriasSemFiltro

    val cartaoFiltroNome: String?
        get() = cartaoFiltroId?.let { id ->
            cartoesResumos.firstOrNull { it.cartao.id == id }?.cartao?.nome
        }

    val estaNoMesAtual: Boolean
        get() {
            val hoje = Calendar.getInstance()
            return anoSelecionado == hoje.get(Calendar.YEAR) &&
                mesSelecionado == hoje.get(Calendar.MONTH)
        }
}

class DespesasViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DatabaseHelper(application)

    private val _uiState = MutableStateFlow(DespesasUiState())
    val uiState: StateFlow<DespesasUiState> = _uiState.asStateFlow()

    init {
        carregarDados()
    }

    fun mudarMes(deltaMeses: Int) {
        val atual = _uiState.value
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, atual.anoSelecionado)
            set(Calendar.MONTH, atual.mesSelecionado)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMeses)
        }
        _uiState.update {
            it.copy(
                anoSelecionado = cal.get(Calendar.YEAR),
                mesSelecionado = cal.get(Calendar.MONTH),
            )
        }
        carregarDados()
    }

    fun voltarAoMesAtual() {
        val hoje = Calendar.getInstance()
        _uiState.update {
            it.copy(
                anoSelecionado = hoje.get(Calendar.YEAR),
                mesSelecionado = hoje.get(Calendar.MONTH),
            )
        }
        carregarDados()
    }

    fun selecionarFiltroCategoria(categoria: String) {
        _uiState.update { it.copy(categoriaFiltro = categoria) }
        carregarDados()
    }

    fun alternarFiltroCartao(cartaoId: Long) {
        _uiState.update { atual ->
            atual.copy(cartaoFiltroId = if (atual.cartaoFiltroId == cartaoId) null else cartaoId)
        }
        carregarDados()
    }

    fun definirFiltroCartao(cartaoId: Long?) {
        _uiState.update { it.copy(cartaoFiltroId = cartaoId) }
        carregarDados()
    }

    fun guardarCartao(
        id: Long,
        nome: String,
        plafond: Double,
        limiarPct: Int,
        corIndex: Int,
        onConcluido: (cartaoIdGuardado: Long) -> Unit,
    ) {
        viewModelScope.launch {
            val idFinal = withContext(Dispatchers.IO) {
                val cartao = CartaoPlafond(
                    id = id,
                    nome = nome,
                    plafond = plafond,
                    limiarAlertaPct = limiarPct,
                    corIndex = corIndex,
                )
                if (id == 0L) {
                    db.inserirCartao(cartao)
                } else {
                    db.atualizarCartao(cartao)
                    id
                }
            }
            carregarDados()
            onConcluido(idFinal)
        }
    }

    fun eliminarCartao(cartao: CartaoPlafond, onConcluido: () -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                db.eliminarCartao(cartao.id)
            }
            _uiState.update { atual ->
                if (atual.cartaoFiltroId == cartao.id) {
                    atual.copy(cartaoFiltroId = null)
                } else {
                    atual
                }
            }
            carregarDados()
            onConcluido()
        }
    }

    fun adicionarDespesa(
        valor: Double,
        categoria: String,
        descricao: String,
        dataMillis: Long,
        cartaoId: Long?,
        onConcluido: (alertaPlafond: String?) -> Unit,
    ) {
        viewModelScope.launch {
            val calDespesa = Calendar.getInstance().apply { timeInMillis = dataMillis }
            val anoDespesa = calDespesa.get(Calendar.YEAR)
            val mesDespesa = calDespesa.get(Calendar.MONTH)

            val resumoCartaoAposGuardar = withContext(Dispatchers.IO) {
                db.inserirDespesa(
                    Despesa(
                        valor = valor,
                        categoria = categoria,
                        descricao = descricao,
                        dataMillis = dataMillis,
                        cartaoId = cartaoId,
                    ),
                )
                if (cartaoId != null) {
                    db.obterResumoCartaoNoMes(cartaoId, anoDespesa, mesDespesa)
                } else {
                    null
                }
            }

            val mensagemAlerta = resumoCartaoAposGuardar?.let { resumo ->
                NotificacaoPlafondHelper.verificarENotificar(
                    context = getApplication(),
                    resumo = resumo,
                    mesAnoLabel = DespesasFormatador.formatarMesAnoPt(anoDespesa, mesDespesa),
                )
            }

            _uiState.update { estado ->
                val filtroCategoriaAjustado = if (
                    estado.categoriaFiltro != DespesasFormatador.CATEGORIA_TODAS &&
                    !estado.categoriaFiltro.equals(categoria, ignoreCase = true)
                ) {
                    DespesasFormatador.CATEGORIA_TODAS
                } else {
                    estado.categoriaFiltro
                }
                val filtroCartaoAjustado = if (
                    estado.cartaoFiltroId != null && estado.cartaoFiltroId != cartaoId
                ) {
                    null
                } else {
                    estado.cartaoFiltroId
                }
                estado.copy(
                    anoSelecionado = anoDespesa,
                    mesSelecionado = mesDespesa,
                    categoriaFiltro = filtroCategoriaAjustado,
                    cartaoFiltroId = filtroCartaoAjustado,
                )
            }
            carregarDados()
            onConcluido(mensagemAlerta)
        }
    }

    fun eliminarDespesa(despesa: Despesa, onConcluido: () -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                db.eliminarDespesa(despesa.id)
            }
            carregarDados()
            onConcluido()
        }
    }

    fun adicionarCategoriaPersonalizada(nome: String, onCriada: (String) -> Unit) {
        val limpo = nome.trim()
        if (limpo.isEmpty()) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                db.inserirCategoriaPersonalizada(limpo)
            }
            carregarDados()
            onCriada(limpo)
        }
    }

    suspend fun obterTodasDespesasParaExportacao(): List<Despesa> = withContext(Dispatchers.IO) {
        db.listarTodasDespesas()
    }

    private fun carregarDados() {
        val estadoAtual = _uiState.value
        viewModelScope.launch {
            val (lista, personalizadas, cartoes) = withContext(Dispatchers.IO) {
                val despesas = db.listarDespesasPorMes(
                    ano = estadoAtual.anoSelecionado,
                    mesZeroBased = estadoAtual.mesSelecionado,
                    categoria = estadoAtual.categoriaFiltro,
                    cartaoId = estadoAtual.cartaoFiltroId,
                )
                val cats = db.obterCategoriasPersonalizadas()
                val resumosCartoes = db.listarResumosCartoesNoMes(
                    ano = estadoAtual.anoSelecionado,
                    mesZeroBased = estadoAtual.mesSelecionado,
                )
                Triple(despesas, cats, resumosCartoes)
            }

            val total = lista.sumOf { it.valor }
            val top = if (total > 0.0) {
                lista.groupBy { it.categoria }
                    .map { (cat, itens) ->
                        val somaCat = itens.sumOf { it.valor }
                        ResumoCategoria(
                            categoria = cat,
                            total = somaCat,
                            fracao = (somaCat / total).toFloat().coerceIn(0f, 1f),
                        )
                    }
                    .sortedByDescending { it.total }
                    .take(3)
            } else {
                emptyList()
            }

            _uiState.update {
                it.copy(
                    despesas = lista,
                    cartoesResumos = cartoes,
                    categoriasPersonalizadas = personalizadas,
                    totalGasto = total,
                    topCategorias = top,
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        db.close()
    }
}

class MainActivity : ComponentActivity() {

    private val viewModel: DespesasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificacaoPlafondHelper.criarCanalNotificacoes(this)
        enableEdgeToEdge()
        setContent {
            DespesasTheme {
                DespesasScreen(viewModel = viewModel)
            }
        }
    }
}

private enum class AbaPrincipal {
    DESPESAS,
    CARTOES,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DespesasScreen(viewModel: DespesasViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var abaSelecionada by remember { mutableStateOf(AbaPrincipal.DESPESAS) }
    var mostrarFolhaRegisto by remember { mutableStateOf(false) }
    var cartaoPreSelecionadoFolha by remember { mutableStateOf<Long?>(null) }
    var despesaParaEliminar by remember { mutableStateOf<Despesa?>(null) }
    var mostrarMenuExportar by remember { mutableStateOf(false) }
    var mostrarDialogoCartao by remember { mutableStateOf(false) }
    var cartaoParaEditar by remember { mutableStateOf<CartaoPlafond?>(null) }
    var temPermissaoNotif by remember {
        mutableStateOf(NotificacaoPlafondHelper.temPermissaoNotificacoes(context))
    }

    BackHandler(enabled = abaSelecionada != AbaPrincipal.DESPESAS) {
        abaSelecionada = AbaPrincipal.DESPESAS
    }

    val launcherPermissaoNotif = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { concedida ->
        temPermissaoNotif = concedida || NotificacaoPlafondHelper.temPermissaoNotificacoes(context)
    }

    fun pedirPermissaoNotificacoesSeNecessario() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !temPermissaoNotif) {
            launcherPermissaoNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val msgGuardada = stringResource(R.string.snackbar_expense_saved)
    val msgEliminada = stringResource(R.string.snackbar_expense_deleted)
    val msgCategoriaCriada = stringResource(R.string.snackbar_category_created)
    val msgCartaoGuardado = stringResource(R.string.snackbar_card_saved)
    val msgCartaoEliminado = stringResource(R.string.snackbar_card_deleted)
    val msgExportVazio = stringResource(R.string.export_empty_message)
    val msgExportErro = stringResource(R.string.export_error_message)
    val tituloPartilha = stringResource(R.string.export_chooser_title)

    fun executarExportacao(despesas: List<Despesa>, sufixoFicheiro: String) {
        if (despesas.isEmpty()) {
            scope.launch { snackbarHostState.showSnackbar(msgExportVazio) }
            return
        }
        scope.launch {
            val ficheiro = withContext(Dispatchers.IO) {
                gerarFicheiroCsv(
                    context = context,
                    despesas = despesas,
                    sufixoFicheiro = sufixoFicheiro,
                )
            }
            if (ficheiro == null || !partilharFicheiroCsv(context, ficheiro, tituloPartilha)) {
                snackbarHostState.showSnackbar(msgExportErro)
            }
        }
    }

    val temCartaoEmAlerta = uiState.cartoesResumos.any { it.estaEmAlerta || it.estaEsgotado }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (abaSelecionada == AbaPrincipal.CARTOES) {
                                stringResource(R.string.cards_section_title)
                            } else {
                                stringResource(R.string.app_name)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.top_bar_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(
                            onClick = { mostrarMenuExportar = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("export_csv_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.cd_export_csv),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        DropdownMenu(
                            expanded = mostrarMenuExportar,
                            onDismissRequest = { mostrarMenuExportar = false },
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${stringResource(R.string.export_menu_filtered)} (${uiState.despesas.size})",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                modifier = Modifier.testTag("export_filtered_option"),
                                onClick = {
                                    mostrarMenuExportar = false
                                    val mesFmt = String.format(
                                        Locale.ROOT,
                                        "%04d_%02d",
                                        uiState.anoSelecionado,
                                        uiState.mesSelecionado + 1,
                                    )
                                    executarExportacao(uiState.despesas, "despesas_$mesFmt")
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(R.string.export_menu_all),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.DateRange,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                modifier = Modifier.testTag("export_all_option"),
                                onClick = {
                                    mostrarMenuExportar = false
                                    scope.launch {
                                        val todas = viewModel.obterTodasDespesasParaExportacao()
                                        executarExportacao(todas, "despesas_completo")
                                    }
                                },
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                NavigationBarItem(
                    selected = abaSelecionada == AbaPrincipal.DESPESAS,
                    onClick = { abaSelecionada = AbaPrincipal.DESPESAS },
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.List,
                            contentDescription = stringResource(R.string.tab_expenses),
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_expenses),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    modifier = Modifier.testTag("nav_tab_expenses"),
                )
                NavigationBarItem(
                    selected = abaSelecionada == AbaPrincipal.CARTOES,
                    onClick = { abaSelecionada = AbaPrincipal.CARTOES },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (temCartaoEmAlerta) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.error,
                                    )
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBox,
                                contentDescription = stringResource(R.string.tab_cards),
                            )
                        }
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_cards),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    modifier = Modifier.testTag("nav_tab_cards"),
                )
            }
        },
        floatingActionButton = {
            if (abaSelecionada == AbaPrincipal.CARTOES) {
                ExtendedFloatingActionButton(
                    onClick = {
                        cartaoParaEditar = null
                        mostrarDialogoCartao = true
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cards_new_button),
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.cards_new_button),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("add_card_fab"),
                )
            } else {
                ExtendedFloatingActionButton(
                    onClick = {
                        cartaoPreSelecionadoFolha = uiState.cartaoFiltroId
                        mostrarFolhaRegisto = true
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_add_expense),
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.fab_new_expense),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("add_expense_fab"),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (abaSelecionada == AbaPrincipal.CARTOES) {
                EcraCartoesPlafond(
                    uiState = uiState,
                    precisaPermissaoNotificacao = !temPermissaoNotif,
                    onPedirPermissaoNotificacao = { pedirPermissaoNotificacoesSeNecessario() },
                    onMesAnterior = { viewModel.mudarMes(-1) },
                    onMesSeguinte = { viewModel.mudarMes(1) },
                    onVoltarMesAtual = { viewModel.voltarAoMesAtual() },
                    onNovoCartao = {
                        cartaoParaEditar = null
                        mostrarDialogoCartao = true
                    },
                    onEditarCartao = { cartao ->
                        cartaoParaEditar = cartao
                        mostrarDialogoCartao = true
                    },
                    onAbaterNoCartao = { cartaoId ->
                        cartaoPreSelecionadoFolha = cartaoId
                        mostrarFolhaRegisto = true
                    },
                    onVerDespesasDoCartao = { cartaoId ->
                        viewModel.definirFiltroCartao(cartaoId)
                        abaSelecionada = AbaPrincipal.DESPESAS
                    },
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "cartao_resumo") {
                        CartaoResumoMensal(
                            uiState = uiState,
                            onMesAnterior = { viewModel.mudarMes(-1) },
                            onMesSeguinte = { viewModel.mudarMes(1) },
                            onVoltarMesAtual = { viewModel.voltarAoMesAtual() },
                        )
                    }

                    item(key = "seccao_cartoes_plafond") {
                        SeccaoCartoesPlafond(
                            resumos = uiState.cartoesResumos,
                            cartaoFiltroId = uiState.cartaoFiltroId,
                            precisaPermissaoNotificacao = !temPermissaoNotif,
                            onPedirPermissaoNotificacao = { pedirPermissaoNotificacoesSeNecessario() },
                            onNovoCartao = {
                                cartaoParaEditar = null
                                mostrarDialogoCartao = true
                            },
                            onEditarCartao = { cartao ->
                                cartaoParaEditar = cartao
                                mostrarDialogoCartao = true
                            },
                            onAlternarFiltroCartao = { id -> viewModel.alternarFiltroCartao(id) },
                        )
                    }

                    item(key = "barra_filtros") {
                        BarraFiltrosCategoria(
                            categorias = uiState.filtrosDisponiveis,
                            categoriaSelecionada = uiState.categoriaFiltro,
                            onSelecionarCategoria = { viewModel.selecionarFiltroCategoria(it) },
                        )
                    }

                    if (uiState.despesas.isEmpty()) {
                        item(key = "estado_vazio") {
                            CartaoEstadoVazio(
                                temFiltroAtivo = uiState.categoriaFiltro != DespesasFormatador.CATEGORIA_TODAS ||
                                    uiState.cartaoFiltroNome != null,
                                categoriaFiltro = listOfNotNull(
                                    uiState.categoriaFiltro.takeIf { it != DespesasFormatador.CATEGORIA_TODAS },
                                    uiState.cartaoFiltroNome,
                                ).joinToString(" • "),
                            )
                        }
                    } else {
                        items(
                            items = uiState.despesas,
                            key = { it.id },
                        ) { despesa ->
                            DespesaItemCard(
                                despesa = despesa,
                                onPedirEliminacao = { despesaParaEliminar = despesa },
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarFolhaRegisto) {
        RegistoRapidoBottomSheet(
            categorias = uiState.todasCategoriasSemFiltro,
            categoriaInicial = uiState.categoriaFiltro.takeIf {
                it != DespesasFormatador.CATEGORIA_TODAS
            } ?: DespesasFormatador.CATEGORIAS_PADRAO.first(),
            cartoesResumos = uiState.cartoesResumos,
            cartaoInicialId = cartaoPreSelecionadoFolha,
            onDismiss = { mostrarFolhaRegisto = false },
            onCriarCategoria = { novaCat, onPronta ->
                viewModel.adicionarCategoriaPersonalizada(novaCat) { criada ->
                    onPronta(criada)
                    scope.launch { snackbarHostState.showSnackbar("$msgCategoriaCriada: $criada") }
                }
            },
            onCriarCartao = { nome, plafond, limiarPct, corIndex, onPronto ->
                viewModel.guardarCartao(0L, nome, plafond, limiarPct, corIndex) { idCriado ->
                    pedirPermissaoNotificacoesSeNecessario()
                    if (idCriado > 0L) onPronto(idCriado)
                    scope.launch { snackbarHostState.showSnackbar(msgCartaoGuardado) }
                }
            },
            onGuardar = { valor, categoria, descricao, dataMillis, cartaoId ->
                viewModel.adicionarDespesa(
                    valor = valor,
                    categoria = categoria,
                    descricao = descricao,
                    dataMillis = dataMillis,
                    cartaoId = cartaoId,
                ) { alertaPlafond ->
                    mostrarFolhaRegisto = false
                    scope.launch {
                        if (alertaPlafond != null) {
                            snackbarHostState.showSnackbar(
                                message = alertaPlafond,
                                duration = SnackbarDuration.Long,
                            )
                        } else {
                            snackbarHostState.showSnackbar(msgGuardada)
                        }
                    }
                }
            },
        )
    }

    if (mostrarDialogoCartao) {
        DialogoCartaoPlafond(
            cartaoParaEditar = cartaoParaEditar,
            onDismiss = {
                mostrarDialogoCartao = false
                cartaoParaEditar = null
            },
            onGuardar = { id, nome, plafond, limiarPct, corIndex ->
                viewModel.guardarCartao(id, nome, plafond, limiarPct, corIndex) { _ ->
                    mostrarDialogoCartao = false
                    cartaoParaEditar = null
                    pedirPermissaoNotificacoesSeNecessario()
                    scope.launch { snackbarHostState.showSnackbar(msgCartaoGuardado) }
                }
            },
            onEliminar = if (cartaoParaEditar != null) {
                { cartao ->
                    viewModel.eliminarCartao(cartao) {
                        mostrarDialogoCartao = false
                        cartaoParaEditar = null
                        scope.launch { snackbarHostState.showSnackbar(msgCartaoEliminado) }
                    }
                }
            } else {
                null
            },
        )
    }

    despesaParaEliminar?.let { alvo ->
        AlertDialog(
            onDismissRequest = { despesaParaEliminar = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.dialog_delete_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                val tituloDespesa = alvo.descricao.ifBlank { alvo.categoria }
                Text(
                    text = "$tituloDespesa (${DespesasFormatador.formatarEuros(alvo.valor)}) em ${DespesasFormatador.formatarDataPt(alvo.dataMillis)} será removida permanentemente.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarDespesa(alvo) {
                            despesaParaEliminar = null
                            scope.launch { snackbarHostState.showSnackbar(msgEliminada) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("confirm_delete_button"),
                ) {
                    Text(stringResource(R.string.dialog_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { despesaParaEliminar = null },
                    modifier = Modifier.testTag("cancel_delete_button"),
                ) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
}

@Composable
private fun CartaoResumoMensal(
    uiState: DespesasUiState,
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

    val contagem = uiState.despesas.size
    val textoRegistos = when (contagem) {
        0 -> "Sem registos"
        1 -> "1 registo"
        else -> "$contagem registos"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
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
                        .background(HeroTextLight.copy(alpha = 0.12f))
                        .testTag("prev_month_button"),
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
                        .clickable(enabled = !uiState.estaNoMesAtual, onClick = onVoltarMesAtual)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("month_label_button"),
                ) {
                    Text(
                        text = DespesasFormatador.formatarMesAnoPt(
                            ano = uiState.anoSelecionado,
                            mesZeroBased = uiState.mesSelecionado,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = HeroTextLight,
                    )
                    if (!uiState.estaNoMesAtual) {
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
                        .background(HeroTextLight.copy(alpha = 0.12f))
                        .testTag("next_month_button"),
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
                    text = if (uiState.categoriaFiltro == DespesasFormatador.CATEGORIA_TODAS) {
                        stringResource(R.string.summary_total_label)
                    } else {
                        "${stringResource(R.string.summary_total_label)} • ${uiState.categoriaFiltro}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = HeroTextLight.copy(alpha = 0.78f),
                )
                Text(
                    text = DespesasFormatador.formatarEuros(uiState.totalGasto),
                    style = MoneyHeroTextStyle,
                    color = HeroTextLight,
                    modifier = Modifier.testTag("monthly_total_amount"),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = HeroTextLight.copy(alpha = 0.15f),
                ) {
                    Text(
                        text = textoRegistos,
                        style = MaterialTheme.typography.labelMedium,
                        color = HeroTextLight,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                            .testTag("monthly_records_count"),
                    )
                }

                if (uiState.categoriaFiltro != DespesasFormatador.CATEGORIA_TODAS) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = HeroAccentMint.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = uiState.categoriaFiltro,
                            style = MaterialTheme.typography.labelMedium,
                            color = HeroAccentMint,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }

                uiState.cartaoFiltroNome?.let { nomeCartao ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = HeroAccentMint.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = nomeCartao,
                            style = MaterialTheme.typography.labelMedium,
                            color = HeroAccentMint,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.topCategorias.isNotEmpty() &&
                    uiState.categoriaFiltro == DespesasFormatador.CATEGORIA_TODAS,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(HeroTextLight.copy(alpha = 0.14f)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        uiState.topCategorias.forEach { resumo ->
                            val estilo = DespesasFormatador.estiloCategoria(resumo.categoria)
                            Box(
                                modifier = Modifier
                                    .weight(resumo.fracao.coerceAtLeast(0.06f))
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(estilo.cor),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        uiState.topCategorias.forEach { resumo ->
                            val estilo = DespesasFormatador.estiloCategoria(resumo.categoria)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.weight(1f, fill = false),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(estilo.cor),
                                )
                                Text(
                                    text = resumo.categoria,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HeroTextLight.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarraFiltrosCategoria(
    categorias: List<String>,
    categoriaSelecionada: String,
    onSelecionarCategoria: (String) -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
    ) {
        items(items = categorias, key = { it }) { categoria ->
            val selecionada = categoria == categoriaSelecionada
            FilterChip(
                selected = selecionada,
                onClick = { onSelecionarCategoria(categoria) },
                label = {
                    Text(
                        text = categoria,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                leadingIcon = if (selecionada) {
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
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selecionada,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.testTag("filter_chip_$categoria"),
            )
        }
    }
}

@Composable
private fun DespesaItemCard(
    despesa: Despesa,
    onPedirEliminacao: () -> Unit,
) {
    val estilo = remember(despesa.categoria) {
        DespesasFormatador.estiloCategoria(despesa.categoria)
    }
    val tituloPrincipal = despesa.descricao.ifBlank { despesa.categoria }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("expense_item_${despesa.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(estilo.cor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = estilo.icone,
                    contentDescription = despesa.categoria,
                    tint = estilo.cor,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = tituloPrincipal,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(estilo.cor),
                    )
                    Text(
                        text = despesa.categoria,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                    Text(
                        text = DespesasFormatador.formatarDataPt(despesa.dataMillis),
                        style = DateMonoTextStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                despesa.cartaoNome?.let { nomeCartao ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                    ) {
                        Text(
                            text = nomeCartao,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = DespesasFormatador.formatarEuros(despesa.valor),
                    style = MoneyItemTextStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = onPedirEliminacao,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_expense_${despesa.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.cd_delete_expense),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CartaoEstadoVazio(
    temFiltroAtivo: Boolean,
    categoriaFiltro: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .testTag("empty_state_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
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
                    imageVector = Icons.Rounded.ShoppingCart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = if (temFiltroAtivo) {
                    "${stringResource(R.string.empty_title_filter)} ($categoriaFiltro)"
                } else {
                    stringResource(R.string.empty_title_month)
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RegistoRapidoBottomSheet(
    categorias: List<String>,
    categoriaInicial: String,
    cartoesResumos: List<CartaoResumo>,
    cartaoInicialId: Long?,
    onDismiss: () -> Unit,
    onCriarCategoria: (String, (String) -> Unit) -> Unit,
    onCriarCartao: (nome: String, plafond: Double, limiarPct: Int, corIndex: Int, onPronto: (Long) -> Unit) -> Unit,
    onGuardar: (valor: Double, categoria: String, descricao: String, dataMillis: Long, cartaoId: Long?) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    var valorTexto by remember { mutableStateOf("") }
    var erroValor by remember { mutableStateOf(false) }
    var categoriaSelecionada by remember { mutableStateOf(categoriaInicial) }
    var cartaoSelecionadoId by remember { mutableStateOf(cartaoInicialId) }
    var descricaoTexto by remember { mutableStateOf("") }
    var dataSelecionadaMillis by remember { mutableLongStateOf(DespesasFormatador.hojeMeioDiaMillis()) }
    var mostrarDialogoNovaCategoria by remember { mutableStateOf(false) }
    var mostrarDialogoNovoCartao by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(160)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    fun tentarGuardar() {
        val valor = DespesasFormatador.parseValorEuro(valorTexto)
        if (valor == null) {
            erroValor = true
            focusRequester.requestFocus()
            return
        }
        onGuardar(valor, categoriaSelecionada, descricaoTexto.trim(), dataSelecionadaMillis, cartaoSelecionadoId)
    }

    fun abrirSeletorData() {
        val cal = Calendar.getInstance().apply { timeInMillis = dataSelecionadaMillis }
        DatePickerDialog(
            context,
            { _, ano, mes, dia ->
                dataSelecionadaMillis = DespesasFormatador.normalizarDataMeioDia(ano, mes, dia)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedTextField(
                value = valorTexto,
                onValueChange = { entrada ->
                    valorTexto = DespesasFormatador.sanitizarEntradaMonetaria(valorTexto, entrada)
                    if (erroValor) erroValor = false
                },
                label = { Text(stringResource(R.string.sheet_amount_label)) },
                placeholder = {
                    Text(
                        text = stringResource(R.string.sheet_amount_placeholder),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 26.sp,
                    )
                },
                trailingIcon = {
                    Text(
                        text = "€",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                },
                isError = erroValor,
                supportingText = if (erroValor) {
                    { Text(stringResource(R.string.sheet_amount_error)) }
                } else {
                    null
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .testTag("amount_input"),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.sheet_category_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    categorias.forEach { cat ->
                        val selecionada = cat == categoriaSelecionada
                        val estilo = DespesasFormatador.estiloCategoria(cat)
                        FilterChip(
                            selected = selecionada,
                            onClick = { categoriaSelecionada = cat },
                            label = {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (selecionada) Icons.Rounded.Check else estilo.icone,
                                    contentDescription = null,
                                    tint = if (selecionada) MaterialTheme.colorScheme.onPrimaryContainer else estilo.cor,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.testTag("sheet_category_$cat"),
                        )
                    }

                    AssistChip(
                        onClick = { mostrarDialogoNovaCategoria = true },
                        label = {
                            Text(
                                text = stringResource(R.string.sheet_new_category),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            labelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ),
                        border = null,
                        modifier = Modifier.testTag("new_category_chip"),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.sheet_card_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "sem_cartao") {
                        val selecionado = cartaoSelecionadoId == null
                        FilterChip(
                            selected = selecionado,
                            onClick = { cartaoSelecionadoId = null },
                            label = {
                                Text(
                                    text = stringResource(R.string.sheet_card_none),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            leadingIcon = if (selecionado) {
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
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("sheet_card_none"),
                        )
                    }

                    items(items = cartoesResumos, key = { it.cartao.id }) { resumo ->
                        val selecionado = cartaoSelecionadoId == resumo.cartao.id
                        val corCartao = DespesasFormatador.corCartao(resumo.cartao.corIndex)
                        FilterChip(
                            selected = selecionado,
                            onClick = { cartaoSelecionadoId = resumo.cartao.id },
                            label = {
                                val saldoFmt = DespesasFormatador.formatarEuros(resumo.restante.coerceAtLeast(0.0))
                                Text(
                                    text = "${resumo.cartao.nome} ($saldoFmt)",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            leadingIcon = {
                                if (selecionado) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(corCartao),
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.testTag("sheet_card_${resumo.cartao.id}"),
                        )
                    }

                    item(key = "novo_cartao_chip") {
                        AssistChip(
                            onClick = { mostrarDialogoNovoCartao = true },
                            label = {
                                Text(
                                    text = stringResource(R.string.sheet_new_card_chip),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                labelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            ),
                            border = null,
                            modifier = Modifier.testTag("sheet_new_card_chip"),
                        )
                    }
                }

                val resumoSelecionado = cartoesResumos.firstOrNull { it.cartao.id == cartaoSelecionadoId }
                val valorInserido = DespesasFormatador.parseValorEuro(valorTexto) ?: 0.0
                if (resumoSelecionado != null && valorInserido > 0.0) {
                    val novoGasto = resumoSelecionado.gastoMes + valorInserido
                    val novoRestante = resumoSelecionado.cartao.plafond - novoGasto
                    val novaPct = if (resumoSelecionado.cartao.plafond > 0.0) {
                        (novoGasto / resumoSelecionado.cartao.plafond) * 100.0
                    } else {
                        0.0
                    }
                    val corAviso = when {
                        novoRestante <= 0.0001 -> MaterialTheme.colorScheme.error
                        novaPct >= resumoSelecionado.cartao.limiarAlertaPct -> CatLuzColor
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val textoPrevisao = if (novoRestante < -0.005) {
                        "Excede o plafond em ${DespesasFormatador.formatarEuros(abs(novoRestante))} (${novaPct.toInt()}%)"
                    } else {
                        "Após esta despesa: restam ${DespesasFormatador.formatarEuros(novoRestante.coerceAtLeast(0.0))} (${novaPct.toInt()}% usado)"
                    }
                    Text(
                        text = textoPrevisao,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = corAviso,
                        modifier = Modifier.testTag("sheet_card_preview"),
                    )
                }
            }

            OutlinedTextField(
                value = descricaoTexto,
                onValueChange = { descricaoTexto = it },
                label = { Text(stringResource(R.string.sheet_note_label)) },
                placeholder = { Text(stringResource(R.string.sheet_note_placeholder)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { tentarGuardar() },
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_input"),
            )

            Surface(
                onClick = { abrirSeletorData() },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("date_picker_button"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DateRange,
                            contentDescription = stringResource(R.string.cd_select_date),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.sheet_date_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (DespesasFormatador.eHoje(dataSelecionadaMillis)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "Hoje",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Text(
                            text = DespesasFormatador.formatarDataPt(dataSelecionadaMillis),
                            style = MoneyItemTextStyle,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Button(
                onClick = { tentarGuardar() },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_expense_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.sheet_save_button),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }

    if (mostrarDialogoNovaCategoria) {
        DialogoNovaCategoria(
            onDismiss = { mostrarDialogoNovaCategoria = false },
            onConfirmar = { novaCategoria ->
                mostrarDialogoNovaCategoria = false
                onCriarCategoria(novaCategoria) { criada ->
                    categoriaSelecionada = criada
                }
            },
        )
    }

    if (mostrarDialogoNovoCartao) {
        DialogoCartaoPlafond(
            cartaoParaEditar = null,
            onDismiss = { mostrarDialogoNovoCartao = false },
            onGuardar = { _, nome, plafond, limiarPct, corIndex ->
                mostrarDialogoNovoCartao = false
                onCriarCartao(nome, plafond, limiarPct, corIndex) { idCriado ->
                    cartaoSelecionadoId = idCriado
                }
            },
        )
    }
}

@Composable
private fun DialogoNovaCategoria(
    onDismiss: () -> Unit,
    onConfirmar: (String) -> Unit,
) {
    var nomeCategoria by remember { mutableStateOf("") }
    var erroNome by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_new_category_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            OutlinedTextField(
                value = nomeCategoria,
                onValueChange = {
                    nomeCategoria = it
                    if (erroNome) erroNome = false
                },
                label = { Text(stringResource(R.string.dialog_new_category_hint)) },
                singleLine = true,
                isError = erroNome,
                supportingText = if (erroNome) {
                    { Text(stringResource(R.string.dialog_new_category_error)) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_category_input"),
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val limpo = nomeCategoria.trim()
                    if (limpo.isEmpty() || limpo.equals(DespesasFormatador.CATEGORIA_TODAS, ignoreCase = true)) {
                        erroNome = true
                    } else {
                        onConfirmar(limpo)
                    }
                },
                modifier = Modifier.testTag("confirm_new_category_button"),
            ) {
                Text(stringResource(R.string.dialog_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

private fun escaparCelulaCsv(valor: String): String {
    val seguro = if (valor.isNotEmpty() && valor[0] in charArrayOf('=', '+', '-', '@')) {
        "'$valor"
    } else {
        valor
    }
    val escapado = seguro.replace("\"", "\"\"")
    return if (escapado.contains(';') || escapado.contains('"') || escapado.contains('\n') || escapado.contains('\r')) {
        "\"$escapado\""
    } else {
        escapado
    }
}

private fun gerarFicheiroCsv(
    context: Context,
    despesas: List<Despesa>,
    sufixoFicheiro: String,
): File? {
    return try {
        val ficheiro = File(context.cacheDir, "${sufixoFicheiro}.csv")
        OutputStreamWriter(FileOutputStream(ficheiro), StandardCharsets.UTF_8).use { writer ->
            // UTF-8 BOM para compatibilidade direta com Excel e acentos portugueses
            writer.write("\uFEFF")
            writer.write("Data;Categoria;Cartão;Descrição;Valor (€)\n")
            despesas.forEach { d ->
                val data = DespesasFormatador.formatarDataPt(d.dataMillis)
                val categoria = escaparCelulaCsv(d.categoria)
                val cartao = escaparCelulaCsv(d.cartaoNome ?: "")
                val descricao = escaparCelulaCsv(d.descricao)
                val valorPt = String.format(Locale.forLanguageTag("pt-PT"), "%.2f", d.valor)
                writer.write("$data;$categoria;$cartao;$descricao;$valorPt\n")
            }
        }
        ficheiro
    } catch (_: Exception) {
        null
    }
}

private fun partilharFicheiroCsv(
    context: Context,
    ficheiro: File,
    tituloPartilha: String,
): Boolean {
    return try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            ficheiro,
        )

        val intentPartilha = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, tituloPartilha)
            clipData = ClipData.newRawUri(tituloPartilha, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intentPartilha, tituloPartilha).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
        true
    } catch (_: Exception) {
        false
    }
}

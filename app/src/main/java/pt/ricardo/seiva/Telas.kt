package pt.ricardo.seiva

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val PT = Locale("pt", "PT")
private val FORMATO_LONGO = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", PT)
private val FORMATO_CURTO = DateTimeFormatter.ofPattern("d MMM", PT)

private fun String.maiuscula() = replaceFirstChar { it.titlecase(PT) }
fun LocalDate.longo(): String = format(FORMATO_LONGO).maiuscula()
fun LocalDate.curto(): String = format(FORMATO_CURTO)

/** Os cartões encolhem um pouco ao toque. Só isso. */
@Composable
internal fun Modifier.escalaAoPremir(fonte: MutableInteractionSource, reduzido: Boolean): Modifier {
    val premido by fonte.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (premido && !reduzido) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "escala"
    )
    return graphicsLayer { scaleX = escala; scaleY = escala }
}

@Composable
internal fun EtiquetaTema(item: Item) {
    val c = item.tema.cores(isSystemInDarkTheme())
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(c.forte)
        )
        Text(
            item.tema.nome + if (item.exemplo) " · exemplo" else "",
            color = c.forte,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
internal fun Cabecalho(titulo: String, subtitulo: String, acao: (@Composable () -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 20.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        acao?.invoke()
    }
}

@Composable
internal fun EstadoVazio(titulo: String, texto: String, botao: (@Composable () -> Unit)? = null) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.Eco, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text(titulo, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            texto,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (botao != null) {
            Spacer(Modifier.height(20.dp))
            botao()
        }
    }
}

// ───────────────────────── HOJE ─────────────────────────

@Composable
fun EcraHoje(
    dia: LocalDate?,
    hoje: LocalDate,
    itens: List<Item>,
    lidos: Set<String>,
    aAtualizar: Boolean,
    onAbrir: (Item) -> Unit,
    onAtualizar: () -> Unit,
    reduzido: Boolean
) {
    Column(Modifier.fillMaxSize()) {
        Cabecalho(
            titulo = "Hoje",
            subtitulo = if (aAtualizar) "A procurar novidades…" else hoje.longo(),
            acao = {
                IconButton(onClick = onAtualizar, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Procurar novidades")
                }
            }
        )
        if (itens.isEmpty()) {
            EstadoVazio(
                "Ainda não chegou nada.",
                "Quando houver novidades de Biologia Vegetal, aparecem aqui, no máximo três por dia.",
                botao = { Button(onClick = onAtualizar) { Text("Procurar agora") } }
            )
            return@Column
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (dia != null && dia != hoje) {
                item(key = "aviso") {
                    Text(
                        "Estas são as últimas novidades, de ${dia.curto()}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
            items(itens, key = { it.id }) { item ->
                CartaoNovidade(item, item.id in lidos, reduzido) { onAbrir(item) }
            }
        }
    }
}

@Composable
private fun CartaoNovidade(item: Item, lido: Boolean, reduzido: Boolean, onClick: () -> Unit) {
    val fonte = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = fonte,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier
            .fillMaxWidth()
            .escalaAoPremir(fonte, reduzido)
    ) {
        Column(Modifier.padding(12.dp)) {
            CartaoVisual(item, grande = false)
            Column(Modifier.padding(horizontal = 8.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { EtiquetaTema(item) }
                    if (lido) {
                        Icon(Icons.Filled.Check, contentDescription = "Já abriste", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(item.titulo, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                if (item.resumo.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(item.resumo, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ───────────────────────── ARQUIVO ─────────────────────────

private fun Semana.titulo(hoje: LocalDate): String {
    val esta = Semanas.inicioDe(hoje)
    return when (inicio) {
        esta -> "Esta semana"
        esta.minusWeeks(1) -> "Semana passada"
        else -> "${inicio.curto()} a ${fim.curto()}"
    }
}

@Composable
private fun LinhaNovidade(item: Item, lido: Boolean, mostrarData: Boolean, onAbrir: () -> Unit) {
    val c = item.tema.cores(isSystemInDarkTheme())
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onAbrir)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(c.forte)
        )
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(item.titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(
                if (mostrarData) "${item.tema.nome} · ${item.data.curto()}" else item.tema.nome,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (lido) {
            Icon(Icons.Filled.Check, contentDescription = "Já abriste", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcraArquivo(
    todos: List<Item>,
    arquivo: List<Item>,
    hoje: LocalDate,
    lidos: Set<String>,
    onAbrir: (Item) -> Unit
) {
    var consulta by rememberSaveable { mutableStateOf("") }
    var temaChave by rememberSaveable { mutableStateOf("") }
    var viradas by rememberSaveable { mutableStateOf("") }   // semanas em que a pessoa trocou aberta/fechada
    val foco = LocalFocusManager.current
    val tema = Tema.entries.firstOrNull { it.chave == temaChave }
    val aProcurar = consulta.isNotBlank() || tema != null

    Column(Modifier.fillMaxSize()) {
        Cabecalho("Arquivo", "Tudo o que já chegou, arrumado por semana.")
        OutlinedTextField(
            value = consulta,
            onValueChange = { consulta = it },
            singleLine = true,
            placeholder = { Text("Procurar, por exemplo estomas") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (consulta.isNotBlank()) {
                    IconButton(onClick = { consulta = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Limpar a pesquisa")
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { foco.clearFocus() }),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Row(
            Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Tema.entries.forEach { t ->
                FilterChip(
                    selected = tema == t,
                    onClick = { temaChave = if (tema == t) "" else t.chave },
                    label = { Text(t.nome) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        if (aProcurar) {
            val achados = remember(todos, consulta, tema) { Pesquisa.filtrar(todos, consulta, tema) }
            if (achados.isEmpty()) {
                EstadoVazio("Não encontrei nada.", "Experimenta uma palavra mais curta ou sem acentos, ou tira o filtro do tema.")
                return@Column
            }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)) {
                item(key = "contagem") {
                    Text(
                        if (achados.size == 1) "1 resultado" else "${achados.size} resultados",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp)
                    )
                }
                items(achados, key = { it.id }) { item ->
                    LinhaNovidade(item, item.id in lidos, mostrarData = true) { onAbrir(item) }
                }
            }
            return@Column
        }

        if (arquivo.isEmpty()) {
            EstadoVazio("O arquivo está vazio.", "As novidades de dias anteriores ficam aqui, arrumadas por semana, para quando apetecer.")
            return@Column
        }
        val semanas = remember(arquivo) { Semanas.agrupar(arquivo) }
        val estaSemana = Semanas.inicioDe(hoje)
        val viradasLista = viradas.split(",").filter { it.isNotBlank() }.toSet()
        LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)) {
            semanas.forEach { semana ->
                val chave = semana.inicio.toString()
                // A semana corrente começa aberta. As anteriores já foram arrumadas e começam fechadas.
                val aberta = (semana.inicio == estaSemana) != (chave in viradasLista)
                item(key = "semana-$chave") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable(role = Role.Button) {
                                viradas = (if (chave in viradasLista) viradasLista - chave else viradasLista + chave).joinToString(",")
                            }
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(semana.titulo(hoje), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                            Text(
                                if (semana.itens.size == 1) "1 novidade" else "${semana.itens.size} novidades",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            if (aberta) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (aberta) "Fechar a semana" else "Abrir a semana",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (aberta) {
                    items(semana.itens, key = { it.id }) { item ->
                        LinhaNovidade(item, item.id in lidos, mostrarData = true) { onAbrir(item) }
                    }
                }
            }
        }
    }
}

val ICONE_HOJE = Icons.Filled.Eco
val ICONE_NOTAS = Icons.Filled.EditNote
val ICONE_ARQUIVO = Icons.Filled.History

package pt.ricardo.seiva

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId

private fun Long.paraData() = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

// ───────────────────────── DIÁLOGOS ─────────────────────────

/** Escolher um caderno existente ou criar um novo ali mesmo. */
@Composable
fun EscolherCaderno(
    titulo: String,
    cadernos: List<Caderno>,
    atual: String?,
    onEscolher: (String) -> Unit,
    onNovo: (String) -> Unit,
    onFechar: () -> Unit
) {
    var novo by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(titulo) },
        text = {
            Column {
                cadernos.forEach { c ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable(role = Role.Button) { onEscolher(c.id) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                        Text(c.nome, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(start = 12.dp))
                        if (c.id == atual) Icon(Icons.Filled.Check, contentDescription = "Caderno actual", modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = novo,
                    onValueChange = { novo = it },
                    singleLine = true,
                    label = { Text("Novo caderno") },
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { onNovo(novo) }, enabled = novo.isNotBlank(), modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Criar e usar")
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onFechar) { Text("Cancelar") } }
    )
}

@Composable
private fun DialogoNome(titulo: String, inicial: String, botao: String, onConfirmar: (String) -> Unit, onFechar: () -> Unit) {
    var nome by remember { mutableStateOf(inicial) }
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(titulo) },
        text = {
            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it },
                singleLine = true,
                label = { Text("Nome do caderno") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { TextButton(onClick = { onConfirmar(nome) }, enabled = nome.isNotBlank()) { Text(botao) } },
        dismissButton = { TextButton(onClick = onFechar) { Text("Cancelar") } }
    )
}

@Composable
private fun DialogoConfirmar(titulo: String, texto: String, botao: String, onConfirmar: () -> Unit, onFechar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(titulo) },
        text = { Text(texto, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = { TextButton(onClick = onConfirmar) { Text(botao) } },
        dismissButton = { TextButton(onClick = onFechar) { Text("Cancelar") } }
    )
}

// ───────────────────────── LISTA DE NOTAS ─────────────────────────

@Composable
private fun LinhaNota(nota: Nota, caderno: String?, onAbrir: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onAbrir)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(
            nota.titulo.ifBlank { "Sem título" },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (nota.excerto.isNotBlank()) {
            Text(
                nota.excerto,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            listOfNotNull(caderno, nota.editada.paraData().curto()).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EcraNotas(
    caderneta: Caderneta,
    cadernoAberto: String,
    onAbrirCaderno: (String) -> Unit,
    onCriarCaderno: (String) -> Unit,
    onRenomear: (String, String) -> Unit,
    onApagarCaderno: (String) -> Unit,
    onNovaNota: (String) -> Unit,
    onAbrirNota: (String) -> Unit
) {
    val caderno = caderneta.caderno(cadernoAberto)
    if (caderno != null) {
        EcraCaderno(caderneta, caderno, { onAbrirCaderno("") }, onRenomear, onApagarCaderno, onNovaNota, onAbrirNota)
        return
    }
    var consulta by rememberSaveable { mutableStateOf("") }
    var novo by remember { mutableStateOf(false) }
    val foco = LocalFocusManager.current
    Column(Modifier.fillMaxSize()) {
        Cabecalho("Notas", "Os teus cadernos de ideias.")
        OutlinedTextField(
            value = consulta,
            onValueChange = { consulta = it },
            singleLine = true,
            placeholder = { Text("Procurar nas notas") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (consulta.isNotBlank()) {
                    IconButton(onClick = { consulta = "" }) { Icon(Icons.Filled.Close, contentDescription = "Limpar a pesquisa") }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { foco.clearFocus() }),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))
        if (consulta.isNotBlank()) {
            val achadas = remember(caderneta, consulta) { Pesquisa.filtrarNotas(caderneta.notas, consulta) }
            if (achadas.isEmpty()) {
                EstadoVazio("Não encontrei nada.", "Experimenta uma palavra mais curta ou sem acentos.")
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(achadas, key = { it.id }) { n ->
                        LinhaNota(n, caderneta.caderno(n.cadernoId)?.nome) { onAbrirNota(n.id) }
                    }
                }
            }
            return@Column
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(caderneta.cadernos, key = { it.id }) { c ->
                val n = caderneta.notasDe(c.id).size
                Card(
                    onClick = { onAbrirCaderno(c.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(Modifier.weight(1f).padding(start = 14.dp)) {
                            Text(c.nome, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                if (n == 1) "1 nota" else "$n notas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item(key = "novo") {
                TextButton(onClick = { novo = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("  Novo caderno")
                }
            }
        }
    }
    if (novo) {
        DialogoNome("Novo caderno", "", "Criar", { novo = false; onCriarCaderno(it) }, { novo = false })
    }
}

@Composable
private fun EcraCaderno(
    caderneta: Caderneta,
    caderno: Caderno,
    onVoltar: () -> Unit,
    onRenomear: (String, String) -> Unit,
    onApagarCaderno: (String) -> Unit,
    onNovaNota: (String) -> Unit,
    onAbrirNota: (String) -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    var mudarNome by remember { mutableStateOf(false) }
    var apagar by remember { mutableStateOf(false) }
    val notas = caderneta.notasDe(caderno.id)
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onVoltar, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar aos cadernos")
                }
                Column(Modifier.weight(1f)) {
                    Text(caderno.nome, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Text(
                        if (notas.size == 1) "1 nota" else "${notas.size} notas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (caderno.id != CADERNO_SOLTAS) {
                    Box {
                        IconButton(onClick = { menu = true }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Mais opções")
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Mudar o nome") }, onClick = { menu = false; mudarNome = true })
                            DropdownMenuItem(text = { Text("Apagar o caderno") }, onClick = { menu = false; apagar = true })
                        }
                    }
                }
            }
            if (notas.isEmpty()) {
                EstadoVazio(
                    "Ainda não há notas aqui.",
                    "Abre um cartão e toca em «Guardar em nota», ou cria uma nota nova com o botão em baixo."
                )
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
                    items(notas, key = { it.id }) { n -> LinhaNota(n, null) { onAbrirNota(n.id) } }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { onNovaNota(caderno.id) },
            icon = { Icon(Icons.AutoMirrored.Filled.NoteAdd, contentDescription = null) },
            text = { Text("Nova nota") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
    if (mudarNome) {
        DialogoNome("Mudar o nome", caderno.nome, "Guardar", { mudarNome = false; onRenomear(caderno.id, it) }, { mudarNome = false })
    }
    if (apagar) {
        DialogoConfirmar(
            "Apagar «${caderno.nome}»?",
            "As notas não se perdem. Passam para «Ideias soltas».",
            "Apagar",
            { apagar = false; onApagarCaderno(caderno.id) },
            { apagar = false }
        )
    }
}

// ───────────────────────── EDITOR DE NOTA ─────────────────────────

@Composable
fun EcraNota(
    nota: Nota,
    cadernos: List<Caderno>,
    itemOrigem: Item?,
    onGravar: (String, String, String) -> Unit,   // id, título, texto
    onMudarCaderno: (String, String) -> Unit,     // id da nota, id do caderno
    onNovoCaderno: (String, String) -> Unit,      // id da nota, nome do caderno novo
    onApagar: (String) -> Unit,
    onAbrirItem: (String) -> Unit,
    onFechar: () -> Unit
) {
    var titulo by remember(nota.id) { mutableStateOf(nota.titulo) }
    var texto by remember(nota.id) { mutableStateOf(nota.texto) }
    var mudarCaderno by remember { mutableStateOf(false) }
    var apagar by remember { mutableStateOf(false) }
    val area = LocalClipboardManager.current
    var copiado by remember { mutableStateOf(false) }
    LaunchedEffect(copiado) {
        if (copiado) {
            delay(2000)
            copiado = false
        }
    }

    // Grava pouco depois de se parar de escrever, e sempre que se sai do ecrã
    val tituloAgora by rememberUpdatedState(titulo)
    val textoAgora by rememberUpdatedState(texto)
    val gravar by rememberUpdatedState(onGravar)
    LaunchedEffect(titulo, texto) {
        delay(600)
        gravar(nota.id, titulo, texto)
    }
    DisposableEffect(nota.id) { onDispose { gravar(nota.id, tituloAgora, textoAgora) } }

    val semFundo = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent
    )
    val nomeCaderno = cadernos.firstOrNull { it.id == nota.cadernoId }?.nome ?: "Ideias soltas"

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
    ) {
        Row(Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onFechar, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            AssistChip(
                onClick = { mudarCaderno = true },
                label = { Text(nomeCaderno, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Filled.Folder, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier
                    .weight(1f, fill = false)
                    .heightIn(min = 48.dp)
            )
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = {
                    area.setText(AnnotatedString(listOf(titulo, texto).filter { it.isNotBlank() }.joinToString("\n\n")))
                    copiado = true
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(if (copiado) Icons.Filled.Check else Icons.Filled.ContentCopy, contentDescription = "Copiar a nota")
            }
            IconButton(onClick = { apagar = true }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = "Apagar a nota")
            }
        }
        TextField(
            value = titulo,
            onValueChange = { titulo = it },
            placeholder = { Text("Título", style = MaterialTheme.typography.headlineSmall) },
            textStyle = MaterialTheme.typography.headlineSmall,
            colors = semFundo,
            modifier = Modifier.fillMaxWidth()
        )
        if (itemOrigem != null) {
            TextButton(
                onClick = { onAbrirItem(itemOrigem.id) },
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .heightIn(min = 48.dp)
            ) {
                Text("Cartão de origem: ${itemOrigem.titulo}", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        TextField(
            value = texto,
            onValueChange = { texto = it },
            placeholder = { Text("Escreve ou cola aqui") },
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = semFundo,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
    if (mudarCaderno) {
        EscolherCaderno(
            titulo = "Mudar para que caderno?",
            cadernos = cadernos,
            atual = nota.cadernoId,
            onEscolher = { mudarCaderno = false; onMudarCaderno(nota.id, it) },
            onNovo = { mudarCaderno = false; onNovoCaderno(nota.id, it) },
            onFechar = { mudarCaderno = false }
        )
    }
    if (apagar) {
        DialogoConfirmar(
            "Apagar esta nota?",
            "Não dá para desfazer.",
            "Apagar",
            { apagar = false; onApagar(nota.id) },
            { apagar = false }
        )
    }
}

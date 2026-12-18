package pt.ricardo.seiva

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
private fun Seccao(titulo: String, linhas: List<String>, cor: androidx.compose.ui.graphics.Color) {
    if (linhas.isEmpty()) return
    Spacer(Modifier.height(20.dp))
    Text(titulo, style = MaterialTheme.typography.labelLarge, color = cor)
    Spacer(Modifier.height(4.dp))
    linhas.forEach { linha ->
        Row(Modifier.padding(vertical = 3.dp)) {
            Text("•", style = MaterialTheme.typography.bodyLarge, color = cor, modifier = Modifier.padding(end = 10.dp))
            Text(linha, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

/**
 * O cartão completo. Lê-se de cima para baixo e o texto pode seleccionar-se.
 * Em baixo, dois botões: copiar tudo, ou guardar numa nota.
 */
@Composable
fun EcraDetalhe(
    item: Item,
    cadernos: List<Caderno>,
    onGuardarEm: (String) -> Unit,
    onGuardarNovo: (String) -> Unit,
    onFechar: () -> Unit
) {
    val c = item.tema.cores(isSystemInDarkTheme())
    val abrir = LocalUriHandler.current
    val area = LocalClipboardManager.current
    val haptico = LocalHapticFeedback.current
    var escolher by remember { mutableStateOf(false) }
    var copiado by remember { mutableStateOf(false) }
    LaunchedEffect(copiado) {
        if (copiado) {
            delay(2200)
            copiado = false
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
    ) {
        Row(Modifier.padding(start = 4.dp, end = 20.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onFechar, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Column(Modifier.weight(1f)) { EtiquetaTema(item) }
            Text(item.data.curto(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Text(item.titulo, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(16.dp))
            CartaoVisual(item, grande = true)

            SelectionContainer {
                Column {
                    if (item.resumo.isNotBlank()) {
                        Spacer(Modifier.height(20.dp))
                        Text(
                            item.resumo,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    if (item.sintese.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(item.sintese, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                    }
                    Seccao("Métodos e espécies", item.metodos, c.forte)
                    Seccao("O que fica por fazer", item.lacunas, c.forte)
                    if (item.ideias.isNotEmpty()) {
                        Spacer(Modifier.height(20.dp))
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(c.suave)
                                .padding(16.dp)
                        ) {
                            Text("Sugestões para explorar", style = MaterialTheme.typography.labelLarge, color = c.forte)
                            Text(
                                "Ideias a partir do artigo. Não vêm dos autores.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.sobreSuave
                            )
                            Spacer(Modifier.height(8.dp))
                            item.ideias.forEach { ideia ->
                                Row(Modifier.padding(vertical = 3.dp)) {
                                    Text("•", style = MaterialTheme.typography.bodyLarge, color = c.forte, modifier = Modifier.padding(end = 10.dp))
                                    Text(ideia, style = MaterialTheme.typography.bodyLarge, color = c.sobreSuave)
                                }
                            }
                        }
                    }
                    if (item.autores.isNotBlank() || item.instituicoes.isNotEmpty()) {
                        Spacer(Modifier.height(20.dp))
                        Text("Quem fez", style = MaterialTheme.typography.labelLarge, color = c.forte)
                        Spacer(Modifier.height(4.dp))
                        if (item.autores.isNotBlank()) {
                            Text(item.autores, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                        }
                        item.instituicoes.forEach {
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            val f = item.fonte
            if (f != null) {
                Text(f.tipoLegivel, style = MaterialTheme.typography.labelLarge, color = c.forte)
                val ligacao = f.ligacao
                val tituloFonte = f.titulo.ifBlank { item.titulo }
                if (ligacao.isNotBlank()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable(role = Role.Button) { abrir.openUri(ligacao) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            tituloFonte,
                            style = MaterialTheme.typography.bodyLarge,
                            color = c.forte,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Filled.OpenInNew, contentDescription = "Abrir o original", tint = c.forte, modifier = Modifier.padding(start = 8.dp).size(20.dp))
                    }
                } else {
                    Text(tituloFonte, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                }
                if (f.referencia.isNotBlank()) {
                    Text(f.referencia, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else if (item.exemplo) {
                Text(
                    "Cartão de exemplo, sem artigo associado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(24.dp))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    area.setText(AnnotatedString(item.comoTexto()))
                    haptico.performHapticFeedback(HapticFeedbackType.LongPress)
                    copiado = true
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(if (copiado) Icons.Filled.Check else Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(20.dp))
                Text(if (copiado) "  Copiado" else "  Copiar", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = { escolher = true },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.NoteAdd, contentDescription = null, modifier = Modifier.size(20.dp))
                Text("  Guardar em nota", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (escolher) {
        EscolherCaderno(
            titulo = "Guardar em que caderno?",
            cadernos = cadernos,
            atual = null,
            onEscolher = { escolher = false; onGuardarEm(it) },
            onNovo = { escolher = false; onGuardarNovo(it) },
            onFechar = { escolher = false }
        )
    }
}

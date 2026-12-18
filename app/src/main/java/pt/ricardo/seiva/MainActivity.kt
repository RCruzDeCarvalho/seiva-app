package pt.ricardo.seiva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val armazem = Armazem(this)
        setContent {
            SeivaTheme { SeivaApp(armazem) }
        }
    }
}

@Composable
fun SeivaApp(armazem: Armazem) {
    val reduzido = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    var hoje by remember { mutableStateOf(LocalDate.now()) }
    var itens by remember { mutableStateOf(armazem.lerItens()) }
    var prog by remember { mutableStateOf(armazem.lerProgresso()) }
    var aAtualizar by remember { mutableStateOf(false) }
    var aberto by rememberSaveable { mutableStateOf<String?>(null) }
    var aba by rememberSaveable { mutableIntStateOf(0) }

    fun atualizar() {
        if (aAtualizar) return
        scope.launch {
            aAtualizar = true
            if (armazem.atualizar()) itens = armazem.lerItens()
            aAtualizar = false
        }
    }

    fun mudarProgresso(novo: Progresso) {
        prog = novo
        armazem.guardarProgresso(novo)
    }

    LaunchedEffect(Unit) { atualizar() }
    // Se a app ficou aberta de um dia para o outro, passa para o dia novo
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hoje = LocalDate.now() }
    BackHandler(enabled = aberto != null) { aberto = null }

    val (diaMostrado, doDia) = remember(itens, hoje) { Selecao.hoje(itens, hoje) }
    val arquivo = remember(itens, doDia) { Selecao.arquivo(itens, doDia) }
    val porId = remember(itens) { itens.associateBy { it.id } }
    val devidas = remember(prog, hoje, itens) { prog.porRever(hoje, porId.keys) }
    val porRever = devidas.mapNotNull { porId[it.id] }
    val proxima = prog.revisoes.filter { it.id in porId }.minOfOrNull { it.proxima }

    AnimatedContent(
        targetState = aberto,
        transitionSpec = {
            if (targetState != null) {
                (fadeIn(entrada(reduzido, 260)) + slideInVertically(entrada(reduzido, 260)) { it / 14 }) togetherWith
                    fadeOut(saida(reduzido, 120))
            } else {
                fadeIn(entrada(reduzido, 200)) togetherWith
                    (fadeOut(saida(reduzido, 160)) + slideOutVertically(saida(reduzido, 160)) { it / 20 })
            }
        },
        label = "detalhe",
        modifier = Modifier.fillMaxSize()
    ) { id ->
        val item = id?.let { porId[it] }
        if (item != null) {
            EcraDetalhe(
                item = item,
                feito = item.id in prog.feitos,
                onFeito = { mudarProgresso(prog.marcarFeito(item, hoje)) },
                onFechar = { aberto = null },
                reduzido = reduzido
            )
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                        NavigationBarItem(
                            selected = aba == 0, onClick = { aba = 0 },
                            icon = { Icon(ICONE_HOJE, contentDescription = null) }, label = { Text("Hoje") }
                        )
                        NavigationBarItem(
                            selected = aba == 1, onClick = { aba = 1 },
                            icon = { Icon(ICONE_FIXAR, contentDescription = null) }, label = { Text("Fixar") }
                        )
                        NavigationBarItem(
                            selected = aba == 2, onClick = { aba = 2 },
                            icon = { Icon(ICONE_ARQUIVO, contentDescription = null) }, label = { Text("Arquivo") }
                        )
                    }
                }
            ) { margens ->
                Box(Modifier.padding(margens).fillMaxSize()) {
                    when (aba) {
                        0 -> EcraHoje(
                            dia = diaMostrado, hoje = hoje, itens = doDia, feitos = prog.feitos,
                            aAtualizar = aAtualizar, onAbrir = { aberto = it.id }, onAtualizar = { atualizar() },
                            reduzido = reduzido
                        )
                        1 -> EcraFixar(
                            hoje = hoje, porRever = porRever,
                            jaRevistasHoje = prog.revistasEm(hoje),
                            temRevisoes = prog.revisoes.any { it.id in porId },
                            proximaData = proxima,
                            onResponder = { item, lembrei -> mudarProgresso(prog.responder(item.id, lembrei, hoje)) },
                            reduzido = reduzido
                        )
                        else -> EcraArquivo(
                            todos = itens, arquivo = arquivo, hoje = hoje, feitos = prog.feitos
                        ) { aberto = it.id }
                    }
                }
            }
        }
    }
}

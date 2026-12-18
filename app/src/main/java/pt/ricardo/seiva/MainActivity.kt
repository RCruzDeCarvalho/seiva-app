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
import java.util.UUID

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
    var caderneta by remember { mutableStateOf(armazem.lerCaderneta()) }
    var aAtualizar by remember { mutableStateOf(false) }
    // "c:ID" é um cartão aberto, "n:ID" é uma nota aberta, nulo é o ecrã com as abas
    var destino by rememberSaveable { mutableStateOf<String?>(null) }
    var aba by rememberSaveable { mutableIntStateOf(0) }
    var cadernoAberto by rememberSaveable { mutableStateOf("") }

    fun atualizar() {
        if (aAtualizar) return
        scope.launch {
            aAtualizar = true
            if (armazem.atualizar()) itens = armazem.lerItens()
            aAtualizar = false
        }
    }

    fun mudarCaderneta(nova: Caderneta) {
        caderneta = nova
        armazem.guardarCaderneta(nova)
    }

    fun abrirCartao(id: String) {
        prog = prog.marcarLido(id)
        armazem.guardarProgresso(prog)
        destino = "c:$id"
    }

    fun novaNota(cadernoId: String, titulo: String = "", texto: String = "", itemId: String? = null) {
        val agora = System.currentTimeMillis()
        val nota = Nota(UUID.randomUUID().toString(), cadernoId, titulo, texto, itemId, agora, agora)
        mudarCaderneta(caderneta.guardar(nota))
        destino = "n:${nota.id}"
    }

    fun guardarCartaoEmNota(item: Item, cadernoId: String) = novaNota(cadernoId, item.titulo, item.paraNota(), item.id)

    fun criarCaderno(nome: String): String {
        val id = UUID.randomUUID().toString()
        mudarCaderneta(caderneta.criarCaderno(nome, id))
        return id
    }

    /** Chamado a cada pausa na escrita e ao sair da nota. Não faz nada se nada mudou ou se a nota já foi apagada. */
    fun gravarNota(id: String, titulo: String, texto: String) {
        val n = caderneta.nota(id) ?: return
        if (n.titulo == titulo && n.texto == texto) return
        mudarCaderneta(caderneta.guardar(n.copy(titulo = titulo, texto = texto, editada = System.currentTimeMillis())))
    }

    LaunchedEffect(Unit) { atualizar() }
    // Se a app ficou aberta de um dia para o outro, passa para o dia novo
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hoje = LocalDate.now() }
    BackHandler(enabled = destino != null) { destino = null }
    BackHandler(enabled = destino == null && aba == 2 && cadernoAberto.isNotEmpty()) { cadernoAberto = "" }

    val (diaMostrado, doDia) = remember(itens, hoje) { Selecao.hoje(itens, hoje) }
    val arquivo = remember(itens, doDia) { Selecao.arquivo(itens, doDia) }
    val porId = remember(itens) { itens.associateBy { it.id } }

    AnimatedContent(
        targetState = destino,
        transitionSpec = {
            if (targetState != null) {
                (fadeIn(entrada(reduzido, 260)) + slideInVertically(entrada(reduzido, 260)) { it / 14 }) togetherWith
                    fadeOut(saida(reduzido, 120))
            } else {
                fadeIn(entrada(reduzido, 200)) togetherWith
                    (fadeOut(saida(reduzido, 160)) + slideOutVertically(saida(reduzido, 160)) { it / 20 })
            }
        },
        label = "destino",
        modifier = Modifier.fillMaxSize()
    ) { alvo ->
        val cartao = alvo?.takeIf { it.startsWith("c:") }?.let { porId[it.removePrefix("c:")] }
        val nota = alvo?.takeIf { it.startsWith("n:") }?.let { caderneta.nota(it.removePrefix("n:")) }
        when {
            cartao != null -> EcraDetalhe(
                item = cartao,
                cadernos = caderneta.cadernos,
                onGuardarEm = { guardarCartaoEmNota(cartao, it) },
                onGuardarNovo = { nome -> guardarCartaoEmNota(cartao, criarCaderno(nome)) },
                onFechar = { destino = null }
            )
            nota != null -> EcraNota(
                nota = nota,
                cadernos = caderneta.cadernos,
                itemOrigem = nota.itemId?.let { porId[it] },
                onGravar = { id, t, x -> gravarNota(id, t, x) },
                onMudarCaderno = { id, cad -> caderneta.nota(id)?.let { mudarCaderneta(caderneta.guardar(it.copy(cadernoId = cad))) } },
                onNovoCaderno = { id, nome ->
                    val cad = criarCaderno(nome)
                    caderneta.nota(id)?.let { mudarCaderneta(caderneta.guardar(it.copy(cadernoId = cad))) }
                },
                onApagar = { id -> mudarCaderneta(caderneta.apagarNota(id)); destino = null },
                onAbrirItem = { abrirCartao(it) },
                onFechar = { destino = null }
            )
            else -> Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                        NavigationBarItem(
                            selected = aba == 0, onClick = { aba = 0 },
                            icon = { Icon(ICONE_HOJE, contentDescription = null) }, label = { Text("Hoje") }
                        )
                        NavigationBarItem(
                            selected = aba == 1, onClick = { aba = 1 },
                            icon = { Icon(ICONE_ARQUIVO, contentDescription = null) }, label = { Text("Arquivo") }
                        )
                        NavigationBarItem(
                            selected = aba == 2, onClick = { aba = 2 },
                            icon = { Icon(ICONE_NOTAS, contentDescription = null) }, label = { Text("Notas") }
                        )
                    }
                }
            ) { margens ->
                Box(Modifier.padding(margens).fillMaxSize()) {
                    when (aba) {
                        0 -> EcraHoje(
                            dia = diaMostrado, hoje = hoje, itens = doDia, lidos = prog.lidos,
                            aAtualizar = aAtualizar, onAbrir = { abrirCartao(it.id) }, onAtualizar = { atualizar() },
                            reduzido = reduzido
                        )
                        1 -> EcraArquivo(
                            todos = itens, arquivo = arquivo, hoje = hoje, lidos = prog.lidos
                        ) { abrirCartao(it.id) }
                        else -> EcraNotas(
                            caderneta = caderneta,
                            cadernoAberto = cadernoAberto,
                            onAbrirCaderno = { cadernoAberto = it },
                            onCriarCaderno = { nome -> cadernoAberto = criarCaderno(nome) },
                            onRenomear = { id, nome -> mudarCaderneta(caderneta.renomear(id, nome)) },
                            onApagarCaderno = { id -> mudarCaderneta(caderneta.apagarCaderno(id)); cadernoAberto = "" },
                            onNovaNota = { novaNota(it) },
                            onAbrirNota = { destino = "n:$it" }
                        )
                    }
                }
            }
        }
    }
}

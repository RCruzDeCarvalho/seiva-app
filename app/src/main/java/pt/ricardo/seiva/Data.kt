package pt.ricardo.seiva

import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Os três grandes temas. Cada um tem a sua cor e o seu desenho de fundo. */
enum class Tema(val chave: String, val nome: String) {
    FISIOLOGIA("fisiologia", "Fisiologia Vegetal"),
    BOTANICA("botanica", "Biologia Vegetal"),
    DESTAQUE("destaque", "Destaque de Biologia");

    companion object {
        fun de(chave: String?): Tema = entries.firstOrNull { it.chave == chave } ?: BOTANICA
    }
}

data class Passo(val icone: String, val rotulo: String)
data class Numero(val valor: String, val legenda: String)

/** Onde se lê o original. [titulo] é o título exacto do artigo, pré-publicação ou projecto. */
data class Fonte(
    val tipo: String,
    val titulo: String,
    val revista: String,
    val ano: Int?,
    val doi: String,
    val url: String
) {
    val ligacao: String get() = url.ifBlank { if (doi.isNotBlank()) "https://doi.org/$doi" else "" }

    val tipoLegivel: String get() = when (tipo.lowercase()) {
        "preprint" -> "Pré-publicação"
        "projecto", "projeto" -> "Projecto"
        else -> "Artigo"
    }

    val referencia: String get() = listOf(revista, ano?.toString().orEmpty()).filter { it.isNotBlank() }.joinToString(", ")
}

data class Item(
    val id: String,
    val data: LocalDate,
    val tema: Tema,
    val titulo: String,
    val resumo: String,
    val sintese: String,
    val passos: List<Passo>,
    val numero: Numero?,
    val metodos: List<String>,
    val lacunas: List<String>,
    val ideias: List<String>,
    val autores: String,
    val instituicoes: List<String>,
    val fonte: Fonte?,
    val imagemUrl: String?,
    val exemplo: Boolean
) {
    /** O cartão todo em texto simples, pronto a colar numa nota ou num documento. */
    fun comoTexto(): String = buildString {
        append(titulo)
        if (resumo.isNotBlank()) append("\n\n").append(resumo)
        if (sintese.isNotBlank()) append("\n\n").append(sintese)
        numero?.let { append("\n\n").append(it.valor).append(if (it.legenda.isBlank()) "" else " (${it.legenda})") }
        lista("Métodos e espécies", metodos)
        lista("O que fica por fazer", lacunas)
        lista("Sugestões para explorar (não vêm do artigo)", ideias)
        if (autores.isNotBlank()) append("\n\nAutores: ").append(autores)
        if (instituicoes.isNotEmpty()) append("\nInstituições: ").append(instituicoes.joinToString("; "))
        fonte?.let { f ->
            append("\n\nFonte: ").append(f.titulo.ifBlank { titulo })
            if (f.referencia.isNotBlank()) append(". ").append(f.referencia)
            if (f.ligacao.isNotBlank()) append("\n").append(f.ligacao)
        }
    }

    /** O texto que já vem preenchido quando se guarda o cartão numa nota. O título vai à parte. */
    fun paraNota(): String = comoTexto().removePrefix(titulo).trimStart()

    private fun StringBuilder.lista(cabecalho: String, linhas: List<String>) {
        if (linhas.isEmpty()) return
        append("\n\n").append(cabecalho).append(":")
        linhas.forEach { append("\n- ").append(it) }
    }
}

/** Leitura tolerante do JSON: um cartão mal formado é ignorado, nunca estraga os outros. */
object Leitor {
    private fun JSONObject.txt(k: String): String = if (isNull(k)) "" else optString(k, "")

    private fun JSONObject.lista(k: String, max: Int): List<String> =
        optJSONArray(k)?.let { a ->
            (0 until a.length()).mapNotNull { i -> a.optString(i, "").trim().ifBlank { null } }
        }.orEmpty().take(max)

    fun itens(texto: String): List<Item> {
        val arr = runCatching { JSONObject(texto).optJSONArray("itens") }.getOrNull() ?: return emptyList()
        val out = mutableListOf<Item>()
        for (i in 0 until arr.length()) {
            runCatching { out += item(arr.getJSONObject(i)) }
        }
        return out
    }

    /**
     * Junta as novidades acabadas de chegar à biblioteca que já está no telemóvel.
     * Nada se apaga. Um cartão com o mesmo id é actualizado. Devolve o JSON da biblioteca.
     */
    fun mesclar(atual: String?, novo: String): String {
        val mapa = LinkedHashMap<String, JSONObject>()
        fun juntar(texto: String?) {
            val arr = runCatching { JSONObject(texto!!).optJSONArray("itens") }.getOrNull() ?: return
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (runCatching { item(o) }.isSuccess) mapa[o.getString("id")] = o
            }
        }
        juntar(atual)
        juntar(novo)
        return JSONObject().put("itens", JSONArray(mapa.values.toList())).toString()
    }

    private fun item(o: JSONObject): Item {
        val passos = o.optJSONArray("passos")?.let { a ->
            (0 until a.length()).mapNotNull { i ->
                val p = a.optJSONObject(i) ?: return@mapNotNull null
                Passo(p.txt("icone"), p.txt("rotulo"))
            }
        }.orEmpty().take(4)
        val numero = o.optJSONObject("numero")?.let {
            val v = it.txt("valor")
            if (v.isBlank()) null else Numero(v, it.txt("legenda"))
        }
        val fonte = o.optJSONObject("fonte")?.let {
            Fonte(
                tipo = it.txt("tipo").ifBlank { "artigo" },
                titulo = it.txt("titulo"),
                revista = it.txt("revista"),
                ano = if (it.isNull("ano")) null else it.optInt("ano").takeIf { a -> a > 0 },
                doi = it.txt("doi"),
                url = it.txt("url")
            )
        }
        return Item(
            id = o.getString("id"),
            data = LocalDate.parse(o.getString("data")),
            tema = Tema.de(o.txt("tema")),
            titulo = o.getString("titulo"),
            resumo = o.txt("resumo"),
            sintese = o.txt("sintese"),
            passos = passos,
            numero = numero,
            metodos = o.lista("metodos", 4),
            lacunas = o.lista("lacunas", 3),
            ideias = o.lista("ideias", 3),
            autores = o.txt("autores"),
            instituicoes = o.lista("instituicoes", 3),
            fonte = fonte,
            imagemUrl = o.txt("imagem_url").ifBlank { null },
            exemplo = o.optBoolean("exemplo", false)
        )
    }
}

/** O que se mostra em "Hoje": no máximo [LIMITE_DIA] cartões, sem acumular atrasos. */
object Selecao {
    const val LIMITE_DIA = 3

    /** Cartões do dia. Se hoje ainda não chegou nada, mostra o dia mais recente que exista. */
    fun hoje(todos: List<Item>, dia: LocalDate): Pair<LocalDate?, List<Item>> {
        val doDia = todos.filter { it.data == dia }
        val alvo = if (doDia.isNotEmpty()) dia else todos.maxOfOrNull { it.data }
        if (alvo == null) return null to emptyList()
        return alvo to todos.filter { it.data == alvo }.take(LIMITE_DIA)
    }

    fun arquivo(todos: List<Item>, hoje: List<Item>): List<Item> {
        val ids = hoje.map { it.id }.toSet()
        return todos.filter { it.id !in ids }.sortedWith(compareByDescending<Item> { it.data }.thenBy { it.id })
    }
}

/** Uma semana (de segunda a domingo) de cartões já arrumados. */
data class Semana(val inicio: LocalDate, val itens: List<Item>) {
    val fim: LocalDate get() = inicio.plusDays(6)
}

object Semanas {
    fun inicioDe(dia: LocalDate): LocalDate = dia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    /** Da mais recente para a mais antiga. Dentro de cada semana, o dia mais recente primeiro. */
    fun agrupar(itens: List<Item>): List<Semana> =
        itens.groupBy { inicioDe(it.data) }
            .map { (ini, lista) -> Semana(ini, lista.sortedWith(compareByDescending<Item> { it.data }.thenBy { it.id })) }
            .sortedByDescending { it.inicio }
}

/** Pesquisa sem se preocupar com maiúsculas nem acentos. Todas as palavras têm de aparecer. */
object Pesquisa {
    private val MARCAS = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val ESPACOS = Regex("\\s+")

    fun normalizar(texto: String): String =
        MARCAS.replace(Normalizer.normalize(texto, Normalizer.Form.NFD), "").lowercase().trim()

    private fun palavras(consulta: String): List<String> =
        normalizar(consulta).split(ESPACOS).filter { it.isNotBlank() }

    private fun palheiro(i: Item): String = normalizar(
        listOf(
            i.titulo, i.resumo, i.sintese, i.tema.nome, i.autores,
            i.metodos.joinToString(" "), i.lacunas.joinToString(" "), i.ideias.joinToString(" "),
            i.instituicoes.joinToString(" "), i.passos.joinToString(" ") { it.rotulo },
            i.numero?.let { it.valor + " " + it.legenda }.orEmpty(),
            i.fonte?.let { it.titulo + " " + it.revista + " " + it.doi }.orEmpty()
        ).joinToString(" ")
    )

    fun filtrar(todos: List<Item>, consulta: String, tema: Tema?): List<Item> {
        val p = palavras(consulta)
        return todos
            .filter { tema == null || it.tema == tema }
            .filter { i -> p.isEmpty() || palheiro(i).let { h -> p.all { it in h } } }
            .sortedWith(compareByDescending<Item> { it.data }.thenBy { it.id })
    }

    fun filtrarNotas(notas: List<Nota>, consulta: String): List<Nota> {
        val p = palavras(consulta)
        return notas
            .filter { n -> p.isEmpty() || normalizar(n.titulo + " " + n.texto).let { h -> p.all { it in h } } }
            .sortedByDescending { it.editada }
    }
}

/** O que a pessoa já abriu, guardado no telemóvel. */
data class Progresso(val lidos: Set<String> = emptySet()) {
    fun marcarLido(id: String): Progresso = if (id in lidos) this else copy(lidos = lidos + id)

    fun paraJson(): String = JSONObject().put("lidos", JSONArray(lidos.toList())).toString()

    companion object {
        fun deJson(texto: String?): Progresso {
            if (texto.isNullOrBlank()) return Progresso()
            return runCatching {
                val o = JSONObject(texto)
                // "feitos" era o nome na versão 1.1
                val a = o.optJSONArray("lidos") ?: o.optJSONArray("feitos")
                Progresso(a?.let { arr -> (0 until arr.length()).map { arr.getString(it) }.toSet() }.orEmpty())
            }.getOrDefault(Progresso())
        }
    }
}

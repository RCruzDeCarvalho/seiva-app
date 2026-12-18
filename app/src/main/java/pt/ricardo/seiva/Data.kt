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
data class Ponto(val titulo: String, val texto: String)
data class Fonte(val revista: String, val ano: Int?, val doi: String, val url: String)

data class Item(
    val id: String,
    val data: LocalDate,
    val tema: Tema,
    val titulo: String,
    val resumo: String,
    val passos: List<Passo>,
    val numero: Numero?,
    val pontos: List<Ponto>,
    val gancho: String,
    val pergunta: String,
    val resposta: String,
    val fonte: Fonte?,
    val imagemUrl: String?,
    val exemplo: Boolean
)

/** Leitura tolerante do JSON: um cartão mal formado é ignorado, nunca estraga os outros. */
object Leitor {
    private fun JSONObject.txt(k: String): String = if (isNull(k)) "" else optString(k, "")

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
        val pontos = o.optJSONArray("pontos")?.let { a ->
            (0 until a.length()).mapNotNull { i ->
                val p = a.optJSONObject(i) ?: return@mapNotNull null
                Ponto(p.txt("titulo"), p.txt("texto"))
            }
        }.orEmpty().take(3)
        val numero = o.optJSONObject("numero")?.let {
            val v = it.txt("valor")
            if (v.isBlank()) null else Numero(v, it.txt("legenda"))
        }
        val fonte = o.optJSONObject("fonte")?.let {
            Fonte(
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
            passos = passos,
            numero = numero,
            pontos = pontos,
            gancho = o.txt("gancho"),
            pergunta = o.txt("pergunta"),
            resposta = o.txt("resposta"),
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

    fun normalizar(texto: String): String =
        MARCAS.replace(Normalizer.normalize(texto, Normalizer.Form.NFD), "").lowercase().trim()

    private fun palheiro(i: Item): String = normalizar(
        listOf(
            i.titulo, i.resumo, i.gancho, i.tema.nome, i.pergunta, i.resposta,
            i.pontos.joinToString(" ") { it.titulo + " " + it.texto },
            i.passos.joinToString(" ") { it.rotulo },
            i.numero?.let { it.valor + " " + it.legenda }.orEmpty(),
            i.fonte?.let { it.revista + " " + it.doi }.orEmpty()
        ).joinToString(" ")
    )

    fun filtrar(todos: List<Item>, consulta: String, tema: Tema?): List<Item> {
        val palavras = normalizar(consulta).split(Regex("\\s+")).filter { it.isNotBlank() }
        return todos
            .filter { tema == null || it.tema == tema }
            .filter { i -> palavras.isEmpty() || palheiro(i).let { h -> palavras.all { it in h } } }
            .sortedWith(compareByDescending<Item> { it.data }.thenBy { it.id })
    }
}

/** Repetição espaçada simples (caixas de Leitner), com poucos cartões por dia. */
data class Revisao(val id: String, val caixa: Int, val proxima: LocalDate)

object Leitner {
    val intervalos = listOf(1, 3, 7, 16, 35)
    const val LIMITE_DIA = 3

    fun nova(id: String, hoje: LocalDate) = Revisao(id, 0, hoje.plusDays(intervalos[0].toLong()))

    /** null = cartão fixado de vez, já não volta. */
    fun aposLembrei(r: Revisao, hoje: LocalDate): Revisao? {
        val c = r.caixa + 1
        return if (c >= intervalos.size) null else Revisao(r.id, c, hoje.plusDays(intervalos[c].toLong()))
    }

    fun aposEsqueci(r: Revisao, hoje: LocalDate) = Revisao(r.id, 0, hoje.plusDays(intervalos[0].toLong()))

    fun devidas(todas: List<Revisao>, hoje: LocalDate): List<Revisao> =
        todas.filter { !it.proxima.isAfter(hoje) }.sortedWith(compareBy<Revisao> { it.proxima }.thenBy { it.id })
}

/** Tudo o que a pessoa já fez, guardado no telemóvel. */
data class Progresso(
    val feitos: Set<String> = emptySet(),
    val revisoes: List<Revisao> = emptyList(),
    val revistasHojeData: LocalDate? = null,
    val revistasHoje: Int = 0
) {
    fun revistasEm(dia: LocalDate) = if (revistasHojeData == dia) revistasHoje else 0

    fun marcarFeito(item: Item, hoje: LocalDate): Progresso {
        if (item.id in feitos) return this
        val novas = if (item.pergunta.isNotBlank()) revisoes + Leitner.nova(item.id, hoje) else revisoes
        return copy(feitos = feitos + item.id, revisoes = novas)
    }

    fun responder(id: String, lembrei: Boolean, hoje: LocalDate): Progresso {
        val r = revisoes.firstOrNull { it.id == id } ?: return this
        val nova = if (lembrei) Leitner.aposLembrei(r, hoje) else Leitner.aposEsqueci(r, hoje)
        val resto = revisoes.filter { it.id != id }
        return copy(
            revisoes = if (nova == null) resto else resto + nova,
            revistasHojeData = hoje,
            revistasHoje = revistasEm(hoje) + 1
        )
    }

    /** Revisões que ainda cabem hoje, respeitando o limite diário. */
    fun porRever(hoje: LocalDate, existentes: Set<String>): List<Revisao> {
        val restam = (Leitner.LIMITE_DIA - revistasEm(hoje)).coerceAtLeast(0)
        return Leitner.devidas(revisoes.filter { it.id in existentes }, hoje).take(restam)
    }

    fun paraJson(): String {
        val o = JSONObject()
        o.put("feitos", JSONArray(feitos.toList()))
        o.put("revisoes", JSONArray(revisoes.map {
            JSONObject().put("id", it.id).put("caixa", it.caixa).put("proxima", it.proxima.toString())
        }))
        o.put("rev_data", revistasHojeData?.toString() ?: "")
        o.put("rev_n", revistasHoje)
        return o.toString()
    }

    companion object {
        fun deJson(texto: String?): Progresso {
            if (texto.isNullOrBlank()) return Progresso()
            return runCatching {
                val o = JSONObject(texto)
                val feitos = o.optJSONArray("feitos")?.let { a -> (0 until a.length()).map { a.getString(it) }.toSet() }.orEmpty()
                val revs = o.optJSONArray("revisoes")?.let { a ->
                    (0 until a.length()).mapNotNull { i ->
                        runCatching {
                            val r = a.getJSONObject(i)
                            Revisao(r.getString("id"), r.getInt("caixa"), LocalDate.parse(r.getString("proxima")))
                        }.getOrNull()
                    }
                }.orEmpty()
                val d = o.optString("rev_data", "")
                Progresso(feitos, revs, if (d.isBlank()) null else LocalDate.parse(d), o.optInt("rev_n", 0))
            }.getOrDefault(Progresso())
        }
    }
}

package pt.ricardo.seiva

import org.json.JSONArray
import org.json.JSONObject

const val CADERNO_SOLTAS = "soltas"

data class Caderno(val id: String, val nome: String)

data class Nota(
    val id: String,
    val cadernoId: String,
    val titulo: String,
    val texto: String,
    /** O cartão de onde a nota nasceu, se nasceu de um. */
    val itemId: String?,
    val criada: Long,
    val editada: Long
) {
    /** Primeira linha com conteúdo, para mostrar na lista. */
    val excerto: String get() = texto.lineSequence().map { it.trim() }.firstOrNull { it.isNotBlank() }.orEmpty()
}

/** Os cadernos que a pessoa cria e as notas que lá guarda. O caderno "Ideias soltas" existe sempre. */
data class Caderneta(
    val cadernos: List<Caderno> = listOf(Caderno(CADERNO_SOLTAS, "Ideias soltas")),
    val notas: List<Nota> = emptyList()
) {
    fun garantirSoltas(): Caderneta =
        if (cadernos.any { it.id == CADERNO_SOLTAS }) this
        else copy(cadernos = listOf(Caderno(CADERNO_SOLTAS, "Ideias soltas")) + cadernos)

    fun caderno(id: String): Caderno? = cadernos.firstOrNull { it.id == id }
    fun nota(id: String): Nota? = notas.firstOrNull { it.id == id }

    fun notasDe(cadernoId: String): List<Nota> =
        notas.filter { it.cadernoId == cadernoId }.sortedByDescending { it.editada }

    fun criarCaderno(nome: String, id: String): Caderneta {
        val limpo = nome.trim()
        return if (limpo.isEmpty()) this else copy(cadernos = cadernos + Caderno(id, limpo))
    }

    fun renomear(id: String, nome: String): Caderneta {
        val limpo = nome.trim()
        if (limpo.isEmpty() || id == CADERNO_SOLTAS) return this
        return copy(cadernos = cadernos.map { if (it.id == id) it.copy(nome = limpo) else it })
    }

    /** As notas nunca se perdem. Passam para "Ideias soltas". */
    fun apagarCaderno(id: String): Caderneta {
        if (id == CADERNO_SOLTAS) return this
        return copy(
            cadernos = cadernos.filter { it.id != id },
            notas = notas.map { if (it.cadernoId == id) it.copy(cadernoId = CADERNO_SOLTAS) else it }
        )
    }

    fun guardar(nota: Nota): Caderneta {
        val resto = notas.filter { it.id != nota.id }
        return copy(notas = resto + nota)
    }

    fun apagarNota(id: String): Caderneta = copy(notas = notas.filter { it.id != id })

    fun paraJson(): String {
        val o = JSONObject()
        o.put("cadernos", JSONArray(cadernos.map { JSONObject().put("id", it.id).put("nome", it.nome) }))
        o.put("notas", JSONArray(notas.map {
            JSONObject().put("id", it.id).put("caderno", it.cadernoId).put("titulo", it.titulo)
                .put("texto", it.texto).put("item", it.itemId ?: JSONObject.NULL)
                .put("criada", it.criada).put("editada", it.editada)
        }))
        return o.toString()
    }

    companion object {
        fun deJson(texto: String?): Caderneta {
            if (texto.isNullOrBlank()) return Caderneta()
            return runCatching {
                val o = JSONObject(texto)
                val cads = o.optJSONArray("cadernos")?.let { a ->
                    (0 until a.length()).mapNotNull { i ->
                        runCatching { a.getJSONObject(i).let { Caderno(it.getString("id"), it.getString("nome")) } }.getOrNull()
                    }
                }.orEmpty()
                val notas = o.optJSONArray("notas")?.let { a ->
                    (0 until a.length()).mapNotNull { i ->
                        runCatching {
                            val n = a.getJSONObject(i)
                            Nota(
                                id = n.getString("id"),
                                cadernoId = n.optString("caderno", CADERNO_SOLTAS),
                                titulo = n.optString("titulo", ""),
                                texto = n.optString("texto", ""),
                                itemId = if (n.isNull("item")) null else n.optString("item").ifBlank { null },
                                criada = n.optLong("criada", 0L),
                                editada = n.optLong("editada", 0L)
                            )
                        }.getOrNull()
                    }
                }.orEmpty()
                Caderneta(cads, notas).garantirSoltas()
            }.getOrDefault(Caderneta())
        }
    }
}

package pt.ricardo.seiva

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** Onde a tarefa agendada publica as novidades de cada dia. */
const val URL_DADOS = "https://raw.githubusercontent.com/RCruzDeCarvalho/seiva-app/main/dados/novidades.json"

/** Guarda no telemóvel o último JSON descarregado e o progresso da pessoa. */
class Armazem(context: Context) {
    private val ctx = context.applicationContext
    private val prefs = ctx.getSharedPreferences("seiva", Context.MODE_PRIVATE)

    fun lerProgresso(): Progresso = Progresso.deJson(prefs.getString("progresso", null))

    fun guardarProgresso(p: Progresso) {
        prefs.edit().putString("progresso", p.paraJson()).apply()
    }

    fun ultimaAtualizacao(): Long = prefs.getLong("atualizado_em", 0L)

    /** Cartões guardados da última vez. Sem rede, ou na primeira vez, usa os cartões de exemplo. */
    fun lerItens(): List<Item> {
        val cache = prefs.getString("cache", null)
        val deCache = if (cache.isNullOrBlank()) emptyList() else Leitor.itens(cache)
        if (deCache.isNotEmpty()) return deCache
        val exemplo = runCatching {
            ctx.assets.open("novidades_exemplo.json").bufferedReader().use { it.readText() }
        }.getOrDefault("")
        return Leitor.itens(exemplo)
    }

    /** Vai buscar as novidades. Devolve true se chegou algo válido. */
    suspend fun atualizar(): Boolean = withContext(Dispatchers.IO) {
        val texto = descarregar() ?: return@withContext false
        if (Leitor.itens(texto).isEmpty()) return@withContext false
        prefs.edit().putString("cache", texto).putLong("atualizado_em", System.currentTimeMillis()).apply()
        true
    }

    private fun descarregar(): String? = runCatching {
        val c = URL(URL_DADOS).openConnection() as HttpURLConnection
        c.connectTimeout = 8000
        c.readTimeout = 8000
        c.setRequestProperty("Cache-Control", "no-cache")
        try {
            if (c.responseCode != 200) null else c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }.getOrNull()
}

package pt.ricardo.seiva

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class DadosTest {
    private val d = LocalDate.of(2026, 12, 18)

    private fun item(id: String, dia: LocalDate, pergunta: String = "P?") = Item(
        id, dia, Tema.FISIOLOGIA, "T$id", "r", emptyList(), null, emptyList(), "g", pergunta, "R", null, null, false
    )

    @Test fun leExemploDoAssets() {
        val texto = File("src/main/assets/novidades_exemplo.json").readText()
        val itens = Leitor.itens(texto)
        assertEquals(3, itens.size)
        assertEquals(setOf(Tema.FISIOLOGIA, Tema.BOTANICA, Tema.DESTAQUE), itens.map { it.tema }.toSet())
        assertTrue(itens.all { it.exemplo && it.passos.size == 4 })
        assertEquals("≈ 2,4 mil milhões de anos", itens[2].numero?.valor)
        assertNull(itens[0].numero)
    }

    @Test fun cartaoMalFormadoNaoEstragaOsOutros() {
        val texto = """{"itens":[{"id":"a"},{"id":"b","data":"2026-12-18","titulo":"ok"}]}"""
        val itens = Leitor.itens(texto)
        assertEquals(listOf("b"), itens.map { it.id })
        assertEquals(emptyList<Item>(), Leitor.itens("isto nao e json"))
    }

    @Test fun nuncaMaisDeTresPorDia() {
        val todos = (1..6).map { item("i$it", d) } + item("velho", d.minusDays(1))
        val (dia, hoje) = Selecao.hoje(todos, d)
        assertEquals(d, dia)
        assertEquals(3, hoje.size)
        val arq = Selecao.arquivo(todos, hoje)
        assertTrue(arq.any { it.id == "velho" })
        assertEquals(4, arq.size)
    }

    @Test fun semNadaDeHojeMostraODiaMaisRecente() {
        val todos = listOf(item("a", d.minusDays(3)), item("b", d.minusDays(1)), item("c", d.minusDays(1)))
        val (dia, hoje) = Selecao.hoje(todos, d)
        assertEquals(d.minusDays(1), dia)
        assertEquals(listOf("b", "c"), hoje.map { it.id })
        assertEquals(null to emptyList<Item>(), Selecao.hoje(emptyList(), d))
    }

    @Test fun repeticaoEspacada() {
        val r0 = Leitner.nova("x", d)
        assertEquals(d.plusDays(1), r0.proxima)
        val r1 = Leitner.aposLembrei(r0, d.plusDays(1))!!
        assertEquals(1, r1.caixa); assertEquals(d.plusDays(4), r1.proxima)
        var r: Revisao? = r1; var dia = d.plusDays(4); var voltas = 0
        while (r != null) { r = Leitner.aposLembrei(r, dia); dia = dia.plusDays(30); voltas++ }
        assertEquals(4, voltas) // acaba fixado depois das caixas todas
        val esq = Leitner.aposEsqueci(r1, d.plusDays(4))
        assertEquals(0, esq.caixa); assertEquals(d.plusDays(5), esq.proxima)
    }

    @Test fun feitoCriaRevisaoAmanhaESoUmaVez() {
        val i = item("a", d)
        val p = Progresso().marcarFeito(i, d)
        assertTrue("a" in p.feitos)
        assertEquals(1, p.revisoes.size)
        assertEquals(p, p.marcarFeito(i, d))
        assertEquals(0, Progresso().marcarFeito(item("b", d, pergunta = ""), d).revisoes.size)
    }

    @Test fun limiteDeRevisoesPorDia() {
        var p = Progresso(revisoes = (1..6).map { Revisao("r$it", 0, d) })
        val ids = (1..6).map { "r$it" }.toSet()
        assertEquals(3, p.porRever(d, ids).size)
        p = p.responder("r1", true, d).responder("r2", false, d)
        assertEquals(2, p.revistasEm(d))
        assertEquals(1, p.porRever(d, ids).size)
        p = p.responder("r3", true, d)
        assertEquals(0, p.porRever(d, ids).size)
        assertEquals(0, p.revistasEm(d.plusDays(1)))
        assertEquals(3, p.porRever(d.plusDays(1), ids).size)
    }

    @Test fun progressoSobreviveAoJson() {
        val p = Progresso(setOf("a", "b"), listOf(Revisao("a", 2, d)), d, 2)
        assertEquals(p, Progresso.deJson(p.paraJson()))
        assertEquals(Progresso(), Progresso.deJson("lixo"))
        assertEquals(Progresso(), Progresso.deJson(null))
    }
}

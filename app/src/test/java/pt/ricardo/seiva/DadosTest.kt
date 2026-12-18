package pt.ricardo.seiva

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

private val D = LocalDate.of(2026, 12, 18)

private fun item(
    id: String,
    dia: LocalDate = D,
    titulo: String = "T$id",
    resumo: String = "r",
    tema: Tema = Tema.BOTANICA,
    fonte: Fonte? = null,
    metodos: List<String> = emptyList()
) = Item(id, dia, tema, titulo, resumo, "", emptyList(), null, metodos, emptyList(), emptyList(), "", emptyList(), fonte, null, false)

class DadosTest {
    @Test fun leExemploDoAssets() {
        val itens = Leitor.itens(File("src/main/assets/novidades_exemplo.json").readText())
        assertEquals(3, itens.size)
        assertEquals(setOf(Tema.FISIOLOGIA, Tema.BOTANICA, Tema.DESTAQUE), itens.map { it.tema }.toSet())
        assertTrue(itens.all { it.exemplo && it.passos.size == 4 && it.sintese.isNotBlank() })
        assertEquals("≈ 2,4 mil milhões de anos", itens[2].numero?.valor)
        assertEquals(2, itens[0].metodos.size)
        assertEquals(2, itens[0].ideias.size)
    }

    @Test fun leFonteComTituloELigacao() {
        val json = """{"itens":[{"id":"a","data":"2026-12-18","titulo":"T",
            "fonte":{"tipo":"preprint","titulo":"Um titulo longo","revista":"bioRxiv","ano":2026,"doi":"10.1101/abc","url":""},
            "metodos":["a","b","c","d","e"],"ideias":["x"]}]}"""
        val i = Leitor.itens(json).single()
        assertEquals("Um titulo longo", i.fonte?.titulo)
        assertEquals("https://doi.org/10.1101/abc", i.fonte?.ligacao)
        assertEquals("Pré-publicação", i.fonte?.tipoLegivel)
        assertEquals("bioRxiv, 2026", i.fonte?.referencia)
        assertEquals(4, i.metodos.size) // no máximo 4
        val comUrl = Fonte("artigo", "t", "r", null, "10.1/x", "https://exemplo.pt/a")
        assertEquals("https://exemplo.pt/a", comUrl.ligacao)
        assertEquals("", Fonte("artigo", "t", "", null, "", "").ligacao)
    }

    @Test fun cartaoMalFormadoNaoEstragaOsOutros() {
        val itens = Leitor.itens("""{"itens":[{"id":"a"},{"id":"b","data":"2026-12-18","titulo":"ok"}]}""")
        assertEquals(listOf("b"), itens.map { it.id })
        assertEquals(emptyList<Item>(), Leitor.itens("isto nao e json"))
    }

    @Test fun nuncaMaisDeTresPorDia() {
        val todos = (1..6).map { item("i$it") } + item("velho", D.minusDays(1))
        val (dia, hoje) = Selecao.hoje(todos, D)
        assertEquals(D, dia)
        assertEquals(3, hoje.size)
        assertEquals(4, Selecao.arquivo(todos, hoje).size)
    }

    @Test fun semNadaDeHojeMostraODiaMaisRecente() {
        val todos = listOf(item("a", D.minusDays(3)), item("b", D.minusDays(1)), item("c", D.minusDays(1)))
        val (dia, hoje) = Selecao.hoje(todos, D)
        assertEquals(D.minusDays(1), dia)
        assertEquals(listOf("b", "c"), hoje.map { it.id })
        assertEquals(null to emptyList<Item>(), Selecao.hoje(emptyList(), D))
    }

    @Test fun textoParaCopiarTemTudoEOLinkNoFim() {
        val f = Fonte("artigo", "Título do artigo", "Plant Cell", 2026, "10.1105/x", "")
        val i = item("a", titulo = "Musgos", resumo = "Resumo curto", fonte = f, metodos = listOf("Fluorescência"))
            .copy(sintese = "Síntese.", ideias = listOf("Testar X"), autores = "Silva A et al.", instituicoes = listOf("FCUL"))
        val t = i.comoTexto()
        assertTrue(t.startsWith("Musgos\n\nResumo curto\n\nSíntese."))
        assertTrue("Métodos e espécies:\n- Fluorescência" in t)
        assertTrue("Sugestões para explorar (não vêm do artigo):\n- Testar X" in t)
        assertTrue("Autores: Silva A et al.\nInstituições: FCUL" in t)
        assertTrue(t.endsWith("Fonte: Título do artigo. Plant Cell, 2026\nhttps://doi.org/10.1105/x"))
        assertFalse(i.paraNota().startsWith("Musgos"))
        assertTrue(i.paraNota().startsWith("Resumo curto"))
    }

    @Test fun progressoSobreviveAoJsonELeFormatoAntigo() {
        val p = Progresso(setOf("a", "b"))
        assertEquals(p, Progresso.deJson(p.paraJson()))
        assertEquals(Progresso(setOf("x")), Progresso.deJson("""{"feitos":["x"]}"""))
        assertEquals(Progresso(), Progresso.deJson("lixo"))
        assertEquals(p, p.marcarLido("a"))
        assertEquals(3, p.marcarLido("c").lidos.size)
    }
}

class ArquivoTest {
    private val seg = LocalDate.of(2026, 12, 14) // segunda-feira

    @Test fun semanasComecamNaSegundaEVaoDaMaisRecenteParaAMaisAntiga() {
        val todos = listOf(item("dom", seg.plusDays(6)), item("seg", seg), item("antes", seg.minusDays(1)), item("muito", seg.minusDays(20)))
        val s = Semanas.agrupar(todos)
        assertEquals(3, s.size)
        assertEquals(seg, s[0].inicio)
        assertEquals(listOf("dom", "seg"), s[0].itens.map { it.id })
        assertEquals(seg.minusDays(7), s[1].inicio)
        assertEquals(seg.plusDays(6), s[0].fim)
        assertEquals(seg, Semanas.inicioDe(seg.plusDays(6)))
        assertEquals(seg.plusDays(7), Semanas.inicioDe(seg.plusDays(7)))
    }

    @Test fun pesquisaIgnoraAcentosEMaiusculasEExigeTodasAsPalavras() {
        val a = item("a", seg, titulo = "Desseca\u00e7\u00e3o em br\u00edofitas", resumo = "Musgos que secam")
        val b = item("b", seg.minusDays(1), titulo = "Estomas e luz", tema = Tema.FISIOLOGIA)
        val todos = listOf(b, a)
        assertEquals(listOf("a"), Pesquisa.filtrar(todos, "DESSECACAO", null).map { it.id })
        assertEquals(listOf("a"), Pesquisa.filtrar(todos, "briofitas musgos", null).map { it.id })
        assertEquals(emptyList<String>(), Pesquisa.filtrar(todos, "briofitas estomas", null).map { it.id })
        assertEquals(listOf("b"), Pesquisa.filtrar(todos, "", Tema.FISIOLOGIA).map { it.id })
        assertEquals(listOf("a", "b"), Pesquisa.filtrar(todos, "  ", null).map { it.id })
    }

    @Test fun pesquisaEncontraNosMetodosENoTituloDoArtigo() {
        val f = Fonte("artigo", "Chlorophyll fluorescence in Physcomitrium", "J Exp Bot", 2026, "", "")
        val i = item("a", fonte = f, metodos = listOf("Cultura in vitro de Physcomitrium patens"))
        assertEquals(1, Pesquisa.filtrar(listOf(i), "physcomitrium fluorescence", null).size)
        assertEquals(1, Pesquisa.filtrar(listOf(i), "IN VITRO", null).size)
        assertEquals(0, Pesquisa.filtrar(listOf(i), "diatomaceas", null).size)
    }

    @Test fun bibliotecaNuncaPerdeCartoesAntigos() {
        fun json(vararg ids: String) = """{"itens":[""" + ids.joinToString(",") {
            """{"id":"$it","data":"2026-12-18","titulo":"T $it"}"""
        } + "]}"
        val primeira = Leitor.mesclar(null, json("a", "b"))
        val segunda = Leitor.mesclar(primeira, json("b", "c")) // o servidor já só tem os dias recentes
        assertEquals(listOf("a", "b", "c"), Leitor.itens(segunda).map { it.id })
        val actualizado = Leitor.mesclar(segunda, """{"itens":[{"id":"a","data":"2026-12-18","titulo":"Novo"}]}""")
        assertEquals("Novo", Leitor.itens(actualizado).first { it.id == "a" }.titulo)
        assertEquals(3, Leitor.itens(Leitor.mesclar(segunda, "lixo")).size)
    }
}

class NotasTest {
    private fun nota(id: String, cad: String, ed: Long, titulo: String = "t$id", texto: String = "x") =
        Nota(id, cad, titulo, texto, null, 1L, ed)

    @Test fun cadernoSoltasExisteSempreENaoSeApaga() {
        val c = Caderneta()
        assertEquals(CADERNO_SOLTAS, c.cadernos.single().id)
        assertEquals(c, c.apagarCaderno(CADERNO_SOLTAS))
        assertEquals(c, c.renomear(CADERNO_SOLTAS, "Outro"))
        assertEquals(CADERNO_SOLTAS, Caderneta(cadernos = emptyList()).garantirSoltas().cadernos.first().id)
    }

    @Test fun criarRenomearEApagarCadernoSemPerderNotas() {
        var c = Caderneta().criarCaderno("COST Action", "k1").criarCaderno("   ", "k2")
        assertEquals(listOf(CADERNO_SOLTAS, "k1"), c.cadernos.map { it.id })
        c = c.renomear("k1", "COST dessecação").guardar(nota("n1", "k1", 5)).guardar(nota("n2", "k1", 9))
        assertEquals("COST dessecação", c.caderno("k1")?.nome)
        assertEquals(listOf("n2", "n1"), c.notasDe("k1").map { it.id })
        c = c.apagarCaderno("k1")
        assertNull(c.caderno("k1"))
        assertEquals(2, c.notasDe(CADERNO_SOLTAS).size)
    }

    @Test fun guardarNotaSubstituiAMesmaENotaApagadaSai() {
        var c = Caderneta().guardar(nota("a", CADERNO_SOLTAS, 1)).guardar(nota("a", CADERNO_SOLTAS, 2, titulo = "novo"))
        assertEquals(1, c.notas.size)
        assertEquals("novo", c.nota("a")?.titulo)
        c = c.apagarNota("a")
        assertNull(c.nota("a"))
    }

    @Test fun jsonDasNotasSobrevive() {
        val c = Caderneta().criarCaderno("Mestrado", "m").guardar(
            Nota("n", "m", "Ideia", "linha 1\n\nlinha 2", "exemplo-1", 10L, 20L)
        )
        val de = Caderneta.deJson(c.paraJson())
        assertEquals(c, de)
        assertEquals("linha 1", de.nota("n")?.excerto)
        assertEquals(Caderneta(), Caderneta.deJson("lixo"))
        assertEquals(Caderneta(), Caderneta.deJson(null))
    }

    @Test fun pesquisaDeNotasIgnoraAcentos() {
        val notas = listOf(
            nota("a", "x", 1, titulo = "Dessecação em musgos"),
            nota("b", "x", 5, texto = "ideia para diatomáceas")
        )
        assertEquals(listOf("a"), Pesquisa.filtrarNotas(notas, "dessecacao").map { it.id })
        assertEquals(listOf("b"), Pesquisa.filtrarNotas(notas, "DIATOMACEAS").map { it.id })
        assertEquals(listOf("b", "a"), Pesquisa.filtrarNotas(notas, "").map { it.id })
    }
}

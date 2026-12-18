package pt.ricardo.seiva

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/** Vocabulário de ícones que a tarefa agendada pode usar nos esquemas. */
val ICONES_DISPONIVEIS = listOf(
    "sol", "agua", "gota", "folha", "relva", "arvore", "floresta", "flor", "planta",
    "celula", "ciencia", "calor", "raio", "vento", "nuvem", "tempo", "aviso",
    "sobe", "desce", "terra", "mundo", "ideia", "olho"
)

fun iconePara(chave: String): ImageVector = when (chave.lowercase()) {
    "sol" -> Icons.Filled.WbSunny
    "agua" -> Icons.Filled.WaterDrop
    "gota" -> Icons.Filled.Opacity
    "folha" -> Icons.Filled.Eco
    "relva" -> Icons.Filled.Grass
    "arvore" -> Icons.Filled.Park
    "floresta" -> Icons.Filled.Forest
    "flor" -> Icons.Filled.LocalFlorist
    "planta" -> Icons.Filled.Spa
    "celula" -> Icons.Filled.Biotech
    "ciencia" -> Icons.Filled.Science
    "calor" -> Icons.Filled.Thermostat
    "raio" -> Icons.Filled.Bolt
    "vento" -> Icons.Filled.Air
    "nuvem" -> Icons.Filled.Cloud
    "tempo" -> Icons.Filled.Timer
    "aviso" -> Icons.Filled.Warning
    "sobe" -> Icons.Filled.TrendingUp
    "desce" -> Icons.Filled.TrendingDown
    "terra" -> Icons.Filled.Terrain
    "mundo" -> Icons.Filled.Public
    "ideia" -> Icons.Filled.Lightbulb
    "olho" -> Icons.Filled.Visibility
    else -> Icons.Filled.Eco
}

/** Folha desenhada com duas curvas; a ponta fica em (0,0) e a base em (0, comprimento). */
private fun caminhoFolha(comprimento: Float, largura: Float): Path = Path().apply {
    moveTo(0f, comprimento)
    cubicTo(-largura, comprimento * 0.7f, -largura * 0.8f, comprimento * 0.25f, 0f, 0f)
    cubicTo(largura * 0.8f, comprimento * 0.25f, largura, comprimento * 0.7f, 0f, comprimento)
    close()
}

private fun DrawScope.fundoDoTema(tema: Tema, cor: Color) {
    val w = size.width
    val h = size.height
    when (tema) {
        Tema.FISIOLOGIA -> {
            // Duas folhas grandes, muito suaves, a espreitar do canto
            withTransform({ translate(w * 0.96f, h * 0.05f); rotate(35f, Offset.Zero) }) {
                drawPath(caminhoFolha(h * 0.95f, h * 0.28f), cor.copy(alpha = 0.10f))
            }
            withTransform({ translate(w * 0.05f, h * 1.05f); rotate(-25f, Offset.Zero) }) {
                drawPath(caminhoFolha(h * 0.8f, h * 0.22f), cor.copy(alpha = 0.08f))
            }
        }
        Tema.BOTANICA -> {
            // Anéis concêntricos, como cortes de tronco ou células
            val centro = Offset(w * 0.92f, h * 0.95f)
            for (i in 1..5) {
                drawCircle(cor.copy(alpha = 0.11f - i * 0.012f), radius = h * 0.22f * i, center = centro, style = Stroke(width = 3f))
            }
            drawCircle(cor.copy(alpha = 0.09f), radius = h * 0.10f, center = Offset(w * 0.07f, h * 0.12f))
            drawCircle(cor.copy(alpha = 0.07f), radius = h * 0.06f, center = Offset(w * 0.16f, h * 0.30f))
        }
        Tema.DESTAQUE -> {
            // Grelha de pontos que se vai apagando
            val passo = h * 0.14f
            for (ix in 0 until 8) for (iy in 0 until 5) {
                val x = w - passo * (ix + 0.6f)
                val y = passo * (iy + 0.7f)
                drawCircle(cor.copy(alpha = (0.20f - ix * 0.022f - iy * 0.012f).coerceAtLeast(0.02f)), radius = 4.5f, center = Offset(x, y))
            }
        }
    }
}

/**
 * O cartão visual de uma novidade: fundo do tema, número em destaque (se houver)
 * e um esquema de até 4 passos ligados por setas. Lê-se em dez segundos.
 */
@Composable
fun CartaoVisual(item: Item, grande: Boolean, modifier: Modifier = Modifier) {
    val escuro = isSystemInDarkTheme()
    val c = item.tema.cores(escuro)
    val circulo = if (grande) 60.dp else 52.dp
    val icone = if (grande) 28.dp else 24.dp
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(c.suave)
    ) {
        Canvas(Modifier.matchParentSize()) { fundoDoTema(item.tema, c.forte) }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            if (item.imagemUrl != null) {
                AsyncImage(
                    model = item.imagemUrl,
                    contentDescription = item.titulo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                )
                Box(Modifier.size(12.dp))
            }
            item.numero?.let { n ->
                Column(Modifier.padding(bottom = 14.dp)) {
                    Text(
                        n.valor,
                        color = c.forte,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (grande) 46.sp else 38.sp,
                        lineHeight = if (grande) 50.sp else 42.sp
                    )
                    if (n.legenda.isNotBlank()) {
                        Text(n.legenda, color = c.sobreSuave, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (item.passos.isNotEmpty()) {
                // Poucos passos e rótulos curtos cabem lado a lado. Caso contrário, em coluna,
                // para nenhuma palavra ser cortada a meio.
                val emLinha = item.passos.size <= 3 && item.passos.all { p -> p.rotulo.length <= 12 }
                if (emLinha) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        item.passos.forEachIndexed { i, p ->
                            if (i > 0) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = c.forte.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .padding(top = circulo / 2 - 10.dp)
                                        .size(20.dp)
                                )
                            }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier.size(circulo).clip(CircleShape).background(c.forte.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(iconePara(p.icone), contentDescription = null, tint = c.forte, modifier = Modifier.size(icone))
                                }
                                Text(
                                    p.rotulo,
                                    color = c.sobreSuave,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(top = 8.dp, start = 2.dp, end = 2.dp)
                                )
                            }
                        }
                    }
                } else {
                    val pequeno = 44.dp
                    Column(Modifier.fillMaxWidth()) {
                        item.passos.forEachIndexed { i, p ->
                            if (i > 0) {
                                Box(Modifier.width(pequeno), contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.ArrowDownward,
                                        contentDescription = null,
                                        tint = c.forte.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(vertical = 2.dp).size(18.dp)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(pequeno).clip(CircleShape).background(c.forte.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(iconePara(p.icone), contentDescription = null, tint = c.forte, modifier = Modifier.size(22.dp))
                                }
                                Text(
                                    p.rotulo,
                                    color = c.sobreSuave,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(start = 14.dp).weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

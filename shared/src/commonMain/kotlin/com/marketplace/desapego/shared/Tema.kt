package com.marketplace.desapego.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Papel {
    val fundo = Color(0xFFFBFAF2)
    val cartao = Color(0xFFFFFFFF)
    val tinta = Color(0xFF33353B)
    val linha = Color(0xFFC3D6F0)
    val margem = Color(0xFFD8455B)
    val suave = Color(0xFF4A4D55)
    val destaque = Color(0xFF1F7A50)
    val aviso = Color(0xFFB3261E)

    val verde = Color(0xFF1F7A50)
    val verdeClaro = Color(0xFF5FD39A)
    val amarelo = Color(0xFFFFD447)
    val amareloClaro = Color(0xFFFFE27A)
    val papelao = Color(0xFFE9E4D0)
    val azul = Color(0xFFC3D6F0)
    val vermelhoMargem = Color(0xFFD8455B)
    val cinzaFuro = Color(0xFF8B8F99)
    val textoSecundario = Color(0xFF4A4D55)
    val placeholder = Color(0xFF5B5E67)
    val erro = Color(0xFFB3261E)
    val fundoErro = Color(0xFFFFF4F2)
    val conversaAtiva = Color(0xFFFFF6C9)
    val edicao = Color(0xFFFFFBE6)
    val fotoFundo = Color(0xFFE8F0FB)
    val faixaEscura = Color(0xFF2B2D33)
    val textoFaixa = Color(0xFFE4E1D4)
    val branco = Color(0xFFFFFFFF)
    val acento = Color(0xFFFF6A3D)

    val forma = Formas.cartao
}

object Formas {
    val botao = RoundedCornerShape(
        topStart = 10.dp, topEnd = 6.dp, bottomEnd = 11.dp, bottomStart = 7.dp,
    )
    val botaoNav = RoundedCornerShape(
        topStart = 8.dp, topEnd = 5.dp, bottomEnd = 9.dp, bottomStart = 6.dp,
    )
    val botaoPequeno = RoundedCornerShape(
        topStart = 7.dp, topEnd = 5.dp, bottomEnd = 8.dp, bottomStart = 5.dp,
    )
    val cartao = RoundedCornerShape(
        topStart = 14.dp, topEnd = 9.dp, bottomEnd = 13.dp, bottomStart = 10.dp,
    )
    val anuncio = RoundedCornerShape(
        topStart = 12.dp, topEnd = 8.dp, bottomEnd = 11.dp, bottomStart = 9.dp,
    )
    val campo = RoundedCornerShape(
        topStart = 9.dp, topEnd = 6.dp, bottomEnd = 10.dp, bottomStart = 7.dp,
    )
    val categoria = RoundedCornerShape(
        topStart = 10.dp, topEnd = 7.dp, bottomEnd = 11.dp, bottomStart = 8.dp,
    )
    val mini = RoundedCornerShape(
        topStart = 10.dp, topEnd = 7.dp, bottomEnd = 10.dp, bottomStart = 8.dp,
    )
    val pildula = RoundedCornerShape(50)
    val fita = RoundedCornerShape(4.dp)
    val erro = RoundedCornerShape(8.dp)
}

object Tipografia {
    val corpo = FontFamily.SansSerif
    val mao = FontFamily.Cursive
    val mono = FontFamily.Monospace
}

enum class VarianteBotao { ACENTO, ESCURO, TRANSPARENTE, VERDE, ERRO }

fun precoTexto(valor: Double?): String {
    if (valor == null) return "Valor a combinar"
    val centavos = kotlin.math.round(valor * 100).toLong()
    val parteInteira = centavos / 100
    val parteDecimal = (centavos % 100).toString().padStart(2, '0')
    return "R$ $parteInteira,$parteDecimal"
}

fun decimalTexto(valor: Double): String = valor.toString()

private fun DrawScope.sombraDuradica(dx: Dp, dy: Dp, cor: Color, forma: RoundedCornerShape) {
    val offset = dx.toPx()
    val deslocamento = dy.toPx()
    val raio = 6.dp.toPx()
    drawRoundRect(
        color = cor,
        topLeft = Offset(offset, deslocamento),
        size = Size(size.width, size.height),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(raio, raio),
    )
}

fun Modifier.sombra(
    dx: Dp = 3.dp,
    dy: Dp = 4.dp,
    cor: Color = Papel.tinta,
    forma: RoundedCornerShape = Formas.cartao,
): Modifier = drawBehind { sombraDuradica(dx, dy, cor, forma) }

fun Modifier.papelRulado(
    espacamento: Dp = 48.dp,
    margem: Boolean = true,
): Modifier = drawBehind {
    val passo = espacamento.toPx()
    var posicao = 0f
    while (posicao < size.height) {
        drawLine(
            color = Papel.azul,
            start = Offset(0f, posicao),
            end = Offset(size.width, posicao),
            strokeWidth = 1.dp.toPx(),
        )
        posicao += passo
    }
    if (margem) {
        val x = 72.dp.toPx()
        drawLine(
            color = Papel.vermelhoMargem.copy(alpha = 0.7f),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 2.dp.toPx(),
        )
    }
}

fun Modifier.hachuraFoto(): Modifier = drawBehind {
    var x = -size.height
    while (x < size.width) {
        drawLine(
            color = Papel.azul,
            start = Offset(x, 0f),
            end = Offset(x + size.height, size.height),
            strokeWidth = 2.dp.toPx(),
        )
        x += 16.dp.toPx()
    }
}

@Composable
fun PapelCartao(
    modifier: Modifier = Modifier,
    sombra: Boolean = true,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .then(if (sombra) Modifier.sombra(4.dp, 5.dp, forma = Formas.cartao) else Modifier)
            .clip(Formas.cartao)
            .background(Papel.cartao)
            .border(2.dp, Papel.tinta, Formas.cartao)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = conteudo,
    )
}

@Composable
fun PapelBotao(
    texto: String,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    destaque: Boolean = false,
    variante: VarianteBotao = if (destaque) VarianteBotao.ESCURO else VarianteBotao.ACENTO,
    aoClicar: () -> Unit = {},
) {
    val fundo = when (variante) {
        VarianteBotao.ACENTO -> Papel.acento
        VarianteBotao.ESCURO -> Papel.tinta
        VarianteBotao.VERDE -> Papel.verde
        VarianteBotao.ERRO -> Papel.erro
        VarianteBotao.TRANSPARENTE -> Papel.cartao
    }
    val textoCor = when (variante) {
        VarianteBotao.TRANSPARENTE -> Papel.tinta
        VarianteBotao.VERDE, VarianteBotao.ERRO -> Papel.branco
        else -> Papel.fundo
    }
    Button(
        onClick = aoClicar,
        enabled = habilitado,
        shape = Formas.botao,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp,
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = fundo,
            contentColor = textoCor,
            disabledContainerColor = Papel.azul.copy(alpha = 0.4f),
            disabledContentColor = Papel.textoSecundario,
        ),
        modifier = modifier
            .height(48.dp)
            .then(
                if (habilitado) Modifier.sombra(3.dp, 4.dp, forma = Formas.botao) else Modifier
            )
            .border(2.dp, Papel.tinta, Formas.botao),
    ) {
        Text(texto, fontFamily = Tipografia.corpo, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

@Composable
fun PapelChip(
    texto: String,
    selecionado: Boolean,
    aoClicar: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(Formas.pildula)
            .background(if (selecionado) Papel.tinta else Papel.fundo)
            .border(2.dp, Papel.tinta, Formas.pildula)
            .clickable(onClick = aoClicar)
            .height(44.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            texto,
            color = if (selecionado) Papel.fundo else Papel.tinta,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun TituloMao(texto: String, tamanho: androidx.compose.ui.unit.TextUnit = 38.sp) {
    Text(
        texto,
        color = Papel.tinta,
        fontFamily = Tipografia.mao,
        fontWeight = FontWeight.Bold,
        fontSize = tamanho,
        lineHeight = tamanho * 1.15f,
    )
}

@Composable
fun MarcaTexto(
    trecho: String,
    marca: String,
    tamanho: androidx.compose.ui.unit.TextUnit = 38.sp,
) {
    val inicio = trecho.indexOf(marca)
    if (inicio < 0) {
        TituloMao(trecho, tamanho)
        return
    }
    val texto = buildAnnotatedString {
        append(trecho.substring(0, inicio))
        withStyle(SpanStyle(background = Papel.amarelo)) {
            append(marca)
        }
        append(trecho.substring(inicio + marca.length))
    }
    Text(
        texto,
        color = Papel.tinta,
        fontFamily = Tipografia.mao,
        fontWeight = FontWeight.Bold,
        fontSize = tamanho,
        lineHeight = tamanho * 1.15f,
    )
}

@Composable
fun TituloPagina(titulo: String, subtitulo: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        TituloMao(titulo, 40.sp)
        subtitulo?.let { Text(it, color = Papel.textoSecundario, fontSize = 15.sp) }
    }
}

@Composable
fun Etiqueta(
    texto: String,
    cor: Color = Papel.verde,
    tamanho: androidx.compose.ui.unit.TextUnit = 13.sp,
) {
    Text(
        texto.uppercase(),
        color = cor,
        fontFamily = Tipografia.mono,
        fontWeight = FontWeight.Medium,
        fontSize = tamanho,
        letterSpacing = 1.sp,
    )
}

@Composable
fun Rotulo(texto: String) {
    Text(
        texto.uppercase(),
        color = Papel.textoSecundario,
        fontFamily = Tipografia.corpo,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 0.7.sp,
    )
}

@Composable
fun CampoTexto(
    rotulo: String,
    valor: String,
    secreto: Boolean = false,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    aoMudar: (String) -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Rotulo(rotulo)
        OutlinedTextField(
            value = valor,
            onValueChange = aoMudar,
            placeholder = { if (placeholder.isNotBlank()) Text(placeholder, color = Papel.placeholder) },
            singleLine = true,
            shape = Formas.campo,
            visualTransformation = if (secreto) PasswordVisualTransformation() else VisualTransformation.None,
            textStyle = TextStyle(fontFamily = Tipografia.corpo, fontSize = 16.sp, color = Papel.tinta),
            modifier = Modifier.fillMaxWidth().height(56.dp),
        )
    }
}

@Composable
fun Carregando(mensagem: String = "Carregando anúncios...") {
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Etiqueta("Carregando")
        Text(mensagem, color = Papel.textoSecundario, fontSize = 16.sp)
    }
}

@Composable
fun EstadoVazio(mensagem: String, acao: String? = null, aoClicar: () -> Unit = {}) {
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Etiqueta("Sem resultados")
        Text(mensagem, color = Papel.tinta, fontSize = 16.sp)
        acao?.let {
            Spacer(modifier = Modifier.height(4.dp))
            PapelBotao(it, variante = VarianteBotao.ESCURO, aoClicar = aoClicar)
        }
    }
}

@Composable
fun EstadoErro(mensagem: String, aoTentar: () -> Unit) {
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Etiqueta("Não foi possível concluir", cor = Papel.erro)
        Text(mensagem, color = Papel.erro, fontSize = 15.sp)
        PapelBotao("Tentar novamente", aoClicar = aoTentar)
    }
}

@Composable
fun LinhaResumo(rotulo: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(rotulo, color = Papel.textoSecundario, fontSize = 13.sp)
        Text(valor, color = Papel.tinta, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

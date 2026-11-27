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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Papel {
    val fundo = Color(0xFFFBFAF2)
    val cartao = Color(0xFFFFFFFF)
    val tinta = Color(0xFF33353B)
    val linha = Color(0xFFC3D6F0)
    val margem = Color(0xFFD8455B)
    val suave = Color(0xFF6B6A68)
    val destaque = Color(0xFF2F6F63)
    val aviso = Color(0xFFB54708)

    val forma = RoundedCornerShape(
        topStart = 12.dp,
        topEnd = 8.dp,
        bottomEnd = 11.dp,
        bottomStart = 9.dp,
    )
}

fun precoTexto(valor: Double?): String {
    if (valor == null) return "Valor a combinar"
    val centavos = kotlin.math.round(valor * 100).toLong()
    val parteInteira = centavos / 100
    val parteDecimal = (centavos % 100).toString().padStart(2, '0')
    return "R$ $parteInteira,$parteDecimal"
}

fun decimalTexto(valor: Double): String = valor.toString()

fun Modifier.papelRulado(): Modifier = drawBehind {
    val espacamento = 40.dp.toPx()
    var posicao = 0f
    while (posicao < size.height) {
        drawLine(
            color = Papel.linha,
            start = Offset(0f, posicao),
            end = Offset(size.width, posicao),
            strokeWidth = 1.dp.toPx(),
        )
        posicao += espacamento
    }
    val xMargem = 72.dp.toPx()
    drawLine(
        color = Papel.margem.copy(alpha = 0.7f),
        start = Offset(xMargem, 0f),
        end = Offset(xMargem, size.height),
        strokeWidth = 2.dp.toPx(),
    )
}

@Composable
fun PapelCartao(
    modifier: Modifier = Modifier,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(Papel.forma)
            .background(Papel.cartao)
            .border(2.dp, Papel.tinta, Papel.forma)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = conteudo,
    )
}

@Composable
fun PapelBotao(
    texto: String,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    destaque: Boolean = false,
    aoClicar: () -> Unit = {},
) {
    Button(
        onClick = aoClicar,
        enabled = habilitado,
        shape = Papel.forma,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (destaque) Papel.tinta else Papel.cartao,
            contentColor = if (destaque) Papel.cartao else Papel.tinta,
            disabledContainerColor = Papel.linha.copy(alpha = 0.4f),
            disabledContentColor = Papel.suave,
        ),
        modifier = modifier
            .height(48.dp)
            .border(2.dp, Papel.tinta, Papel.forma),
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun PapelChip(
    texto: String,
    selecionado: Boolean,
    aoClicar: () -> Unit,
) {
    val forma = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(forma)
            .background(if (selecionado) Papel.tinta else Papel.cartao)
            .border(2.dp, Papel.tinta, forma)
            .clickable(onClick = aoClicar)
            .height(44.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            texto,
            color = if (selecionado) Papel.cartao else Papel.tinta,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun TituloPagina(titulo: String, subtitulo: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(titulo, color = Papel.tinta, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        subtitulo?.let {
            Text(it, color = Papel.suave, fontSize = 13.sp)
        }
    }
}

@Composable
fun Etiqueta(texto: String) {
    Text(
        texto.uppercase(),
        color = Papel.suave,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
fun CampoTexto(
    rotulo: String,
    valor: String,
    secreto: Boolean = false,
    modifier: Modifier = Modifier,
    aoMudar: (String) -> Unit = {},
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        label = { Text(rotulo) },
        singleLine = true,
        visualTransformation = if (secreto) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun Carregando(mensagem: String = "Carregando informações...") {
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Etiqueta("Carregando")
        Text(mensagem, color = Papel.tinta, fontSize = 14.sp)
    }
}

@Composable
fun EstadoVazio(mensagem: String, acao: String? = null, aoClicar: () -> Unit = {}) {
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Etiqueta("Sem resultados")
        Text(mensagem, color = Papel.tinta, fontSize = 14.sp)
        acao?.let {
            Spacer(modifier = Modifier.height(4.dp))
            PapelBotao(it, aoClicar = aoClicar)
        }
    }
}

@Composable
fun EstadoErro(mensagem: String, aoTentar: () -> Unit) {
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Etiqueta("Não foi possível concluir")
        Text(mensagem, color = Papel.aviso, fontSize = 14.sp)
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
        Text(rotulo, color = Papel.suave, fontSize = 13.sp)
        Text(valor, color = Papel.tinta, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

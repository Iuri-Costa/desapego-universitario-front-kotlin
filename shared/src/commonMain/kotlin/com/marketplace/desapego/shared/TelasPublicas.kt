package com.marketplace.desapego.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val categoriasVitrine: List<Pair<String?, String>> = listOf(
    null to "Todas",
    "LIVROS" to "Livros",
    "ELETRONICOS" to "Eletrônicos",
    "ENGENHARIA" to "Engenharia",
    "COMPUTACAO" to "Computação",
    "MOVEIS" to "Móveis",
    "VESTUARIO" to "Vestuário",
    "PAPELARIA" to "Papelaria",
    "OUTROS" to "Outros",
)

@Composable
fun TelaLanding(amb: Ambiente) {
    val lista = rememberLazyListState()
    val escopo = rememberCoroutineScope()
    var categoria by remember { mutableStateOf<String?>(null) }
    var recentes by remember { mutableStateOf<List<AnuncioDto>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var tentativa by remember { mutableIntStateOf(0) }

    LaunchedEffect(categoria, tentativa) {
        carregando = true
        erro = null
        try {
            recentes = amb.api.buscarAnuncios(
                FiltroAnuncio(categoria = categoria, size = 4),
            ).content
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar os anúncios."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        state = lista,
        modifier = Modifier.fillMaxSize().background(Papel.fundo),
        contentPadding = PaddingValues(bottom = 36.dp),
    ) {
        item { BarraDecorativa() }

        item {
            CabecalhoLanding(amb) { indice ->
                escopo.launch { lista.animateScrollToItem(indice) }
            }
        }

        item { HeroLanding(amb) }

        item { Estatisticas() }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Etiqueta("Direto do campus", cor = Papel.verde)
                TituloMao("Os últimos itens anunciados por outros estudantes", 34.sp)
                ChipsCategoria(categoria) { categoria = it }
                when {
                    carregando -> Carregando("Carregando anúncios...")
                    erro != null -> EstadoErro("Não foi possível carregar os anúncios.") { tentativa++ }
                    recentes.isEmpty() -> EstadoVazio(
                        "Nenhum anúncio nessa categoria ainda.",
                        "Seja o primeiro a anunciar",
                    ) { aoAnunciar(amb) }
                    else -> GradeAnuncios(recentes, amb)
                }
                Text(
                    "Ver todos os anúncios →",
                    color = Papel.verde,
                    fontFamily = Tipografia.mono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { amb.navegador.abrir(Tela.ANUNCIOS) },
                )
            }
        }

        item { FaixaPassos() }

        item { ChamadaAnunciar(amb) }

        item { Depoimentos() }

        item { Rodape() }
    }
}

@Composable
fun TelaAnuncios(amb: Ambiente) {
    val escopo = rememberCoroutineScope()
    var categoria by remember { mutableStateOf<String?>(null) }
    var itens by remember { mutableStateOf<List<AnuncioDto>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var tentativa by remember { mutableIntStateOf(0) }

    LaunchedEffect(categoria, tentativa) {
        carregando = true
        erro = null
        try {
            itens = amb.api.buscarAnuncios(
                FiltroAnuncio(categoria = categoria, size = 20),
            ).content
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar os anúncios."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Papel.fundo),
        contentPadding = PaddingValues(bottom = 40.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Marca(tamanho = 30.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!amb.logado) {
                        Text(
                            "Entrar",
                            color = Papel.tinta,
                            fontFamily = Tipografia.corpo,
                            fontSize = 14.sp,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable { amb.navegador.ir(Tela.ENTRAR) },
                        )
                        PapelBotao("Anunciar algo", variante = VarianteBotao.ACENTO) { aoAnunciar(amb) }
                    } else {
                        Text(
                            "Olá, Marina",
                            color = Papel.tinta,
                            fontFamily = Tipografia.corpo,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                        )
                        PapelBotao(
                            "Sair",
                            variante = VarianteBotao.TRANSPARENTE,
                            aoClicar = {
                                escopo.launch {
                                    try {
                                        amb.api.logout()
                                    } catch (_: Exception) {
                                    } finally {
                                        amb.aoMudarSessao()
                                        amb.navegador.reiniciar(Tela.LANDING)
                                    }
                                }
                            },
                        )
                        Box(modifier = Modifier.height(24.dp).width(2.dp).background(Papel.tinta))
                        PapelBotao("Anunciar algo", variante = VarianteBotao.ACENTO) { aoAnunciar(amb) }
                    }
                }
            }
        }

        item {
            CartaoRulado(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Etiqueta("Tudo que tá rolando no campus", cor = Papel.verde)
                MarcaTexto("Anúncios", "Anúncios", 44.sp)
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                ChipsCategoria(categoria) { categoria = it }
                when {
                    carregando -> Carregando("Carregando anúncios...")
                    erro != null -> EstadoErro("Não foi possível carregar os anúncios.") { tentativa++ }
                    itens.isEmpty() && categoria == null -> EstadoVazio(
                        "Ainda não tem nenhum anúncio publicado.",
                        "Seja o primeiro a anunciar",
                    ) { aoAnunciar(amb) }
                    itens.isEmpty() -> EstadoVazio(
                        "Nenhum anúncio nessa categoria ainda.",
                        "Seja o primeiro a anunciar",
                    ) { aoAnunciar(amb) }
                    else -> GradeAnuncios(itens, amb)
                }
            }
        }
    }
}

@Composable
fun TelaDetalheAnuncio(amb: Ambiente) {
    var anuncio by remember { mutableStateOf<AnuncioDto?>(null) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var tentativa by remember { mutableIntStateOf(0) }
    val id = amb.anuncioId

    LaunchedEffect(id, tentativa) {
        carregando = true
        erro = null
        anuncio = null
        try {
            anuncio = amb.api.anuncio(id)
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar o anúncio."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Papel.fundo),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "← Voltar",
                    color = Papel.tinta,
                    fontFamily = Tipografia.mono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { amb.navegador.voltarOuIr(Tela.ANUNCIOS) },
                )
                Marca(tamanho = 26.sp)
            }
        }

        if (carregando) {
            item { Carregando("Carregando o anúncio...") }
        }

        val atual = anuncio
        if (!carregando && (erro != null || atual == null)) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    EstadoVazio(
                        "Não achei esse anúncio. Pode já ter sido removido.",
                        "Ver todos os anúncios",
                    ) { amb.navegador.abrir(Tela.ANUNCIOS) }
                }
            }
        }

        atual?.let { detalhe ->
            item { ArtigoDetalhe(detalhe) }
            item { ContatoDetalhe(amb, detalhe) }
            item { BilheteEntrega() }
        }
    }
}

@Composable
private fun BarraDecorativa() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .background(Papel.papelao)
            .drawBehind {
                val y = size.height - 2.dp.toPx()
                drawLine(Papel.tinta, Offset(0f, y), Offset(size.width, y), 2.dp.toPx())
            },
    )
}

@Composable
private fun Marca(modifier: Modifier = Modifier, tamanho: TextUnit = 32.sp) {
    Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
        Text(
            "desapego",
            color = Papel.tinta,
            fontFamily = Tipografia.mao,
            fontWeight = FontWeight.Bold,
            fontSize = tamanho,
        )
        Text(
            ".",
            color = Papel.verde,
            fontFamily = Tipografia.mao,
            fontWeight = FontWeight.Bold,
            fontSize = tamanho,
        )
    }
}

@Composable
private fun CabecalhoLanding(amb: Ambiente, rolarPara: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Marca()
        Spacer(modifier = Modifier.width(12.dp))
        Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                "Como funciona",
                color = Papel.tinta,
                fontFamily = Tipografia.corpo,
                fontSize = 14.sp,
                modifier = Modifier.clickable { rolarPara(5) },
            )
            Text(
                "Anúncios recentes",
                color = Papel.tinta,
                fontFamily = Tipografia.corpo,
                fontSize = 14.sp,
                modifier = Modifier.clickable { rolarPara(4) },
            )
            PapelBotao("Ver anúncios", variante = VarianteBotao.ESCURO) {
                amb.navegador.abrir(Tela.ANUNCIOS)
            }
        }
    }
}

@Composable
private fun CartaoRulado(
    modifier: Modifier = Modifier,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .sombra(4.dp, 5.dp, forma = Formas.cartao)
            .clip(Formas.cartao)
            .background(Papel.cartao)
            .papelRulado()
            .border(2.dp, Papel.tinta, Formas.cartao)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        content = conteudo,
    )
}

@Composable
private fun HeroLanding(amb: Ambiente) {
    CartaoRulado(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Etiqueta("Feito para quem estuda na Unifor", cor = Papel.verde)
        MarcaTexto(
            "Aquele trambolho parado no quarto pode virar dinheiro no bolso de outro aluno",
            "dinheiro no bolso",
            52.sp,
        )
        Text(
            "Marketplace simples para comprar, vender e trocar entre universitários. " +
                "Sem taxa, sem frete, só combinar e entregar em mãos no campus.",
            color = Papel.textoSecundario,
            fontSize = 16.sp,
            lineHeight = 26.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PapelBotao(
                "Ver anúncios",
                modifier = Modifier.weight(1f),
                variante = VarianteBotao.ESCURO,
            ) { amb.navegador.abrir(Tela.ANUNCIOS) }
            PapelBotao(
                "Anunciar algo",
                modifier = Modifier.weight(1f),
                variante = VarianteBotao.TRANSPARENTE,
            ) { aoAnunciar(amb) }
        }
    }
}

@Composable
private fun Estatisticas() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Estatistica("180+", "itens já desapegados", Modifier.weight(1f))
        Estatistica("450+", "estudantes usando", Modifier.weight(1f))
        Estatistica(
            "R$ 12k",
            "movimentados na economia circular do campus",
            Modifier.weight(1f),
        )
    }
}

@Composable
private fun Estatistica(numero: String, rotulo: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            numero,
            color = Papel.verde,
            fontFamily = Tipografia.mono,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
        )
        Text(
            rotulo,
            color = Papel.textoSecundario,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ChipsCategoria(selecionada: String?, aoSelecionar: (String?) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        categoriasVitrine.forEach { (valor, rotulo) ->
            PapelChip(rotulo, selecionada == valor) { aoSelecionar(valor) }
        }
    }
}

@Composable
private fun GradeAnuncios(itens: List<AnuncioDto>, amb: Ambiente) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val colunas = ((maxWidth.value + 36f) / (280f + 36f)).toInt().coerceAtLeast(1)
        Column(verticalArrangement = Arrangement.spacedBy(36.dp)) {
            itens.chunked(colunas).forEach { linha ->
                Row(horizontalArrangement = Arrangement.spacedBy(36.dp)) {
                    linha.forEach { anuncio ->
                        Box(modifier = Modifier.weight(1f)) {
                            CartaoAnuncio(anuncio) { abrirAnuncio(amb, anuncio) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaoAnuncio(anuncio: AnuncioDto, aoAbrir: () -> Unit) {
    PapelCartao(modifier = Modifier.clickable(onClick = aoAbrir)) {
        CaixaFotoPlaceholder(140.dp)
        PildulaCategoria(anuncio.categoria)
        Text(
            anuncio.titulo,
            color = Papel.tinta,
            fontFamily = Tipografia.mao,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
        )
        anuncio.descricao?.takeIf { it.isNotBlank() }?.let {
            Text(
                it,
                color = Papel.textoSecundario,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            if (anuncio.tipo == "DOACAO") "Doação" else precoTexto(anuncio.preco),
            color = Papel.verde,
            fontFamily = Tipografia.mono,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
        )
        PapelBotao(textoContato(anuncio.contato), variante = VarianteBotao.ACENTO) { aoAbrir() }
    }
}

@Composable
private fun CaixaFotoPlaceholder(altura: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(altura)
            .clip(Formas.anuncio)
            .background(Papel.fotoFundo)
            .hachuraFoto()
            .border(2.dp, Papel.tinta, Formas.anuncio),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "Sem foto",
            color = Papel.placeholder,
            fontFamily = Tipografia.mono,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun PildulaCategoria(categoria: String, cor: Color = Papel.verde) {
    Box(
        modifier = Modifier
            .clip(Formas.pildula)
            .background(cor)
            .border(1.dp, Papel.tinta, Formas.pildula)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Etiqueta(rotuloCategoria(categoria), cor = Papel.branco, tamanho = 10.sp)
    }
}

@Composable
private fun FaixaPassos() {
    Box(
        modifier = Modifier.fillMaxWidth().background(Papel.faixaEscura)
            .padding(horizontal = 24.dp, vertical = 28.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Etiqueta("Funciona em três passos", cor = Papel.verdeClaro)
            Text(
                "Funciona em três passos",
                color = Papel.textoFaixa,
                fontFamily = Tipografia.mao,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
            )
            PassoFaixa(
                "1",
                "Tira foto do que não usa mais",
                "Aquele livro do primeiro semestre, a cadeira gamer, o carregador sobrando.",
            )
            PassoFaixa(
                "2",
                "Publica em menos de um minuto",
                "Preço, categoria e uma descrição curta. Sem burocracia, sem taxa.",
            )
            PassoFaixa(
                "3",
                "Combina a entrega no campus",
                "Fala direto com quem se interessou e resolve pessoalmente, sem intermediário.",
            )
        }
    }
}

@Composable
private fun PassoFaixa(numero: String, titulo: String, descricao: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(Formas.pildula)
                .background(Papel.amarelo)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            Text(
                numero,
                color = Papel.tinta,
                fontFamily = Tipografia.mono,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                titulo,
                color = Papel.textoFaixa,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
            Text(
                descricao,
                color = Papel.textoFaixa.copy(alpha = 0.82f),
                fontSize = 14.sp,
                lineHeight = 22.sp,
            )
        }
    }
}

@Composable
private fun ChamadaAnunciar(amb: Ambiente) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .sombra(4.dp, 5.dp, forma = Formas.cartao)
            .clip(Formas.cartao)
            .background(Papel.acento)
            .border(2.dp, Papel.tinta, Formas.cartao)
            .padding(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            TituloMao("Tá com trambolho parado aí?", 34.sp)
            Text(
                "Publica em menos de um minuto e deixa outro aluno dar um novo uso pra isso.",
                color = Papel.tinta,
                fontSize = 16.sp,
                lineHeight = 26.sp,
            )
            PapelBotao("Quero anunciar", variante = VarianteBotao.ESCURO) { aoAnunciar(amb) }
        }
    }
}

@Composable
private fun Depoimentos() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TituloMao("Quem já desapegou", 34.sp)
        Depoimento(
            "\"Vendi três livros de Cálculo que estavam juntando poeira na estante em dois dias.\"",
            "Aluna do 4º semestre",
        )
        Depoimento(
            "\"Comprei uma cadeira de escritório por um terço do preço, de alguém do meu próprio bloco.\"",
            "Aluno do 2º semestre",
        )
        Depoimento(
            "\"Antes de formar, desapeguei de quase tudo do apartamento. Bem mais fácil que vender no grupo do WhatsApp.\"",
            "Aluna formanda",
        )
    }
}

@Composable
private fun Depoimento(citacao: String, autor: String) {
    PapelCartao {
        Text(
            citacao,
            color = Papel.tinta,
            fontFamily = Tipografia.mao,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            lineHeight = 28.sp,
        )
        Etiqueta(autor, cor = Papel.textoSecundario, tamanho = 11.sp)
    }
}

@Composable
private fun Rodape() {
    Box(
        modifier = Modifier.fillMaxWidth().background(Papel.papelao)
            .border(2.dp, Papel.tinta)
            .padding(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Marca(tamanho = 30.sp)
            Text(
                "Feito por estudante, para estudante.",
                color = Papel.textoSecundario,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun ArtigoDetalhe(anuncio: AnuncioDto) {
    PapelCartao(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .sombra(5.dp, 6.dp, forma = Formas.cartao),
        sombra = false,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(Formas.anuncio)
                .background(Papel.fotoFundo)
                .hachuraFoto()
                .border(2.dp, Papel.tinta, Formas.anuncio),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Sem foto",
                color = Papel.placeholder,
                fontFamily = Tipografia.mono,
                fontSize = 14.sp,
            )
            Box(
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                    .clip(Formas.pildula)
                    .background(Papel.verde)
                    .border(1.dp, Papel.tinta, Formas.pildula)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Etiqueta(rotuloCategoria(anuncio.categoria), cor = Papel.branco, tamanho = 11.sp)
            }
        }
        TituloMao(anuncio.titulo, 42.sp)
        val preco = if (anuncio.tipo == "DOACAO") "Doação" else precoTexto(anuncio.preco)
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(background = Papel.amarelo, color = Papel.verde)) {
                    append(preco)
                }
            },
            fontFamily = Tipografia.mono,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
        )
        anuncio.descricao?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = Papel.tinta, fontSize = 16.sp, lineHeight = 26.sp)
        }
    }
}

@Composable
private fun ContatoDetalhe(amb: Ambiente, anuncio: AnuncioDto) {
    val contato = anuncio.contato?.takeIf { it.isNotBlank() }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (contato != null) {
            PapelBotao(textoContato(contato), variante = VarianteBotao.ACENTO) {
                amb.navegador.ir(if (amb.logado) Tela.CONVERSA else Tela.ENTRAR)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().background(Papel.fundo)
                    .bordaTracejada()
                    .padding(18.dp),
            ) {
                Text(
                    "Quem anunciou não deixou contato pra esse item.",
                    color = Papel.tinta,
                    fontSize = 15.sp,
                )
            }
        }
    }
}

@Composable
private fun BilheteEntrega() {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { rotationZ = -2.5f }
                .sombra(3.dp, 4.dp, forma = Formas.fita)
                .clip(Formas.fita)
                .background(Papel.amarelo)
                .border(2.dp, Papel.tinta, Formas.fita)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                "Combina a entrega no campus, em mãos.",
                color = Papel.tinta,
                fontFamily = Tipografia.mao,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )
        }
    }
}

private fun Modifier.bordaTracejada(): Modifier = drawBehind {
    val espessura = 2.dp.toPx()
    val raio = 8.dp.toPx()
    val caminho = Path().apply {
        addRoundRect(
            RoundRect(
                left = espessura / 2,
                top = espessura / 2,
                right = size.width - espessura / 2,
                bottom = size.height - espessura / 2,
                cornerRadius = CornerRadius(raio, raio),
            ),
        )
    }
    drawPath(
        path = caminho,
        color = Papel.tinta,
        style = Stroke(
            width = espessura,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
        ),
    )
}

private fun textoContato(contato: String?): String {
    val valor = contato?.trim().orEmpty()
    return if (valor.contains("@") || valor.isBlank()) {
        "Chamar no E-mail"
    } else {
        "Chamar no WhatsApp"
    }
}

private fun rotuloCategoria(categoria: String): String {
    val valor = categoria.trim().uppercase()
    if (valor.isBlank()) return "Outros"
    return categoriasVitrine.firstOrNull { it.first == valor }?.second
        ?: categoria.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
}

private fun aoAnunciar(amb: Ambiente) {
    amb.navegador.ir(if (amb.logado) Tela.ANUNCIAR else Tela.ENTRAR)
}

private fun abrirAnuncio(amb: Ambiente, anuncio: AnuncioDto) {
    amb.aoSelecionarAnuncio(anuncio.id)
    amb.navegador.ir(Tela.DETALHE)
}

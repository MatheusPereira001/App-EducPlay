package com.example.myapplication

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Tela que exibe e exporta as estatísticas de desempenho do jogador
@Composable
fun ReportScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    // Gerencia o botão voltar nativo do celular
    BackHandler(enabled = true) {
        onBack()
    }

    // Recupera o nome do usuário salvo localmente
    val userPrefs = context.getSharedPreferences("user_data", Context.MODE_PRIVATE)
    val userName = userPrefs.getString("user_name", "Usuário")

    // Busca e calcula as estatísticas do módulo de Português
    val portuguesePrefs = context.getSharedPreferences("portuguese_game", Context.MODE_PRIVATE)
    val portugueseHits = portuguesePrefs.getInt("hits", 0)
    val portugueseErrors = portuguesePrefs.getInt("errors", 0)
    val portugueseTotal = portugueseHits + portugueseErrors
    val portuguesePercent = if (portugueseTotal > 0) (portugueseHits * 100) / portugueseTotal else 0

    // Função interna para calcular a porcentagem de acertos
    fun calculatePercent(hits: Int, errors: Int): Int {
        val total = hits + errors
        return if (total > 0) (hits * 100) / total else 0
    }

    // Retorna um texto motivacional de acordo com o aproveitamento
    fun getPerformanceMessage(percent: Int): String {
        return when {
            percent >= 90 -> "🏆 UAU! Desempenho incrível!"
            percent >= 70 -> "🎉 Parabéns! Você está indo muito bem!"
            percent >= 50 -> "👍 Bom trabalho! Continue praticando!"
            percent >= 30 -> "📚 Você está evoluindo!"
            else -> "💪 Não desista! Continue treinando!"
        }
    }

    // Atalho para acessar o banco de dados de cada operação matemática
    fun getMathPrefs(mode: String) = context.getSharedPreferences("math_game_$mode", Context.MODE_PRIVATE)

    val addPrefs = getMathPrefs("ADD")
    val subtractPrefs = getMathPrefs("SUBTRACT")
    val multiplyPrefs = getMathPrefs("MULTIPLY")
    val dividePrefs = getMathPrefs("DIVIDE")

    // Carrega acertos e erros de cada operação
    val addHits = addPrefs.getInt("hits", 0)
    val addErrors = addPrefs.getInt("errors", 0)

    val subtractHits = subtractPrefs.getInt("hits", 0)
    val subtractErrors = subtractPrefs.getInt("errors", 0)

    val multiplyHits = multiplyPrefs.getInt("hits", 0)
    val multiplyErrors = multiplyPrefs.getInt("errors", 0)

    val divideHits = dividePrefs.getInt("hits", 0)
    val divideErrors = dividePrefs.getInt("errors", 0)

    // Calcula as porcentagens individuais de cada operação
    val addPercent = calculatePercent(addHits, addErrors)
    val subtractPercent = calculatePercent(subtractHits, subtractErrors)
    val multiplyPercent = calculatePercent(multiplyHits, multiplyErrors)
    val dividePercent = calculatePercent(divideHits, divideErrors)

    // Seletor de sistema para criar o arquivo PDF e chamar a engine de desenho
    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(mimeType = "application/pdf")
    ) { uri ->
        uri?.let {
            gerarPdfRelatorio(
                context = context,
                uri = it,
                userName = userName ?: "Usuário",
                portugueseHits = portugueseHits,
                portugueseErrors = portugueseErrors,
                portuguesePercent = portuguesePercent,
                addHits = addHits,
                addErrors = addErrors,
                addPercent = addPercent,
                subtractHits = subtractHits,
                subtractErrors = subtractErrors,
                subtractPercent = subtractPercent,
                multiplyHits = multiplyHits,
                multiplyErrors = multiplyErrors,
                multiplyPercent = multiplyPercent,
                divideHits = divideHits,
                divideErrors = divideErrors,
                dividePercent = dividePercent
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF5CB6FF), Color(0xFFA676FF), Color(0xFFA575FD))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Relatório",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Text(
                text = userName ?: "Usuário",
                fontSize = 20.sp,
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Card estatístico do módulo de Português
            StatCard(
                title = "🇧🇷 Português",
                hits = portugueseHits,
                errors = portugueseErrors,
                percent = portuguesePercent,
                message = getPerformanceMessage(portuguesePercent)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Seções estatísticas das 4 operações matemáticas
            MathSection(title = "➕ Soma", hits = addHits, errors = addErrors, percent = addPercent)
            Spacer(modifier = Modifier.height(20.dp))

            MathSection(title = "➖ Subtração", hits = subtractHits, errors = subtractErrors, percent = subtractPercent)
            Spacer(modifier = Modifier.height(20.dp))

            MathSection(title = "✖️ Multiplicação", hits = multiplyHits, errors = multiplyErrors, percent = multiplyPercent)
            Spacer(modifier = Modifier.height(20.dp))

            MathSection(title = "➗ Divisão", hits = divideHits, errors = divideErrors, percent = dividePercent)
            Spacer(modifier = Modifier.height(30.dp))

            // Botões de ação inferiores da tela
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dispara a criação do PDF informando o nome padrão do arquivo
                Button(
                    onClick = { createPdfLauncher.launch("Relatorio_EducPlay.pdf") },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("📄 PDF")
                }

                Button(
                    onClick = onBack,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27055D))
                ) {
                    Text("← Menu")
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// Componente visual reutilizável em formato de Card para exibir as métricas
@Composable
fun StatCard(title: String, hits: Int, errors: Int, percent: Int, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "✅ Acertos: $hits", color = Color.White)
            Text(text = "❌ Erros: $errors", color = Color.White)
            Text(text = "📈 Aproveitamento: $percent%", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { percent / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF4CAF50),
                trackColor = Color.White.copy(alpha = 0.2f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = message, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

// Wrapper que padroniza os cards específicos de matemática
@Composable
fun MathSection(title: String, hits: Int, errors: Int, percent: Int) {
    val message = when {
        percent >= 90 -> "🏆 Excelente desempenho!"
        percent >= 70 -> "🎉 Muito bom!"
        percent >= 50 -> "👍 Continue praticando!"
        percent >= 30 -> "📚 Você está evoluindo!"
        else -> "💪 Continue treinando!"
    }
    StatCard(title = title, hits = hits, errors = errors, percent = percent, message = message)
}

// Constrói e desenha o arquivo PDF na folha única
fun gerarPdfRelatorio(
    context: Context,
    uri: Uri,
    userName: String,
    portugueseHits: Int,
    portugueseErrors: Int,
    portuguesePercent: Int,
    addHits: Int,
    addErrors: Int,
    addPercent: Int,
    subtractHits: Int,
    subtractErrors: Int,
    subtractPercent: Int,
    multiplyHits: Int,
    multiplyErrors: Int,
    multiplyPercent: Int,
    divideHits: Int,
    divideErrors: Int,
    dividePercent: Int
) {
    val document = PdfDocument()

    val pageWidth = 595
    val pageHeight = 842
    val cardHeight = 95f
    val spacing = 12f

    // Cria a folha número 1 do documento
    val currentPage = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
    val canvas = currentPage.canvas
    var currentY = 130f

    val paint = Paint().apply { isAntiAlias = true }

    // Desenha os textos principais do cabeçalho do PDF
    paint.textSize = 24f
    paint.isFakeBoldText = true
    canvas.drawText("Relatorio EducPlay", 40f, 55f, paint)

    paint.textSize = 15f
    paint.isFakeBoldText = false
    canvas.drawText("Aluno: $userName", 40f, 85f, paint)

    val linePaint = Paint().apply {
        color = android.graphics.Color.LTGRAY
        strokeWidth = 1f
    }
    canvas.drawLine(40f, 105f, 555f, 105f, linePaint)

    // Agrupa os dados em uma lista estruturada para iteração
    val dadosCards = listOf(
        CardData("Portugues", portugueseHits, portugueseErrors, portuguesePercent),
        CardData("Soma", addHits, addErrors, addPercent),
        CardData("Subtracao", subtractHits, subtractErrors, subtractPercent),
        CardData("Multiplicacao", multiplyHits, multiplyErrors, multiplyPercent),
        CardData("Divisao", divideHits, divideErrors, dividePercent)
    )

    // Loop que renderiza sequencialmente cada bloco de dados no PDF
    for (card in dadosCards) {
        desenharCardCompacto(
            canvas = canvas,
            titulo = card.title,
            hits = card.hits,
            errors = card.errors,
            porcentagem = card.percent,
            mensagem = getMensagemPdf(card.percent),
            x = 40f,
            y = currentY
        )
        currentY += cardHeight + spacing // Incrementa a posição vertical para o próximo card
    }

    document.finishPage(currentPage)

    // Tenta gravar o arquivo final no armazenamento e exibe o feedback ao usuário
    try {
        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
            document.writeTo(outputStream)
        }
        Toast.makeText(context, "PDF salvo com sucesso!", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Erro ao salvar PDF: ${e.message}", Toast.LENGTH_LONG).show()
    } finally {
        document.close()
    }
}

// Representação simples do conjunto de dados de um módulo
data class CardData(val title: String, val hits: Int, val errors: Int, val percent: Int)

// Executa os cálculos matemáticos nativos de desenho de pixels (Canvas) para o PDF
fun desenharCardCompacto(
    canvas: android.graphics.Canvas,
    titulo: String,
    hits: Int,
    errors: Int,
    porcentagem: Int,
    mensagem: String,
    x: Float,
    y: Float
) {
    val cardPaint = Paint().apply {
        color = android.graphics.Color.rgb(245, 245, 245)
        isAntiAlias = true
    }

    val titlePaint = Paint().apply {
        color = android.graphics.Color.BLACK
        textSize = 16f
        isFakeBoldText = true
        isAntiAlias = true
    }

    val textPaint = Paint().apply {
        color = android.graphics.Color.DKGRAY
        textSize = 13f
        isAntiAlias = true
    }

    val msgPaint = Paint().apply {
        color = android.graphics.Color.rgb(110, 110, 110)
        textSize = 12f
        isAntiAlias = true
    }

    // Renderiza a caixa cinza de fundo do card
    canvas.drawRoundRect(x, y, x + 515f, y + 95f, 12f, 12f, cardPaint)

    // Desenha textos da Linha 1
    canvas.drawText(titulo, x + 15f, y + 25f, titlePaint)
    canvas.drawText(mensagem, x + 200f, y + 25f, msgPaint)

    // Desenha textos da Linha 2
    canvas.drawText("Acertos: $hits", x + 15f, y + 50f, textPaint)
    canvas.drawText("Erros: $errors", x + 140f, y + 50f, textPaint)
    canvas.drawText("Aproveitamento: $porcentagem%", x + 260f, y + 50f, textPaint)

    // Desenha o fundo cinza da barra de progresso (Linha 3)
    val trackPaint = Paint().apply { color = android.graphics.Color.rgb(225, 225, 225) }
    canvas.drawRect(x + 15f, y + 68f, x + 500f, y + 76f, trackPaint)

    // Preenche o progresso verde proporcionalmente à porcentagem obtida
    val progressPaint = Paint().apply { color = android.graphics.Color.rgb(76, 175, 80) }
    val progressWidth = 485f * (porcentagem / 100f)
    canvas.drawRect(x + 15f, y + 68f, x + 15f + progressWidth, y + 76f, progressPaint)
}

// Fornece mensagens sem caracteres especiais/acentos para compatibilidade nativa do PDF
fun getMensagemPdf(percent: Int): String {
    return when {
        percent >= 90 -> "UAU! Desempenho incrivel!"
        percent >= 70 -> "Parabens! Otimo trabalho!"
        percent >= 50 -> "Bom trabalho! Continue assim!"
        percent >= 30 -> "Voce esta evoluindo!"
        else -> "Nao desista! Continue treinando!"
    }
}
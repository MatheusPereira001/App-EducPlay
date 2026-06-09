package com.example.myapplication

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.random.Random

// Tela principal do jogo de Português
@Composable
fun PortugueseGame(onBack: () -> Unit) {

    val context = LocalContext.current

    val sharedPreferences = context.getSharedPreferences(
        "portuguese_game",
        Context.MODE_PRIVATE
    )

    // Banco de dados de palavras fixas do jogo
    val allWords = listOf(
        "CASA", "ESCOLA", "BANANA", "COMPUTADOR", "JANELA", "CADEIRA", "CELULAR",
        "FUTEBOL", "CADERNO", "MOTOR", "LIVRO", "CANETA", "LÁPIS", "BORRACHA",
        "MESA", "PORTA", "TELHADO", "COZINHA", "QUARTO", "BANHEIRO", "CACHORRO",
        "GATO", "PÁSSARO", "PEIXE", "CAVALO", "LEÃO", "TIGRE", "MACACO", "COELHO",
        "ELEFANTE", "SOL", "LUA", "ESTRELA", "NUVEM", "CHUVA", "VENTO", "PRAIA",
        "MAR", "RIO", "FLORESTA", "CARRO", "ÔNIBUS", "AVIÃO", "BICICLETA", "TREM",
        "BARCO", "MOTO", "CAMINHÃO", "HELICÓPTERO", "PATINETE", "ABACAXI", "MAÇÃ",
        "PERA", "UVA", "MELANCIA", "MORANGO", "LARANJA", "MANGA", "GOIABA", "KIWI",
        "AMIGO", "FAMÍLIA", "PROFESSOR", "ALUNO", "CRIANÇA", "BRINQUEDO", "BOLA",
        "BONECA", "PIPA", "PARQUE", "ÁGUA", "LEITE", "SUCO", "PÃO", "QUEIJO",
        "ARROZ", "FEIJÃO", "BOLO", "BISCOITO", "SORVETE", "MÚSICA", "PINTURA",
        "DESENHO", "HISTÓRIA", "LEITURA", "ESCRITA", "NÚMERO", "LETRA", "PALAVRA",
        "FRASE", "RELÓGIO", "ÓCULOS", "SAPATO", "MEIA", "BONÉ", "MOCHILA",
        "TRAVESSEIRO", "COBERTOR", "ABELHA", "BORBOLETA"
    )

    // Lista mutável que controla o fluxo das palavras sorteadas
    var remainingWords by remember {
        mutableStateOf(allWords.shuffled())
    }

    // Variáveis de estado e placar do jogo
    var score by remember { mutableStateOf(0) }
    var highScore by remember { mutableStateOf(sharedPreferences.getInt("high_score", 0)) }
    var hits by remember { mutableStateOf(sharedPreferences.getInt("hits", 0)) }
    var errors by remember { mutableStateOf(sharedPreferences.getInt("errors", 0)) }
    var lives by remember { mutableStateOf(3) }
    var gameOver by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("") }
    var showAnswer by remember { mutableStateOf(false) }
    var currentWord by remember { mutableStateOf(remainingWords.first()) }

    // Controla a ação do botão físico de voltar do aparelho
    BackHandler(enabled = true) {
        if (gameOver) {
            score = 0
            lives = 3
            gameOver = false
            remainingWords = allWords.shuffled()
            currentWord = remainingWords.first()
        } else {
            onBack()
        }
    }

    var tts by remember {
        mutableStateOf<TextToSpeech?>(null)
    }

    // Inicializa a engine de síntese de voz (TTS) em português brasileiro
    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) {
            if (it == TextToSpeech.SUCCESS) {
                tts?.language = Locale("pt", "BR")
                tts?.setPitch(1.0f)
                tts?.setSpeechRate(0.85f)
            }
        }
    }

    // Executa e descarta da memória o som de acerto
    fun playCorrectSound() {
        val mp = MediaPlayer.create(context, R.raw.correct_sound)
        mp.setOnCompletionListener { it.release() }
        mp.start()
    }

    // Executa e descarta da memória o som de erro
    fun playIncorrectSound() {
        val mp = MediaPlayer.create(context, R.raw.incorrect_sound)
        mp.setOnCompletionListener { it.release() }
        mp.start()
    }

    val correctMessages = listOf(
        "✅ Parabéns!", "✅ Muito bem!", "✅ Você acertou!", "✅ Excelente!", "✅ Boa!"
    )

    val wrongMessages = listOf(
        "❌ Errou, tente novamente!", "❌ Quase!", "❌ Não foi dessa vez!", "❌ Tente outra vez!", "❌ Você consegue!"
    )

    // Passa para a próxima palavra da lista filtrada ou encerra o jogo
    fun nextWord() {
        remainingWords = remainingWords.drop(1)
        if (remainingWords.isNotEmpty()) {
            currentWord = remainingWords.first()
        } else {
            gameOver = true
        }
    }

    // Sorteia o índice da letra oculta da palavra atual
    val hiddenIndex = remember(currentWord) {
        Random.nextInt(currentWord.length)
    }

    val correctLetter = currentWord[hiddenIndex]

    // Monta o texto mascarado ocultando a letra sorteada
    val displayedWord = buildString {
        currentWord.forEachIndexed { index, char ->
            if (index == hiddenIndex) {
                append("_ ")
            } else {
                append("$char ")
            }
        }
    }

    // Cria as alternativas falsas certificando que elas não criam outra palavra real
    val options = remember(currentWord, hiddenIndex) {
        val alphabet = ('A'..'Z').toList()
        val validOptions = mutableListOf<Char>()

        validOptions.add(correctLetter)

        while (validOptions.size < 3) {
            val randomLetter = alphabet.random()
            if (randomLetter != correctLetter) {
                val simulatedWord = buildString {
                    currentWord.forEachIndexed { index, char ->
                        if (index == hiddenIndex) append(randomLetter) else append(char)
                    }
                }
                val formsAnotherValidWord = allWords.contains(simulatedWord)
                if (!formsAnotherValidWord) {
                    validOptions.add(randomLetter)
                }
            }
        }
        validOptions.distinct().shuffled()
    }

    // Monitora o atraso na resposta antes de atualizar a rodada
    LaunchedEffect(showAnswer) {
        if (showAnswer) {
            delay(2200)
            showAnswer = false
            if (!gameOver) {
                nextWord()
            }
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (gameOver) {
                // Layout de Game Over com opção de reinício
                Spacer(modifier = Modifier.height(80.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Fim de jogo! 🏁",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Pontuação Final: $score", fontSize = 18.sp, color = Color.White)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Seu Recorde: $highScore", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                score = 0
                                lives = 3
                                gameOver = false
                                remainingWords = allWords.shuffled()
                                currentWord = remainingWords.first()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF27055D)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Jogar novamente", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            } else {
                // Desenha os corações indicadores de vida
                Row(
                    modifier = Modifier.padding(top = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        val isLifeRemaining = index < lives
                        Icon(
                            imageVector = if (isLifeRemaining) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isLifeRemaining) Color(0xFFFF4D4D) else Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Painel de exibição da palavra oculta
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayedWord.trim(),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                fontSize = 36.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Renderiza os botões das 3 letras alternativas
                options.forEach { letter ->
                    Button(
                        onClick = {
                            if (showAnswer) return@Button

                            // Processa o clique, atualiza placares e toca sons nativos
                            if (letter == correctLetter) {
                                score++
                                hits++
                                sharedPreferences.edit().putInt("hits", hits).apply()
                                if (score > highScore) {
                                    highScore = score
                                    sharedPreferences.edit().putInt("high_score", highScore).apply()
                                }
                                feedbackMessage = correctMessages.random()
                                playCorrectSound()
                            } else {
                                lives--
                                errors++
                                sharedPreferences.edit().putInt("errors", errors).apply()
                                feedbackMessage = wrongMessages.random()
                                playIncorrectSound()
                                if (lives <= 0) {
                                    gameOver = true
                                }
                            }

                            showAnswer = true
                            // Pronuncia a palavra em áudio usando o sintetizador de voz do Android
                            tts?.speak(currentWord, TextToSpeech.QUEUE_FLUSH, null, null)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF27055D)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Text(
                            text = letter.toString(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Caixa de feedback mostrada após responder
                if (showAnswer) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = feedbackMessage,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (feedbackMessage.contains("✅")) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "A palavra era: $currentWord",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF27055D)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Placar inferior simples de pontuação
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text("Pontos: $score", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text("Recorde: $highScore", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27055D)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("← Menu", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}
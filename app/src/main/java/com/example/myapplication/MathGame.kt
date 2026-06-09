package com.example.myapplication

import android.content.Context
import android.media.MediaPlayer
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
import kotlin.random.Random

// Modos de jogo disponíveis
enum class MathMode {
    ADD,
    SUBTRACT,
    MULTIPLY,
    DIVIDE
}

// Menu de seleção das operações matemáticas
@Composable
fun MathMenu(onBack: () -> Unit) {

    var selectedMode by remember {
        mutableStateOf<MathMode?>(null)
    }

    // Trata o botão voltar do celular se nenhum modo foi escolhido
    if (selectedMode == null) {
        BackHandler(enabled = true) {
            onBack()
        }
    }

    if (selectedMode != null) {
        // Abre a tela do jogo passando o modo selecionado
        MathGame(
            mode = selectedMode!!,
            onBack = {
                selectedMode = null
            }
        )
    } else {
        // Interface visual da seleção de modos
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF5CB6FF),
                            Color(0xFFA676FF),
                            Color(0xFFA575FD)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Escolha o Modo",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { selectedMode = MathMode.ADD },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF27055D)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("➕ Soma", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Button(
                            onClick = { selectedMode = MathMode.SUBTRACT },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF27055D)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("➖ Subtração", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Button(
                            onClick = { selectedMode = MathMode.MULTIPLY },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF27055D)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("✖️ Multiplicação", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Button(
                            onClick = { selectedMode = MathMode.DIVIDE },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF27055D)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("➗ Divisão", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Botão para retornar ao menu principal do app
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
}

// Lógica e interface do jogo matemático
@Composable
fun MathGame(
    mode: MathMode,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    // Carrega o histórico de pontuação com base no modo escolhido
    val sharedPreferences = context.getSharedPreferences(
        "math_game_${mode.name}",
        Context.MODE_PRIVATE
    )

    // Estados de controle da partida ativa
    var score by remember { mutableStateOf(0) }
    var highScore by remember { mutableStateOf(sharedPreferences.getInt("high_score", 0)) }
    var hits by remember { mutableStateOf(sharedPreferences.getInt("hits", 0)) }
    var errors by remember { mutableStateOf(sharedPreferences.getInt("errors", 0)) }
    var lives by remember { mutableStateOf(3) }
    var gameOver by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("") }
    var showAnswer by remember { mutableStateOf(false) }

    // Trata o botão voltar do celular dentro da partida
    BackHandler(enabled = true) {
        onBack()
    }

    // Toca som de acerto e limpa da memória
    fun playCorrectSound() {
        val mp = MediaPlayer.create(context, R.raw.correct_sound)
        mp.setOnCompletionListener { it.release() }
        mp.start()
    }

    // Toca som de erro e limpa da memória
    fun playIncorrectSound() {
        val mp = MediaPlayer.create(context, R.raw.incorrect_sound)
        mp.setOnCompletionListener { it.release() }
        mp.start()
    }

    // Mensagens aleatórias exibidas no feedback
    val correctMessages = listOf(
        "✅ Parabéns!", "✅ Muito bem!", "✅ Você acertou!", "✅ Excelente!", "✅ Boa!"
    )

    val wrongMessages = listOf(
        "❌ Errou, tente novamente!", "❌ Quase!", "❌ Não foi dessa vez!", "❌ Tente outra vez!", "❌ Você consegue!"
    )

    // Estados que armazenam os números da pergunta atual
    var num1 by remember { mutableStateOf(0) }
    var num2 by remember { mutableStateOf(0) }
    var correctAnswer by remember { mutableStateOf(0) }
    var options by remember { mutableStateOf(listOf<Int>()) }

    // Gera números e alternativas falsas de forma aleatória
    fun generateQuestion() {
        when (mode) {
            MathMode.ADD -> {
                num1 = Random.nextInt(1, 10)
                num2 = Random.nextInt(1, 10)
                correctAnswer = num1 + num2
            }
            MathMode.SUBTRACT -> {
                num1 = Random.nextInt(10, 20)
                num2 = Random.nextInt(1, 10)
                correctAnswer = num1 - num2
            }
            MathMode.MULTIPLY -> {
                num1 = Random.nextInt(1, 10)
                num2 = Random.nextInt(1, 10)
                correctAnswer = num1 * num2
            }
            MathMode.DIVIDE -> {
                num2 = Random.nextInt(1, 10)
                correctAnswer = Random.nextInt(1, 10)
                num1 = correctAnswer * num2
            }
        }

        val wrong1 = correctAnswer + Random.nextInt(1, 5)
        val wrong2 = correctAnswer - Random.nextInt(1, 3)

        // Junta as opções, remove duplicadas e embaralha a ordem
        options = listOf(correctAnswer, wrong1, wrong2).distinct().shuffled()
    }

    // Gera a primeira pergunta ao iniciar a tela
    LaunchedEffect(Unit) {
        generateQuestion()
    }

    // Controla o tempo de exibição da resposta antes da próxima pergunta
    LaunchedEffect(showAnswer) {
        if (showAnswer) {
            delay(2200)
            showAnswer = false
            if (!gameOver) {
                generateQuestion()
            }
        }
    }

    // Define o símbolo visual da operação
    val operator = when (mode) {
        MathMode.ADD -> "+"
        MathMode.SUBTRACT -> "-"
        MathMode.MULTIPLY -> "×"
        MathMode.DIVIDE -> "÷"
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
                // Tela exibida ao perder todas as vidas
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

                        // Reseta a pontuação e reinicia o jogo
                        Button(
                            onClick = {
                                score = 0
                                lives = 3
                                gameOver = false
                                generateQuestion()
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
                // Interface do jogo em andamento: Desenha os corações de vida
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

                // Área do painel da pergunta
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
                            text = if (showAnswer) {
                                "$num1 $operator $num2 = $correctAnswer"
                            } else {
                                "$num1 $operator $num2 = ?"
                            },
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Renderiza os botões das 3 alternativas
                options.forEach { option ->
                    Button(
                        onClick = {
                            if (showAnswer) return@Button

                            // Verifica se a resposta está correta e salva estatísticas locais
                            if (option == correctAnswer) {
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
                            text = option.toString(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Caixa de texto flutuante informando o acerto ou erro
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
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Exibição do placar da rodada atual
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text("Pontos: $score", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text("Recorde: $highScore", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Botão inferior para sair da partida e voltar à seleção de operações
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27055D)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("← Voltar", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}
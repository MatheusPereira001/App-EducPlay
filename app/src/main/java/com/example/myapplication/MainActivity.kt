package com.example.myapplication

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.myapplication.ui.theme.EduPlayTheme
import kotlinx.coroutines.delay

// Atividade principal do aplicativo
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EduPlayTheme {
                // Inicia o app exibindo o gerenciador de telas
                HomeScreen()
            }
        }
    }
}

// Definição da fonte customizada do app
val FanzineFont = FontFamily(
    Font(R.font.fanzine)
)

// Componente de fundo gradiente padrão do app
@Composable
fun EduPlayBackground(
    content: @Composable BoxScope.() -> Unit
) {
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
            ),
        content = content
    )
}

// TELA DE INTRODUÇÃO (SPLASH) - SIMULTÂNEO 🎵🚀
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val context = LocalContext.current
    // Estados para controlar as animações de tamanho e opacidade
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }

    // Bloco executado ao carregar a tela: toca som e roda animações
    LaunchedEffect(Unit) {
        val mediaPlayer = MediaPlayer.create(context, R.raw.sound_intro)
        mediaPlayer.start() // Toca o som de intro
        scale.animateTo(targetValue = 1f, animationSpec = tween(durationMillis = 1000))
        alpha.animateTo(targetValue = 1f, animationSpec = tween(durationMillis = 800))
        delay(1500) // Aguarda o tempo da intro
        mediaPlayer.release() // Libera o player de áudio
        onTimeout() // Avança para a próxima tela
    }

    // Interface visual da Splash
    EduPlayBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .scale(scale.value)
                .alpha(alpha.value),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.icon_educplay_v2),
                contentDescription = "Logotipo EducPlay",
                modifier = Modifier
                    .size(200.dp)
                    .padding(bottom = 16.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                text = "EducPlay",
                fontFamily = FanzineFont,
                fontSize = 58.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Aprender nunca foi tão divertido!",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}

// Gerenciador principal de telas e estados do app
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    // Inicializa o banco local SharedPreferences
    val sharedPreferences = context.getSharedPreferences("user_data", Context.MODE_PRIVATE)

    // Estados de navegação e dados do usuário
    var currentScreen by remember { mutableStateOf("splash") }
    var userName by remember { mutableStateOf(sharedPreferences.getString("user_name", "") ?: "") }
    var tempName by remember { mutableStateOf("") }
    var profileImage by remember { mutableStateOf(sharedPreferences.getString("profile_image", null)) }

    // ==========================================
    // CONTROLE DO BOTÃO VOLTAR DO CELULAR (BACK DIRETIVA)
    // ==========================================
    if (currentScreen != "splash" && currentScreen != "menu") {
        BackHandler(enabled = true) {
            when (currentScreen) {
                "welcome" -> {
                    // Se o usuário tentar voltar da tela de registro sem nome e já existir um nome salvo, cancela e vai pro menu
                    val savedName = sharedPreferences.getString("user_name", "") ?: ""
                    if (savedName.isNotEmpty()) {
                        currentScreen = "menu"
                    } else {
                        // Caso contrário, deixa o comportamento padrão fechar o app por não ter perfil criado
                        (context as? ComponentActivity)?.finish()
                    }
                }
                "profile", "math", "portuguese", "report" -> {
                    // Qualquer tela interna volta para o Menu Principal
                    currentScreen = "menu"
                }
            }
        }
    }

    // Atualiza a foto do perfil sempre que o usuário voltar para o menu
    LaunchedEffect(currentScreen) {
        if (currentScreen == "menu") {
            profileImage = sharedPreferences.getString("profile_image", null)
        }
    }

    // Estrutura de navegação (Switch case de telas)
    when (currentScreen) {
        // Fluxo 1: Tela de Splash
        "splash" -> {
            SplashScreen(onTimeout = {
                // Se já tem nome salvo vai pro Menu, senão vai para o Registro (Welcome)
                currentScreen = if (userName.isEmpty()) "welcome" else "menu"
            })
        }

        // Fluxo 2: Tela de Registro do Usuário
        "welcome" -> {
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
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.icon_educplay_v2),
                                contentDescription = "Logotipo",
                                modifier = Modifier.size(130.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "EducPlay",
                                fontSize = 44.sp,
                                fontFamily = FanzineFont,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Bem-vindo!",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            // Campo para digitar o nome
                            OutlinedTextField(
                                value = tempName,
                                onValueChange = { tempName = it },
                                label = { Text("Seu nome") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                                    focusedLabelColor = Color.White,
                                    unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            // Botão para salvar o nome e ir para o Menu
                            Button(
                                onClick = {
                                    if (tempName.isNotBlank()) {
                                        userName = tempName.trim()
                                        sharedPreferences.edit().putString("user_name", userName).apply()
                                        currentScreen = "menu"
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27055D)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Continuar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }

        // Fluxo 3: Menu Principal
        "menu" -> {
            EduPlayBackground {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    // Cabeçalho com o botão de Perfil
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Card(
                            onClick = { currentScreen = "profile" },
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.25f)
                            ),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Renderiza a foto de perfil ou a inicial do nome
                                if (profileImage != null) {
                                    Image(
                                        painter = rememberAsyncImagePainter(profileImage),
                                        contentDescription = "Foto de perfil",
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(Color.White.copy(alpha = 0.3f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val inicial = if (userName.isNotEmpty()) userName.take(1).uppercase() else "U"
                                        Text(
                                            text = inicial,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                // Nome do usuário no topo
                                Text(
                                    text = userName,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(80.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "EducPlay",
                            fontFamily = FanzineFont,
                            fontSize = 68.sp,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    // Botões de seleção de jogos e relatórios
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Direciona para o jogo de Matemática
                            Button(
                                onClick = { currentScreen = "math" },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF27055D)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                Text("🔢 Matemática", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }

                            // Direciona para o jogo de Português
                            Button(
                                onClick = { currentScreen = "portuguese" },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF27055D)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                Text("🇧🇷 Português", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }

                            // Direciona para a tela de Relatórios
                            Button(
                                onClick = { currentScreen = "report" },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF27055D),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                Text("📊 Relatório de Desempenho", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Fluxo 4: Telas secundárias chamadas pelos botões do menu
        "math" -> {
            MathMenu(onBack = { currentScreen = "menu" })
        }

        "portuguese" -> {
            PortugueseGame(onBack = { currentScreen = "menu" })
        }

        "report" -> {
            ReportScreen(onBack = { currentScreen = "menu" })
        }

        // Fluxo 5: Tela de Perfil e ação de Logout
        "profile" -> {
            ProfileScreen(
                onBack = { currentScreen = "menu" },
                onLogout = {
                    // Apaga o nome e foto do usuário
                    sharedPreferences.edit().clear().apply()

                    // Apaga dados salvos do jogo de português
                    context.getSharedPreferences("portuguese_game", Context.MODE_PRIVATE)
                        .edit().clear().apply()

                    // Apaga dados salvos de todos os modos de matemática
                    val mathModes = listOf("ADD", "SUBTRACT", "MULTIPLY", "DIVIDE")
                    mathModes.forEach { mode ->
                        context.getSharedPreferences("math_game_$mode", Context.MODE_PRIVATE)
                            .edit().clear().apply()
                    }

                    // Reseta os estados locais e volta para a tela de boas-vindas
                    userName = ""
                    profileImage = null
                    currentScreen = "welcome"
                }
            )
        }
    }
}
package com.arabapps.xo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun XoMaterialTheme(appTheme: AppTheme, content: @Composable () -> Unit) {
    val colorScheme = when (appTheme) {
        AppTheme.CLASSIC -> lightColorScheme(
            primary = Color(0xFF2563EB),
            onPrimary = Color.White,
            secondary = Color(0xFFE11D48),
            tertiary = Color(0xFF059669),
            background = Color(0xFFF6F8FC),
            surface = Color.White,
            surfaceVariant = Color(0xFFEBF0FA),
            onBackground = Color(0xFF0F172A),
            onSurface = Color(0xFF0F172A)
        )
        AppTheme.NEON -> darkColorScheme(
            primary = Color(0xFF00F5D4),
            onPrimary = Color(0xFF042F2E),
            secondary = Color(0xFFFF2A85),
            tertiary = Color(0xFFFACC15),
            background = Color(0xFF090D16),
            surface = Color(0xFF111827),
            surfaceVariant = Color(0xFF1E293B),
            onBackground = Color(0xFFF8FAFC),
            onSurface = Color(0xFFF8FAFC)
        )
        AppTheme.NIGHT -> darkColorScheme(
            primary = Color(0xFF8B5CF6),
            onPrimary = Color.White,
            secondary = Color(0xFFF59E0B),
            tertiary = Color(0xFF10B981),
            background = Color(0xFF12131A),
            surface = Color(0xFF1C1E26),
            surfaceVariant = Color(0xFF262936),
            onBackground = Color(0xFFF1F5F9),
            onSurface = Color(0xFFF1F5F9)
        )
    }

    MaterialTheme(colorScheme = colorScheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XoAppRoot(uiState: GameUiState, viewModel: GameViewModel) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "إكس أو العصري",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                },
                actions = {
                    IconButton(onClick = {
                        val themes = AppTheme.entries
                        val next = themes[(themes.indexOf(uiState.settings.theme) + 1) % themes.size]
                        viewModel.setTheme(next)
                    }) {
                        Icon(Icons.Rounded.Palette, contentDescription = "تبديل المظهر")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                val items = listOf(
                    Triple(AppScreen.HOME, Icons.Rounded.Home, "الرئيسية"),
                    Triple(AppScreen.GAME, Icons.Rounded.SportsEsports, "اللعبة"),
                    Triple(AppScreen.STATS, Icons.Rounded.BarChart, "الإحصائيات"),
                    Triple(AppScreen.SETTINGS, Icons.Rounded.Settings, "الإعدادات")
                )
                items.forEach { (screen, icon, label) ->
                    NavigationBarItem(
                        selected = uiState.currentScreen == screen,
                        onClick = { viewModel.navigateTo(screen) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when (uiState.currentScreen) {
                AppScreen.HOME -> HomeScreen(uiState, viewModel)
                AppScreen.GAME -> GameScreen(uiState, viewModel)
                AppScreen.STATS -> StatsScreen(uiState, viewModel)
                AppScreen.SETTINGS -> SettingsScreen(uiState, viewModel)
            }
        }
    }
}

@Composable
fun HomeScreen(uiState: GameUiState, viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "مرحباً بك في تحدي XO!",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "استمتع بلعبة إكس أو الكلاسيكية بواجهة عربية عصرية ضد الذكاء الاصطناعي أو مع أصدقائك.",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 14.sp
                )
            }
        }

        Text(
            text = "اختر نمط اللعب",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        ModeSelectionCard(
            mode = GameMode.VS_AI,
            icon = Icons.Rounded.SmartToy,
            selected = uiState.selectedMode == GameMode.VS_AI,
            onClick = { viewModel.selectMode(GameMode.VS_AI) }
        )
        ModeSelectionCard(
            mode = GameMode.TWO_PLAYERS,
            icon = Icons.Rounded.Group,
            selected = uiState.selectedMode == GameMode.TWO_PLAYERS,
            onClick = { viewModel.selectMode(GameMode.TWO_PLAYERS) }
        )
        ModeSelectionCard(
            mode = GameMode.QUICK_CHALLENGE,
            icon = Icons.Rounded.Bolt,
            selected = uiState.selectedMode == GameMode.QUICK_CHALLENGE,
            onClick = { viewModel.selectMode(GameMode.QUICK_CHALLENGE) }
        )

        AnimatedVisibility(visible = uiState.selectedMode != GameMode.TWO_PLAYERS) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "مستوى صعوبة الذكاء الاصطناعي",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AiDifficulty.entries.forEach { level ->
                        FilterChip(
                            selected = uiState.difficulty == level,
                            onClick = { viewModel.selectDifficulty(level) },
                            label = {
                                Text(
                                    text = level.labelAr,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = { viewModel.startNewMatch() },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("ابدأ اللعب الآن", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ModeSelectionCard(
    mode: GameMode,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val containerColor = if (selected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(mode.titleAr, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(mode.subtitleAr, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun GameScreen(uiState: GameUiState, viewModel: GameViewModel) {
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(uiState.result) {
        if (uiState.result != GameResult.ONGOING && uiState.settings.hapticEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScoreCard(
                title = if (uiState.selectedMode == GameMode.TWO_PLAYERS) "اللاعب X" else "أنت (X)",
                score = uiState.sessionXScore,
                accentColor = MaterialTheme.colorScheme.primary,
                isActive = uiState.result == GameResult.ONGOING && uiState.currentTurn == Player.X,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = if (uiState.selectedMode == GameMode.QUICK_CHALLENGE) "جولة ${uiState.currentRound}/3" else "VS",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
            ScoreCard(
                title = if (uiState.selectedMode == GameMode.TWO_PLAYERS) "اللاعب O" else "الذكاء (O)",
                score = uiState.sessionOScore,
                accentColor = MaterialTheme.colorScheme.secondary,
                isActive = uiState.result == GameResult.ONGOING && uiState.currentTurn == Player.O,
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            val statusMessage = when (uiState.result) {
                GameResult.X_WINS -> "🎉 فاز اللاعب X!"
                GameResult.O_WINS -> if (uiState.selectedMode == GameMode.TWO_PLAYERS) "🎉 فاز اللاعب O!" else "🤖 فاز الذكاء الاصطناعي!"
                GameResult.DRAW -> "🤝 تعادل متكافئ!"
                GameResult.ONGOING -> when {
                    uiState.isAiThinking -> "يفكر الذكاء الاصطناعي..."
                    uiState.currentTurn == Player.X -> "دور اللاعب X"
                    uiState.selectedMode == GameMode.TWO_PLAYERS -> "دور اللاعب O"
                    else -> "دور الذكاء O"
                }
            }
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(statusMessage, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    text = if (uiState.selectedMode == GameMode.TWO_PLAYERS) "لاعبان" else "صعوبة: ${uiState.difficulty.labelAr}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        AnimatedVisibility(visible = uiState.quickChallengeWinnerMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arra
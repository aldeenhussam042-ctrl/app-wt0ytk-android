package com.arabapps.xo

import android.content.Context
import android.content.SharedPreferences

enum class Player(val symbol: String) {
    X("X"),
    O("O")
}

enum class GameMode(val titleAr: String, val subtitleAr: String) {
    VS_AI("ضد الذكاء الاصطناعي", "تحدَّ خصماً ذكياً بثلاثة مستويات"),
    TWO_PLAYERS("لاعبان على نفس الجهاز", "منافسة مباشرة مع الأصدقاء والعائلة"),
    QUICK_CHALLENGE("تحدي سريع (أفضل من 3)", "فُز بجولتين من أصل ثلاث لتحسم اللقب")
}

enum class AiDifficulty(val labelAr: String) {
    EASY("سهل"),
    MEDIUM("متوسط"),
    HARD("صعب")
}

enum class AppTheme(val labelAr: String) {
    CLASSIC("كلاسيكي"),
    NEON("نيون"),
    NIGHT("ليلي")
}

enum class AppScreen(val labelAr: String) {
    HOME("الرئيسية"),
    GAME("اللعبة"),
    STATS("الإحصائيات"),
    SETTINGS("الإعدادات")
}

enum class GameResult {
    ONGOING,
    X_WINS,
    O_WINS,
    DRAW
}

data class GameStats(
    val xWins: Int = 0,
    val oWins: Int = 0,
    val draws: Int = 0,
    val aiWins: Int = 0,
    val aiLosses: Int = 0
) {
    val totalGames: Int get() = xWins + oWins + draws
    val xWinRatePercent: Int
        get() = if (totalGames == 0) 0 else ((xWins.toFloat() / totalGames) * 100).toInt()
}

data class AppSettings(
    val theme: AppTheme = AppTheme.CLASSIC,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true
)

data class GameUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val selectedMode: GameMode = GameMode.VS_AI,
    val difficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val board: List<Player?> = List(9) { null },
    val currentTurn: Player = Player.X,
    val result: GameResult = GameResult.ONGOING,
    val winningLine: List<Int> = emptyList(),
    val sessionXScore: Int = 0,
    val sessionOScore: Int = 0,
    val currentRound: Int = 1,
    val isAiThinking: Boolean = false,
    val quickChallengeWinnerMessage: String? = null,
    val stats: GameStats = GameStats(),
    val settings: AppSettings = AppSettings()
)

class LocalStorageRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("xo_app_prefs", Context.MODE_PRIVATE)

    fun loadStats(): GameStats = GameStats(
        xWins = prefs.getInt(KEY_X_WINS, 0),
        oWins = prefs.getInt(KEY_O_WINS, 0),
        draws = prefs.getInt(KEY_DRAWS, 0),
        aiWins = prefs.getInt(KEY_AI_WINS, 0),
        aiLosses = prefs.getInt(KEY_AI_LOSSES, 0)
    )

    fun saveStats(stats: GameStats) {
        prefs.edit()
            .putInt(KEY_X_WINS, stats.xWins)
            .putInt(KEY_O_WINS, stats.oWins)
            .putInt(KEY_DRAWS, stats.draws)
            .putInt(KEY_AI_WINS, stats.aiWins)
            .putInt(KEY_AI_LOSSES, stats.aiLosses)
            .apply()
    }

    fun resetStats() {
        saveStats(GameStats())
    }

    fun loadSettings(): AppSettings {
        val themeName = prefs.getString(KEY_THEME, AppTheme.CLASSIC.name) ?: AppTheme.CLASSIC.name
        val theme = runCatching { AppTheme.valueOf(themeName) }.getOrDefault(AppTheme.CLASSIC)
        return AppSettings(
            theme = theme,
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            hapticEnabled = prefs.getBoolean(KEY_HAPTIC, true)
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_THEME, settings.theme.name)
            .putBoolean(KEY_SOUND, settings.soundEnabled)
            .putBoolean(KEY_HAPTIC, settings.hapticEnabled)
            .apply()
    }

    private companion object {
        const val KEY_X_WINS = "x_wins"
        const val KEY_O_WINS = "o_wins"
        const val KEY_DRAWS = "draws"
        const val KEY_AI_WINS = "ai_wins"
        const val KEY_AI_LOSSES = "ai_losses"
        const val KEY_THEME = "app_theme"
        const val KEY_SOUND = "sound_enabled"
        const val KEY_HAPTIC = "haptic_enabled"
    }
}
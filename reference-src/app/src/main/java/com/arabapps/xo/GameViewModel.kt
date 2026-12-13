package com.arabapps.xo

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LocalStorageRepository(application.applicationContext)
    private val toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 65)
    }.getOrNull()

    private val _uiState = MutableStateFlow(
        GameUiState(
            stats = repository.loadStats(),
            settings = repository.loadSettings()
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val winLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun selectMode(mode: GameMode) {
        _uiState.update { it.copy(selectedMode = mode) }
    }

    fun selectDifficulty(difficulty: AiDifficulty) {
        _uiState.update { it.copy(difficulty = difficulty) }
    }

    fun startNewMatch() {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.GAME,
                board = List(9) { null },
                currentTurn = Player.X,
                result = GameResult.ONGOING,
                winningLine = emptyList(),
                sessionXScore = 0,
                sessionOScore = 0,
                currentRound = 1,
                isAiThinking = false,
                quickChallengeWinnerMessage = null
            )
        }
    }

    fun nextRound() {
        val state = _uiState.value
        val shouldResetSeries = state.selectedMode == GameMode.QUICK_CHALLENGE &&
            (state.sessionXScore >= 2 || state.sessionOScore >= 2 || state.currentRound >= 3)

        _uiState.update {
            it.copy(
                board = List(9) { null },
                currentTurn = Player.X,
                result = GameResult.ONGOING,
                winningLine = emptyList(),
                isAiThinking = false,
                quickChallengeWinnerMessage = null,
                sessionXScore = if (shouldResetSeries) 0 else it.sessionXScore,
                sessionOScore = if (shouldResetSeries) 0 else it.sessionOScore,
                currentRound = when {
                    it.selectedMode != GameMode.QUICK_CHALLENGE -> 1
                    shouldResetSeries -> 1
                    else -> it.currentRound + 1
                }
            )
        }
    }

    fun onCellTapped(index: Int) {
        val state = _uiState.value
        if (state.result != GameResult.ONGOING || state.isAiThinking || state.board[index] != null) return
        if (state.selectedMode != GameMode.TWO_PLAYERS && state.currentTurn == Player.O) return

        playSound(ToneGenerator.TONE_PROP_BEEP)
        applyMove(index, state.currentTurn)

        val updated = _uiState.value
        if (updated.result == GameResult.ONGOING && updated.selectedMode != GameMode.TWO_PLAYERS && updated.currentTurn == Player.O) {
            triggerAiMove()
        }
    }

    private fun triggerAiMove() {
        _uiState.update { it.copy(isAiThinking = true) }
        viewModelScope.launch {
            delay(380L)
            val state = _uiState.value
            if (state.result != GameResult.ONGOING) return@launch
            val move = pickAiMove(state.board, state.difficulty)
            _uiState.update { it.copy(isAiThinking = false) }
            if (move != -1) {
                playSound(ToneGenerator.TONE_PROP_BEEP2)
                applyMove(move, Player.O)
            }
        }
    }

    private fun applyMove(index: Int, player: Player) {
        val newBoard = _uiState.value.board.toMutableList().apply { this[index] = player }
        val (result, winLine) = evaluateBoard(newBoard)

        if (result == GameResult.ONGOING) {
            _uiState.update {
                it.copy(
                    board = newBoard,
                    currentTurn = if (player == Player.X) Player.O else Player.X
                )
            }
            return
        }

        val prev = _uiState.value
        val newSessionX = prev.sessionXScore + if (result == GameResult.X_WINS) 1 else 0
        val newSessionO = prev.sessionOScore + if (result == GameResult.O_WINS) 1 else 0
        val isVsAi = prev.selectedMode != GameMode.TWO_PLAYERS

        val updatedStats = prev.stats.copy(
            xWins = prev.stats.xWins + if (result == GameResult.X_WINS) 1 else 0,
            oWins = prev.stats.oWins + if (result == GameResult.O_WINS) 1 else 0,
            draws = prev.stats.draws + if (result == GameResult.DRAW) 1 else 0,
            aiWins = prev.stats.aiWins + if (isVsAi && result == GameResult.O_WINS) 1 else 0,
            aiLosses = prev.stats.aiLosses + if (isVsAi && result == GameResult.X_WINS) 1 else 0
        )
        repository.saveStats(updatedStats)

        val challengeBanner = if (prev.selectedMode == GameMode.QUICK_CHALLENGE && (newSessionX >= 2 || newSessionO >= 2 || prev.currentRound >= 3)) {
            when {
                newSessionX > newSessionO -> "بطل التحدي السريع: اللاعب X 🏆"
                newSessionO > newSessionX -> "بطل التحدي السريع: اللاعب O 🏆"
                else -> "انتهى التحدي السريع بالتعادل 🤝"
            }
        } else null

        if (result == GameResult.X_WINS || result == GameResult.O_WINS) {
            playSound(ToneGenerator.TONE_PROP_ACK)
        }

        _uiState.update {
            it.copy(
                board = newBoard,
                result = result,
                winningLine = winLine,
                sessionXScore = newSessionX,
                sessionOScore = newSessionO,
                quickChallengeWinnerMessage = challengeBanner,
                stats = updatedStats
            )
        }
    }

    private fun evaluateBoard(board: List<Player?>): Pair<GameResult, List<Int>> {
        for (line in winLines) {
            val first = board[line[0]]
            if (first != null && first == board[line[1]] && first == board[line[2]]) {
                val res = if (first == Player.X) GameResult.X_WINS else GameResult.O_WINS
                return res to line
            }
        }
        return if (board.all { it != null }) GameResult.DRAW to emptyList() else GameResult.ONGOING to emptyList()
    }

    private fun pickAiMove(board: List<Player?>, difficulty: AiDifficulty): Int {
        val emptyCells = board.indices.filter { board[it] == null }
        if (emptyCells.isEmpty()) return -1

        return when (difficulty) {
            AiDifficulty.EASY -> emptyCells.random()
            AiDifficulty.MEDIUM -> {
                val mutable = board.toMutableList()
                for (idx in emptyCells) {
                    mutable[idx] = Player.O
                    if (evaluateBoard(mutable).first == GameResult.O_WINS) return idx
                    mutable[idx] = null
                }
                for (idx in emptyCells) {
                    mutable[idx] = Player.X
                    if (evaluateBoard(mutable).first == GameResult.X_WINS) return idx
                    mutable[idx] = null
                }
                if (mutable[4] == null) 4 else emptyCells.random()
            }
            AiDifficulty.HARD -> {
                val mutable = board.toMutableList()
                var bestScore = Int.MIN_VALUE
                var bestMove = emptyCells.first()
                for (idx in emptyCells) {
                    mutable[idx] = Player.O
                    val score = minimax(mutable, isMaximizing = false, depth = 0)
                    mutable[idx] = null
                    if (score > bestScore) {
                        bestScore = score
                        bestMove = idx
                    }
                }
                bestMove
            }
        }
    }

    private fun minimax(board: MutableList<Player?>, isMaximizing: Boolean, depth: Int): Int {
        val (res, _) = evaluateBoard(board)
        when (res) {
            GameResult.O_WINS -> return 10 - depth
            GameResult.X_WINS -> return depth - 10
            GameResult.DRAW -> return 0
            GameResult.ONGOING -> Unit
        }

        var best = if (isMaximizing) Int.MIN_VALUE else Int.MAX_VALUE
        for (i in 0..8) {
            if (board[i] == null) {
                board[i] = if (isMaximizing) Player.O else Player.X
                val score = minimax(board, !isMaximizing, depth + 1)
                board[i] = null
                best = if (isMaximizing) max(best, score) else min(best, score)
            }
        }
        return best
    }

    fun setTheme(theme: AppTheme) {
        val updated = _uiState.value.settings.copy(theme = theme)
        repository.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun toggleSound(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(soundEnabled = enabled)
        repository.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun toggleHaptic(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(hapticEnabled = enabled)
        repository.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun resetStats() {
        repository.resetStats()
        _uiState.update { it.copy(stats = GameStats()) }
    }

    private fun playSound(toneType: Int) {
        if (_uiState.value.settings.soundEnabled) {
            runCatching { toneGenerator?.startTone(toneType, 90) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { toneGenerator?.release() }
    }
}
package com.policevsthief.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.policevsthief.data.LevelRepository
import com.policevsthief.domain.engine.GameEngine
import com.policevsthief.domain.model.GameState
import com.policevsthief.domain.model.GameStatus
import com.policevsthief.domain.model.Position
import com.policevsthief.domain.model.Turn
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val gameEngine = GameEngine()
    private val levelRepo = LevelRepository(application)
    private val _gameState = MutableStateFlow(gameEngine.newGame(levelRepo.getLevel()))
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    fun onCellTapped(target: Position) {
        val state = _gameState.value
        if (state.currentTurn != Turn.THIEF || state.status != GameStatus.PLAYING) return
        if (!gameEngine.isAdjacentMove(state.thiefPos, target)) return

        val afterThief = gameEngine.moveThief(state, target)
        _gameState.value = afterThief

        if (afterThief.status == GameStatus.PLAYING && afterThief.currentTurn == Turn.POLICE) {
            triggerPoliceMove()
        } else if (afterThief.status == GameStatus.WIN) {
            handleWin()
        }
    }

    private fun triggerPoliceMove() {
        viewModelScope.launch {
            delay(600L)
            val afterPolice = gameEngine.movePolice(_gameState.value)
            _gameState.value = afterPolice
        }
    }

    private fun handleWin() {
        viewModelScope.launch {
            val newLevel = _gameState.value.level + 1
            levelRepo.saveLevel(newLevel)
            levelRepo.saveHighScore(newLevel - 1)
        }
    }

    fun restartGame() {
        _gameState.value = gameEngine.newGame(levelRepo.getLevel())
    }

    fun resetProgress() {
        levelRepo.resetLevel()
        _gameState.value = gameEngine.newGame(1)
    }

    fun getHighScore(): Int = levelRepo.getHighScore()
}

package com.example.horror

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class HorrorGameViewModel : ViewModel() {
    private var engine = HorrorGameEngine.createDefault()
    private val _uiState = MutableStateFlow(engine.snapshot())
    val uiState: StateFlow<HorrorGameSnapshot> = _uiState.asStateFlow()

    private val audioEngine = AudioEngine()
    private var gameLoopJob: Job? = null

    init {
        startLoop()
    }

    fun start() {
        engine.start()
        audioEngine.startAmbience()
        emit()
    }

    fun move(dx: Int, dy: Int) {
        engine.move(dx, dy)
        emit()
    }

    fun toggleFlashlight() {
        engine.toggleFlashlight()
        audioEngine.playTorchIgnite()
        emit()
    }

    fun toggleRunning() {
        engine.toggleRunning()
        emit()
    }

    fun interact() {
        engine.interact()
        emit()
    }

    fun restart() {
        engine = HorrorGameEngine.createDefault(Random.nextLong())
        engine.start()
        audioEngine.startAmbience()
        emit()
    }

    private fun startLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (isActive) {
                delay(300)
                if (engine.snapshot().status == HorrorStatus.PLAYING) {
                    engine.tick()
                    emit()
                }
            }
        }
    }

    private fun emit() {
        val newState = engine.snapshot()
        val previousState = _uiState.value
        if (newState.health < previousState.health) audioEngine.playHitImpact()
        if (newState.status == HorrorStatus.ESCAPED && previousState.status != HorrorStatus.ESCAPED) {
            audioEngine.playLevelUp()
        }
        _uiState.value = newState
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
        audioEngine.stopAmbience()
    }
}

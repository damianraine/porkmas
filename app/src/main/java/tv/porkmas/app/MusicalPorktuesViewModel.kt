package tv.porkmas.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tv.porkmas.app.data.OinkSfx
import tv.porkmas.core.porktues.DanceGapPreset
import tv.porkmas.core.porktues.FreezePausePreset
import tv.porkmas.core.porktues.FreezePose

enum class PorktuesPhase {
    Setup,
    Dancing,
    Frozen,
    HostPaused,
}

class MusicalPorktuesViewModel(app: Application) : AndroidViewModel(app) {
    private val porkmas = app as PorkmasApp
    private val oink = OinkSfx(app)
    private var danceJob: Job? = null

    var phase by mutableStateOf(PorktuesPhase.Setup)
        private set
    var gapPreset by mutableStateOf(DanceGapPreset.MEDIUM)
    var freezePreset by mutableStateOf(FreezePausePreset.STANDARD)
    var currentPose by mutableStateOf(FreezePose.TROTTER_SALUTE)
        private set
    var roundsPlayed by mutableIntStateOf(0)
        private set

    fun cycleGapPreset() {
        val next = (gapPreset.ordinal + 1) % DanceGapPreset.entries.size
        gapPreset = DanceGapPreset.entries[next]
    }

    fun cycleFreezePreset() {
        val next = (freezePreset.ordinal + 1) % FreezePausePreset.entries.size
        freezePreset = FreezePausePreset.entries[next]
    }

    fun startGame() {
        if (phase != PorktuesPhase.Setup) return
        roundsPlayed = 0
        phase = PorktuesPhase.Dancing
        scheduleOinkRound()
    }

    fun exitGame() {
        danceJob?.cancel()
        phase = PorktuesPhase.Setup
    }

    fun toggleHostPause() {
        when (phase) {
            PorktuesPhase.Dancing -> {
                danceJob?.cancel()
                porkmas.spotify.pause()
                phase = PorktuesPhase.HostPaused
            }
            PorktuesPhase.HostPaused -> {
                phase = PorktuesPhase.Dancing
                porkmas.spotify.play()
                scheduleOinkRound()
            }
            else -> Unit
        }
    }

    fun oinkNow() {
        when (phase) {
            PorktuesPhase.Dancing, PorktuesPhase.HostPaused -> triggerFreeze()
            else -> Unit
        }
    }

    private fun scheduleOinkRound() {
        danceJob?.cancel()
        danceJob = viewModelScope.launch {
            delay(gapPreset.randomDanceGapSec() * 1000L)
            if (phase == PorktuesPhase.Dancing) {
                triggerFreeze()
            }
        }
    }

    private fun triggerFreeze() {
        danceJob?.cancel()
        porkmas.spotify.pause()
        oink.playOink(volume = 1f)
        currentPose = FreezePose.random()
        phase = PorktuesPhase.Frozen
        viewModelScope.launch {
            delay(freezePreset.randomFreezeSec() * 1000L)
            if (phase == PorktuesPhase.Frozen) {
                roundsPlayed++
                phase = PorktuesPhase.Dancing
                porkmas.spotify.play()
                scheduleOinkRound()
            }
        }
    }

    override fun onCleared() {
        exitGame()
        oink.release()
        super.onCleared()
    }
}
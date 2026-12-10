package net.alphatab.android.sample

import alphaTab.LayoutMode
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ControlsState(
    val selectedTracks: Set<Int> = setOf(0),
    val countIn: Boolean = false,
    val metronome: Boolean = false,
    val looping: Boolean = false,
    val zoom: Double = 1.0,
    val layout: LayoutMode = LayoutMode.Page
)

class MainViewModel : ViewModel() {
    private val _controls = MutableStateFlow(ControlsState())
    val controls: StateFlow<ControlsState> = _controls.asStateFlow()

    fun resetTracks() {
        _controls.update { it.copy(selectedTracks = setOf(0)) }
    }

    fun toggleTrack(index: Int) {
        _controls.update {
            val tracks = if (index in it.selectedTracks) it.selectedTracks - index else it.selectedTracks + index
            if (tracks.isEmpty()) it else it.copy(selectedTracks = tracks)
        }
    }

    fun setCountIn(enabled: Boolean) {
        _controls.update { it.copy(countIn = enabled) }
    }

    fun setMetronome(enabled: Boolean) {
        _controls.update { it.copy(metronome = enabled) }
    }

    fun setLooping(enabled: Boolean) {
        _controls.update { it.copy(looping = enabled) }
    }

    fun setZoom(zoom: Double) {
        _controls.update { it.copy(zoom = zoom) }
    }

    fun setLayout(layout: LayoutMode) {
        _controls.update { it.copy(layout = layout) }
    }
}

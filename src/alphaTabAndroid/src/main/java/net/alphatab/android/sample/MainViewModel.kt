package net.alphatab.android.sample

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ControlsState(
    val selectedTracks: Set<Int> = setOf(0)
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
}

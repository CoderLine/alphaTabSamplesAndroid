package net.alphatab.android.sample

import alphaTab.LayoutMode
import alphaTab.model.Track
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val zoomLevels = listOf(0.25, 0.5, 0.75, 0.9, 1.0, 1.1, 1.25, 1.5, 2.0)
private val layouts = listOf(LayoutMode.Page to "Page", LayoutMode.Horizontal to "Horizontal")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlsSheet(
    controls: ControlsState,
    tracks: List<Track>,
    onToggleTrack: (Int) -> Unit,
    onCountInChange: (Boolean) -> Unit,
    onMetronomeChange: (Boolean) -> Unit,
    onLoopingChange: (Boolean) -> Unit,
    onZoomChange: (Double) -> Unit,
    onLayoutChange: (LayoutMode) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = controls.countIn,
                onClick = { onCountInChange(!controls.countIn) },
                label = { Text("Count-in") }
            )
            FilterChip(
                selected = controls.metronome,
                onClick = { onMetronomeChange(!controls.metronome) },
                label = { Text("Metronome") }
            )
            FilterChip(
                selected = controls.looping,
                onClick = { onLoopingChange(!controls.looping) },
                label = { Text("Loop") }
            )
        }
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                var expanded by remember { mutableStateOf(false) }
                OutlinedButton(onClick = { expanded = true }) {
                    Text("Zoom ${(controls.zoom * 100).toInt()}%")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    zoomLevels.forEach { zoom ->
                        DropdownMenuItem(
                            text = { Text("${(zoom * 100).toInt()}%") },
                            onClick = {
                                expanded = false
                                onZoomChange(zoom)
                            }
                        )
                    }
                }
            }
            SingleChoiceSegmentedButtonRow {
                layouts.forEachIndexed { i, (layout, label) ->
                    SegmentedButton(
                        selected = controls.layout == layout,
                        onClick = { onLayoutChange(layout) },
                        shape = SegmentedButtonDefaults.itemShape(i, layouts.size),
                        label = { Text(label) }
                    )
                }
            }
        }
        Text(
            "Tracks",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyColumn {
            items(tracks) { track ->
                val index = track.index.toInt()
                val selected = index in controls.selectedTracks
                ListItem(
                    headlineContent = { Text(track.name) },
                    leadingContent = { Checkbox(checked = selected, onCheckedChange = null) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.toggleable(value = selected, onValueChange = { onToggleTrack(index) })
                )
            }
        }
    }
}

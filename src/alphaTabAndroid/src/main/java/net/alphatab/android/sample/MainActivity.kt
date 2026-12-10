package net.alphatab.android.sample

import alphaTab.compose.AlphaTab
import alphaTab.compose.AlphaTabSource
import alphaTab.compose.TrackSelection
import alphaTab.compose.rememberAlphaTabState
import alphaTab.synth.PlayerState
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import net.alphatab.android.sample.ui.theme.AlphaTabTutorialTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlphaTabTutorialTheme {
                TutorialScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialScreen(viewModel: MainViewModel = viewModel()) {
    val alphaTab = rememberAlphaTabState()
    val score by alphaTab.score.collectAsStateWithLifecycle()
    val error by alphaTab.error.collectAsStateWithLifecycle()
    val isReady by alphaTab.isReadyForPlayback.collectAsStateWithLifecycle()
    val playerState by alphaTab.playerState.collectAsStateWithLifecycle()
    val position by alphaTab.position.collectAsStateWithLifecycle()
    val controls by viewModel.controls.collectAsStateWithLifecycle()
    var showControls by rememberSaveable { mutableStateOf(false) }

    var source by rememberSaveable(stateSaver = AlphaTabSource.Saver) {
        mutableStateOf<AlphaTabSource?>(null)
    }
    val context = LocalContext.current
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            source = AlphaTabSource.Uri(uri)
            viewModel.resetTracks()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(error) {
        error?.let { snackbarHostState.showSnackbar("Failed to load file: ${it.message}") }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(score?.title ?: "No file opened")
                        Text(score?.artist ?: "", style = MaterialTheme.typography.bodyMedium)
                    }
                },
                actions = {
                    IconButton(onClick = { openFile.launch(arrayOf("*/*")) }) {
                        Icon(painterResource(R.drawable.ic_folder_open), contentDescription = "Open file")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar {
                IconButton(enabled = isReady, onClick = { alphaTab.playPause() }) {
                    if (playerState == PlayerState.Playing) {
                        Icon(painterResource(R.drawable.ic_pause), contentDescription = "Pause")
                    } else {
                        Icon(painterResource(R.drawable.ic_play_arrow), contentDescription = "Play")
                    }
                }
                val trackNames = score?.tracks
                    ?.filter { it.index.toInt() in controls.selectedTracks }
                    ?.joinToString { it.name }
                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(trackNames ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        position?.let { "${formatTime(it.currentTime)} / ${formatTime(it.endTime)}" } ?: "",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(onClick = { showControls = true }) {
                    Icon(painterResource(R.drawable.ic_tune), contentDescription = "Controls")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        AlphaTab(
            state = alphaTab,
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            source = source,
            tracks = TrackSelection.Indexes(controls.selectedTracks.sorted())
        )
    }

    if (showControls) {
        ControlsSheet(
            controls = controls,
            tracks = score?.tracks?.toList().orEmpty(),
            onToggleTrack = viewModel::toggleTrack,
            onCountInChange = { enabled ->
                viewModel.setCountIn(enabled)
                alphaTab.api.countInVolume = if (enabled) 1.0 else 0.0
            },
            onMetronomeChange = { enabled ->
                viewModel.setMetronome(enabled)
                alphaTab.api.metronomeVolume = if (enabled) 1.0 else 0.0
            },
            onLoopingChange = { enabled ->
                viewModel.setLooping(enabled)
                alphaTab.api.isLooping = enabled
            },
            onZoomChange = { zoom ->
                viewModel.setZoom(zoom)
                alphaTab.updateSettings { display.scale = zoom }
            },
            onLayoutChange = { layout ->
                viewModel.setLayout(layout)
                alphaTab.updateSettings { display.layoutMode = layout }
            },
            onDismiss = { showControls = false }
        )
    }
}

private fun formatTime(milliseconds: Double): String {
    val seconds = (milliseconds / 1000).toInt()
    return "%02d:%02d".format(seconds / 60, seconds % 60)
}

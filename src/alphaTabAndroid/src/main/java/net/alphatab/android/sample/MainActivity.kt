package net.alphatab.android.sample

import alphaTab.compose.AlphaTab
import alphaTab.compose.AlphaTabSource
import alphaTab.compose.rememberAlphaTabState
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
fun TutorialScreen() {
    val alphaTab = rememberAlphaTabState()
    val score by alphaTab.score.collectAsStateWithLifecycle()
    val error by alphaTab.error.collectAsStateWithLifecycle()

    var source by rememberSaveable(stateSaver = AlphaTabSource.Saver) {
        mutableStateOf<AlphaTabSource?>(null)
    }
    val context = LocalContext.current
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            source = AlphaTabSource.Uri(uri)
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
                Text(score?.tracks?.firstOrNull()?.name ?: "", modifier = Modifier.padding(horizontal = 16.dp))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        AlphaTab(
            state = alphaTab,
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            source = source
        )
    }
}

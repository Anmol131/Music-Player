package com.example.musicplayer

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.musicplayer.ui.components.MiniPlayer
import com.example.musicplayer.ui.screens.HomeScreen
import com.example.musicplayer.ui.screens.NowPlayingScreen
import com.example.musicplayer.ui.theme.MusicPlayerTheme
import com.example.musicplayer.viewmodel.MusicViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import androidx.compose.runtime.saveable.rememberSaveable
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.isGranted

class MainActivity : ComponentActivity() {
    private val viewModel: MusicViewModel by viewModels()

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MusicPlayerTheme {
                val permissionsToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    listOf(
                        Manifest.permission.READ_MEDIA_AUDIO,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                } else {
                    listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                }

                val permissionState = rememberMultiplePermissionsState(permissionsToRequest)
                
                LaunchedEffect(Unit) {
                    permissionState.launchMultiplePermissionRequest()
                }

                if (permissionState.allPermissionsGranted) {
                    MainAppContent(viewModel)
                } else {
                    // Show a simple permission required screen
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.Text(
                            text = "Please grant storage permissions to see your music.",
                            color = androidx.compose.ui.graphics.Color.White
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadSongs()
    }
}

@Composable
fun MainAppContent(viewModel: MusicViewModel) {
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    val currentSong by viewModel.currentSong
    val isPlaying by viewModel.isPlaying

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (currentSong != null && !showNowPlaying) {
                    MiniPlayer(
                        song = currentSong,
                        isPlaying = isPlaying,
                        onTogglePlay = { viewModel.togglePlayPause() },
                        onNext = { viewModel.skipToNext() },
                        onClick = { showNowPlaying = true }
                    )
                }
            }
        ) { paddingValues ->
            HomeScreen(
                viewModel = viewModel,
                onSongClick = { /* Logic inside HomeScreen calls playSong */ }
            )
        }

        if (showNowPlaying) {
            NowPlayingScreen(
                viewModel = viewModel,
                onBack = { showNowPlaying = false }
            )
        }
    }
}

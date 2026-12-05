package com.gazetemansetleri.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gazetemansetleri.app.ui.GazeteMansetleriTheme
import com.gazetemansetleri.app.ui.HeadlineViewerScreen
import com.gazetemansetleri.app.ui.MainViewModel
import com.gazetemansetleri.app.ui.NewspaperGridScreen

class MainActivity : ComponentActivity() {

    private lateinit var mainViewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        mainViewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setContent {
            GazeteMansetleriTheme {
                val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

                BackHandler(enabled = uiState.viewerIndex != null) {
                    mainViewModel.closeViewer()
                }

                val viewerIndex = uiState.viewerIndex
                if (viewerIndex != null && uiState.activeNewspapers.isNotEmpty()) {
                    HeadlineViewerScreen(
                        newspapers = uiState.activeNewspapers,
                        initialIndex = viewerIndex,
                        onResolveDetailFallback = mainViewModel::resolveDetailFallback,
                        onBack = mainViewModel::closeViewer
                    )
                } else {
                    NewspaperGridScreen(
                        state = uiState,
                        onRefresh = mainViewModel::manualRefresh,
                        onSelectRegion = mainViewModel::selectRegion,
                        onOpenNewspaper = mainViewModel::openNewspaper
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        mainViewModel.refreshOnAppOpen()
    }
}

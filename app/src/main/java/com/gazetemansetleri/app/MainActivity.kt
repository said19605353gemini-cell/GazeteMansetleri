package com.gazetemansetleri.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gazetemansetleri.app.ui.GazeteMansetleriTheme
import com.gazetemansetleri.app.ui.HeadlineViewerScreen
import com.gazetemansetleri.app.ui.MainViewModel
import com.gazetemansetleri.app.ui.NewspaperGridScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GazeteMansetleriTheme {
                val mainViewModel: MainViewModel = viewModel()
                val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

                BackHandler(enabled = uiState.viewerIndex != null) {
                    mainViewModel.closeViewer()
                }

                val viewerIndex = uiState.viewerIndex
                if (viewerIndex != null && uiState.filteredNewspapers.isNotEmpty()) {
                    HeadlineViewerScreen(
                        newspapers = uiState.filteredNewspapers,
                        initialIndex = viewerIndex,
                        favoriteIds = uiState.favoriteIds,
                        onToggleFavorite = mainViewModel::toggleFavorite,
                        onResolveDetailFallback = mainViewModel::resolveDetailFallback,
                        onBack = mainViewModel::closeViewer
                    )
                } else {
                    NewspaperGridScreen(
                        state = uiState,
                        onRefresh = { mainViewModel.loadNewspapers(isUserRefresh = true) },
                        onSelectCategory = mainViewModel::selectCategory,
                        onSearchQueryChange = mainViewModel::updateSearchQuery,
                        onToggleSearch = mainViewModel::toggleSearch,
                        onToggleButtonsOnlyMode = mainViewModel::toggleButtonsOnlyMode,
                        onToggleFavorite = mainViewModel::toggleFavorite,
                        onOpenNewspaper = mainViewModel::openNewspaper
                    )
                }
            }
        }
    }
}

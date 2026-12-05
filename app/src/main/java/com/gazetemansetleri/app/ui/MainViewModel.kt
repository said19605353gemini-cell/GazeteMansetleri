package com.gazetemansetleri.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gazetemansetleri.app.GazeteApplication
import com.gazetemansetleri.app.data.Newspaper
import com.gazetemansetleri.app.data.NewspaperRegion
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isInitialLoading: Boolean = true,
    val isBackgroundUpdating: Boolean = false,
    val isPullRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val selectedRegion: NewspaperRegion = NewspaperRegion.TURKISH,
    val turkishNewspapers: List<Newspaper> = emptyList(),
    val foreignNewspapers: List<Newspaper> = emptyList(),
    val dateBanner: String = "",
    val viewerIndex: Int? = null
) {
    val activeNewspapers: List<Newspaper>
        get() = when (selectedRegion) {
            NewspaperRegion.TURKISH -> turkishNewspapers
            NewspaperRegion.FOREIGN -> foreignNewspapers
        }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as GazeteApplication).repository

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null
    private var lastFetchCompletedAtMs: Long = 0L

    fun refreshOnAppOpen() {
        val now = System.currentTimeMillis()
        val hasExistingData =
            _uiState.value.turkishNewspapers.isNotEmpty() || _uiState.value.foreignNewspapers.isNotEmpty()

        // Always fetch on cold start; on subsequent foreground resumes avoid redundant burst within 10s
        if (hasExistingData && now - lastFetchCompletedAtMs < FOREGROUND_COOLDOWN_MS) {
            return
        }
        startRefresh(isPullRefresh = false)
    }

    fun manualRefresh() {
        startRefresh(isPullRefresh = true)
    }

    private fun startRefresh(isPullRefresh: Boolean) {
        if (fetchJob?.isActive == true) return

        fetchJob = viewModelScope.launch {
            val hasData =
                _uiState.value.turkishNewspapers.isNotEmpty() || _uiState.value.foreignNewspapers.isNotEmpty()

            _uiState.update { state ->
                state.copy(
                    isInitialLoading = !hasData,
                    isBackgroundUpdating = hasData && !isPullRefresh,
                    isPullRefreshing = isPullRefresh,
                    errorMessage = if (hasData) null else state.errorMessage
                )
            }

            runCatching {
                repository.fetchAllNewspapers()
            }.onSuccess { result ->
                lastFetchCompletedAtMs = System.currentTimeMillis()
                _uiState.update { state ->
                    val currentListSize = when (state.selectedRegion) {
                        NewspaperRegion.TURKISH -> result.turkish.size
                        NewspaperRegion.FOREIGN -> result.foreign.size
                    }
                    state.copy(
                        isInitialLoading = false,
                        isBackgroundUpdating = false,
                        isPullRefreshing = false,
                        errorMessage = null,
                        turkishNewspapers = result.turkish,
                        foreignNewspapers = result.foreign,
                        dateBanner = result.dateBanner,
                        viewerIndex = state.viewerIndex?.takeIf { it in 0 until currentListSize }
                    )
                }
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        isInitialLoading = false,
                        isBackgroundUpdating = false,
                        isPullRefreshing = false,
                        errorMessage = if (state.turkishNewspapers.isEmpty() && state.foreignNewspapers.isEmpty()) {
                            err.message ?: "Manşetler yüklenemedi."
                        } else {
                            null
                        }
                    )
                }
            }
        }
    }

    fun selectRegion(region: NewspaperRegion) {
        _uiState.update { it.copy(selectedRegion = region, viewerIndex = null) }
    }

    fun openNewspaper(index: Int) {
        if (index in _uiState.value.activeNewspapers.indices) {
            _uiState.update { it.copy(viewerIndex = index) }
        }
    }

    fun closeViewer() {
        _uiState.update { it.copy(viewerIndex = null) }
    }

    suspend fun resolveDetailFallback(detailPageUrl: String): String? {
        return repository.resolveDetailImageUrl(detailPageUrl)
    }

    companion object {
        private const val FOREGROUND_COOLDOWN_MS = 10_000L
    }
}

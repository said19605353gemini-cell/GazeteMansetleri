package com.gazetemansetleri.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gazetemansetleri.app.GazeteApplication
import com.gazetemansetleri.app.data.Newspaper
import com.gazetemansetleri.app.data.NewspaperCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class MainUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val newspapers: List<Newspaper> = emptyList(),
    val filteredNewspapers: List<Newspaper> = emptyList(),
    val selectedCategory: NewspaperCategory = NewspaperCategory.ALL,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val buttonsOnlyMode: Boolean = false,
    val favoriteIds: Set<String> = emptySet(),
    val dateBanner: String = "",
    val sourceName: String = "",
    val viewerIndex: Int? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as GazeteApplication).repository

    private val _uiState = MutableStateFlow(
        MainUiState(
            favoriteIds = repository.getFavoriteIds(),
            buttonsOnlyMode = repository.isButtonsOnlyMode()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadNewspapers(isUserRefresh = false)
    }

    fun loadNewspapers(isUserRefresh: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isLoading = state.newspapers.isEmpty() && !isUserRefresh,
                    isRefreshing = isUserRefresh,
                    errorMessage = if (state.newspapers.isEmpty()) null else state.errorMessage
                )
            }

            runCatching {
                repository.fetchNewspapers()
            }.onSuccess { result ->
                _uiState.update { state ->
                    val filtered = applyFilters(
                        newspapers = result.newspapers,
                        category = state.selectedCategory,
                        query = state.searchQuery,
                        favorites = state.favoriteIds
                    )
                    state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = null,
                        newspapers = result.newspapers,
                        filteredNewspapers = filtered,
                        dateBanner = result.dateBanner,
                        sourceName = result.sourceName
                    )
                }
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = err.message
                            ?: "Manşetler yüklenirken bir sorun oluştu."
                    )
                }
            }
        }
    }

    fun selectCategory(category: NewspaperCategory) {
        _uiState.update { state ->
            state.copy(
                selectedCategory = category,
                filteredNewspapers = applyFilters(
                    newspapers = state.newspapers,
                    category = category,
                    query = state.searchQuery,
                    favorites = state.favoriteIds
                )
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredNewspapers = applyFilters(
                    newspapers = state.newspapers,
                    category = state.selectedCategory,
                    query = query,
                    favorites = state.favoriteIds
                )
            )
        }
    }

    fun toggleSearch() {
        _uiState.update { state ->
            val nextVisible = !state.isSearchVisible
            val nextQuery = if (nextVisible) state.searchQuery else ""
            state.copy(
                isSearchVisible = nextVisible,
                searchQuery = nextQuery,
                filteredNewspapers = applyFilters(
                    newspapers = state.newspapers,
                    category = state.selectedCategory,
                    query = nextQuery,
                    favorites = state.favoriteIds
                )
            )
        }
    }

    fun toggleButtonsOnlyMode() {
        _uiState.update { state ->
            val next = !state.buttonsOnlyMode
            repository.saveButtonsOnlyMode(next)
            state.copy(buttonsOnlyMode = next)
        }
    }

    fun toggleFavorite(newspaperId: String) {
        _uiState.update { state ->
            val nextFavs = state.favoriteIds.toMutableSet().apply {
                if (!add(newspaperId)) remove(newspaperId)
            }.toSet()
            repository.saveFavoriteIds(nextFavs)
            state.copy(
                favoriteIds = nextFavs,
                filteredNewspapers = applyFilters(
                    newspapers = state.newspapers,
                    category = state.selectedCategory,
                    query = state.searchQuery,
                    favorites = nextFavs
                )
            )
        }
    }

    fun openNewspaper(index: Int) {
        if (index in _uiState.value.filteredNewspapers.indices) {
            _uiState.update { it.copy(viewerIndex = index) }
        }
    }

    fun closeViewer() {
        _uiState.update { it.copy(viewerIndex = null) }
    }

    suspend fun resolveDetailFallback(detailPageUrl: String): String? {
        return repository.resolveDetailImageUrl(detailPageUrl)
    }

    private fun applyFilters(
        newspapers: List<Newspaper>,
        category: NewspaperCategory,
        query: String,
        favorites: Set<String>
    ): List<Newspaper> {
        val trLocale = Locale("tr", "TR")
        val normalizedQuery = query.trim().lowercase(trLocale)

        val filtered = newspapers.filter { paper ->
            val categoryMatch = when (category) {
                NewspaperCategory.ALL -> true
                NewspaperCategory.FAVORITES -> paper.id in favorites
                else -> paper.category == category
            }
            val queryMatch = normalizedQuery.isEmpty() ||
                paper.name.lowercase(trLocale).contains(normalizedQuery)
            categoryMatch && queryMatch
        }

        // Pin favorites to top in ALL view for quick access while keeping source order otherwise
        return if (category == NewspaperCategory.ALL && favorites.isNotEmpty()) {
            filtered.sortedByDescending { it.id in favorites }
        } else {
            filtered
        }
    }
}

package com.example.ui.explore

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CategoryInfo
import com.example.data.model.GenreItem
import com.example.data.model.PaginatedPosts
import com.example.data.prefs.UserPrefsStore
import com.example.data.repository.NekoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ExploreMode {
  LATEST,
  SEARCH,
  CATEGORY,
  GENRE,
}

data class ExploreUiState(
  val searchInput: String = "",
  val activeMode: ExploreMode = ExploreMode.LATEST,
  val activeCategorySlug: String = "latest",
  val activeGenreSlug: String? = null,
  val activeGenreName: String? = null,
  val activeSearchQuery: String = "",
  val categories: List<CategoryInfo> = emptyList(),
  val allGenres: List<GenreItem> = emptyList(),
  val isLoadingGenres: Boolean = false,
  val isLoadingFeed: Boolean = true,
  val errorMessage: String? = null,
  val feed: PaginatedPosts? = null,
)

class ExploreViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = NekoRepository()
  private val prefs = UserPrefsStore(application.applicationContext)

  private val _uiState = MutableStateFlow(ExploreUiState())
  val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

  val recentSearches: StateFlow<List<String>> =
    prefs.recentSearches.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

  init {
    loadInitialMeta()
    loadLatest(1)
  }

  private fun loadInitialMeta() {
    viewModelScope.launch {
      repository.getCategories().onSuccess { cats ->
        _uiState.update { it.copy(categories = cats) }
      }
    }
    loadGenres()
  }

  fun loadGenres() {
    if (_uiState.value.allGenres.isNotEmpty() || _uiState.value.isLoadingGenres) return
    _uiState.update { it.copy(isLoadingGenres = true) }
    viewModelScope.launch {
      repository
        .getGenres()
        .onSuccess { genres -> _uiState.update { it.copy(allGenres = genres, isLoadingGenres = false) } }
        .onFailure { _uiState.update { it.copy(isLoadingGenres = false) } }
    }
  }

  fun onSearchInputChange(value: String) {
    _uiState.update { it.copy(searchInput = value) }
  }

  fun submitSearch(queryOverride: String? = null) {
    val q = (queryOverride ?: _uiState.value.searchInput).trim()
    if (q.isBlank()) {
      selectCategory("latest")
      return
    }
    _uiState.update {
      it.copy(
        searchInput = q,
        activeMode = ExploreMode.SEARCH,
        activeSearchQuery = q,
        activeCategorySlug = "",
        activeGenreSlug = null,
        activeGenreName = null,
      )
    }
    viewModelScope.launch {
      prefs.addRecentSearch(q)
      fetchPage(1)
    }
  }

  fun clearRecentSearches() {
    viewModelScope.launch { prefs.clearRecentSearches() }
  }

  fun selectCategory(slug: String) {
    val mode = if (slug == "latest") ExploreMode.LATEST else ExploreMode.CATEGORY
    _uiState.update {
      it.copy(
        activeMode = mode,
        activeCategorySlug = slug,
        activeGenreSlug = null,
        activeGenreName = null,
      )
    }
    fetchPage(1)
  }

  fun selectGenre(slug: String, displayName: String? = null) {
    _uiState.update {
      it.copy(
        activeMode = ExploreMode.GENRE,
        activeGenreSlug = slug,
        activeGenreName = displayName ?: slug.replace("-", " "),
        activeCategorySlug = "",
      )
    }
    fetchPage(1)
  }

  fun loadLatest(page: Int = 1) {
    _uiState.update {
      it.copy(activeMode = ExploreMode.LATEST, activeCategorySlug = "latest", activeGenreSlug = null)
    }
    fetchPage(page)
  }

  fun retry() {
    val currentPage = _uiState.value.feed?.page ?: 1
    fetchPage(currentPage)
  }

  fun nextPage() {
    val feed = _uiState.value.feed ?: return
    if (feed.hasNext && !_uiState.value.isLoadingFeed) {
      fetchPage(feed.page + 1)
    }
  }

  fun prevPage() {
    val feed = _uiState.value.feed ?: return
    if (feed.hasPrev && feed.page > 1 && !_uiState.value.isLoadingFeed) {
      fetchPage(feed.page - 1)
    }
  }

  private fun fetchPage(page: Int) {
    val state = _uiState.value
    _uiState.update { it.copy(isLoadingFeed = true, errorMessage = null) }
    viewModelScope.launch {
      val result =
        when (state.activeMode) {
          ExploreMode.LATEST -> repository.getLatest(page)
          ExploreMode.SEARCH -> repository.search(state.activeSearchQuery, page)
          ExploreMode.CATEGORY -> repository.getCategory(state.activeCategorySlug, page)
          ExploreMode.GENRE ->
            repository.getByGenre(state.activeGenreSlug ?: "action", page)
        }
      result
        .onSuccess { paginated ->
          _uiState.update { it.copy(isLoadingFeed = false, feed = paginated, errorMessage = null) }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isLoadingFeed = false,
              errorMessage = err.message ?: "Gagal memuat hasil.",
            )
          }
        }
    }
  }
}

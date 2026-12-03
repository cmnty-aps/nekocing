package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.HomeData
import com.example.data.repository.NekoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HomeUiState {
  data object Loading : HomeUiState
  data class Success(val data: HomeData, val isPaging: Boolean = false) : HomeUiState
  data class Error(val message: String) : HomeUiState
}

class HomeViewModel(
  private val repository: NekoRepository = NekoRepository(),
) : ViewModel() {

  private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
  val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

  private var currentPage = 1

  init {
    loadHome(1)
  }

  fun loadHome(page: Int = currentPage) {
    val currentData = (_uiState.value as? HomeUiState.Success)?.data
    if (currentData == null) {
      _uiState.value = HomeUiState.Loading
    } else {
      _uiState.value = HomeUiState.Success(currentData, isPaging = true)
    }
    viewModelScope.launch {
      repository
        .getHome(page)
        .onSuccess { home ->
          currentPage = page
          _uiState.value = HomeUiState.Success(home, isPaging = false)
        }
        .onFailure { err ->
          if (currentData != null && page != 1) {
            _uiState.value = HomeUiState.Success(currentData, isPaging = false)
          } else {
            _uiState.value = HomeUiState.Error(err.message ?: "Gagal memuat beranda.")
          }
        }
    }
  }

  fun nextPage() {
    val state = _uiState.value as? HomeUiState.Success ?: return
    val latest = state.data.latestEpisodes ?: return
    if (latest.hasNext && !state.isPaging) {
      loadHome(latest.page + 1)
    }
  }

  fun prevPage() {
    val state = _uiState.value as? HomeUiState.Success ?: return
    val latest = state.data.latestEpisodes ?: return
    if (latest.hasPrev && latest.page > 1 && !state.isPaging) {
      loadHome(latest.page - 1)
    }
  }
}

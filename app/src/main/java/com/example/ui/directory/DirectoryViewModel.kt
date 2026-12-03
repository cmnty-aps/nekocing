package com.example.ui.directory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.SeriesGridItem
import com.example.data.repository.NekoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DirectoryType {
  HENTAI,
  JAV,
}

data class DirectoryUiState(
  val type: DirectoryType = DirectoryType.HENTAI,
  val selectedLetter: String = "A",
  val query: String = "",
  val letters: List<String> = DEFAULT_LETTERS,
  val items: List<SeriesGridItem> = emptyList(),
  val totalCount: Int = 0,
  val isLoading: Boolean = true,
  val errorMessage: String? = null,
) {
  companion object {
    val DEFAULT_LETTERS = listOf("#") + ('A'..'Z').map { it.toString() }
  }
}

class DirectoryViewModel(
  private val repository: NekoRepository = NekoRepository(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(DirectoryUiState())
  val uiState: StateFlow<DirectoryUiState> = _uiState.asStateFlow()

  private var filterJob: Job? = null

  init {
    loadDirectory()
  }

  fun selectType(type: DirectoryType) {
    if (_uiState.value.type == type) return
    _uiState.update { it.copy(type = type, selectedLetter = "A") }
    loadDirectory()
  }

  fun selectLetter(letter: String) {
    val next = if (_uiState.value.selectedLetter == letter) "" else letter
    _uiState.update { it.copy(selectedLetter = next) }
    loadDirectory()
  }

  fun onQueryChange(q: String) {
    _uiState.update { it.copy(query = q) }
    filterJob?.cancel()
    filterJob =
      viewModelScope.launch {
        delay(350)
        loadDirectory()
      }
  }

  fun submitFilter() {
    filterJob?.cancel()
    loadDirectory()
  }

  fun loadDirectory() {
    val state = _uiState.value
    _uiState.update { it.copy(isLoading = true, errorMessage = null) }
    viewModelScope.launch {
      val letterArg = state.selectedLetter.takeIf { it.isNotBlank() }
      val queryArg = state.query.trim().takeIf { it.isNotBlank() }
      val result =
        when (state.type) {
          DirectoryType.HENTAI -> repository.getHentaiList(letter = letterArg, query = queryArg)
          DirectoryType.JAV -> repository.getJavList(letter = letterArg, query = queryArg)
        }
      result
        .onSuccess { data ->
          _uiState.update {
            it.copy(
              isLoading = false,
              letters =
                if (data.letters.isNotEmpty()) data.letters else DirectoryUiState.DEFAULT_LETTERS,
              items = data.results,
              totalCount = data.total,
              errorMessage = null,
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isLoading = false,
              errorMessage = err.message ?: "Gagal memuat direktori.",
            )
          }
        }
    }
  }
}

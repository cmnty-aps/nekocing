package com.example.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ScheduleItem
import com.example.data.repository.NekoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScheduleUiState(
  val statusFilter: String = "all",
  val producerFilter: String = "",
  val items: List<ScheduleItem> = emptyList(),
  val total: Int = 0,
  val isLoading: Boolean = true,
  val errorMessage: String? = null,
)

class ScheduleViewModel(
  private val repository: NekoRepository = NekoRepository(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(ScheduleUiState())
  val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

  private var filterJob: Job? = null

  init {
    loadSchedule()
  }

  fun selectStatus(status: String) {
    _uiState.update { it.copy(statusFilter = status) }
    loadSchedule()
  }

  fun onProducerFilterChange(producer: String) {
    _uiState.update { it.copy(producerFilter = producer) }
    filterJob?.cancel()
    filterJob =
      viewModelScope.launch {
        delay(350)
        loadSchedule()
      }
  }

  fun applyProducerFilter(producer: String = _uiState.value.producerFilter) {
    filterJob?.cancel()
    _uiState.update { it.copy(producerFilter = producer) }
    loadSchedule()
  }

  fun loadSchedule() {
    val state = _uiState.value
    _uiState.update { it.copy(isLoading = true, errorMessage = null) }
    viewModelScope.launch {
      repository
        .getSchedule(
          producer = state.producerFilter.trim().takeIf { it.isNotBlank() },
          status = state.statusFilter,
        )
        .onSuccess { data ->
          _uiState.update {
            it.copy(
              isLoading = false,
              items = data.schedule,
              total = data.total,
              errorMessage = null,
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isLoading = false,
              errorMessage = err.message ?: "Gagal memuat jadwal rilis.",
            )
          }
        }
    }
  }
}

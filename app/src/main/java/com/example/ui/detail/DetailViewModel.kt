package com.example.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DetailData
import com.example.data.model.StreamInfo
import com.example.data.prefs.UserPrefsStore
import com.example.data.repository.NekoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DetailUiState {
  data object Loading : DetailUiState
  data class Success(
    val detail: DetailData,
    val selectedServerIndex: Int = 0,
    val activeStreamUrl: String? = null,
    val activeIsHls: Boolean = false,
    val isRefreshingStream: Boolean = false,
    val streamMessage: String? = null,
  ) : DetailUiState

  data class Error(val message: String) : DetailUiState
}

class DetailViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = NekoRepository()
  private val prefs = UserPrefsStore(application.applicationContext)

  private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
  val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

  private var lastSlug: String? = null
  private var lastUrl: String? = null
  private var lastHint: String = "auto"

  fun load(slug: String?, url: String?, hint: String = "auto", forceReload: Boolean = false) {
    if (
      !forceReload &&
        _uiState.value is DetailUiState.Success &&
        lastSlug == slug &&
        lastUrl == url &&
        lastHint == hint
    ) {
      return
    }
    lastSlug = slug
    lastUrl = url
    lastHint = hint
    _uiState.value = DetailUiState.Loading

    viewModelScope.launch {
      val preferredServer = prefs.preferredServer.first()
      val result =
        when (hint) {
          "random" -> repository.getRandom(server = preferredServer)
          "series" -> repository.getSeries(slug = slug, url = url)
          "episode" -> repository.getEpisode(slug = slug, url = url, server = preferredServer)
          else -> repository.getDetail(slug = slug, url = url, server = preferredServer)
        }

      result
        .onSuccess { detail ->
          val streams = detail.streams
          val initialIdx =
            if (streams.isNotEmpty()) {
              val preferredIdx = (preferredServer - 1).coerceIn(0, streams.lastIndex)
              if (streams[preferredIdx].playableUrl != null) preferredIdx
              else streams.indexOfFirst { it.playableUrl != null }.coerceAtLeast(0)
            } else 0
          val chosenStream = streams.getOrNull(initialIdx)
          val playableUrl = chosenStream?.playableUrl ?: detail.primaryPlayableUrl
          val isHls =
            if (chosenStream != null) {
              chosenStream.type.equals("m3u8", ignoreCase = true) ||
                !chosenStream.hlsProxyUrl.isNullOrBlank()
            } else {
              detail.streamType.equals("m3u8", ignoreCase = true) ||
                !detail.hlsProxyUrl.isNullOrBlank()
            }

          _uiState.value =
            DetailUiState.Success(
              detail = detail,
              selectedServerIndex = initialIdx,
              activeStreamUrl = playableUrl,
              activeIsHls = isHls,
              streamMessage = chosenStream?.extractionError,
            )
        }
        .onFailure { err ->
          _uiState.value = DetailUiState.Error(err.message ?: "Gagal memuat detail konten.")
        }
    }
  }

  fun retry() {
    load(lastSlug, lastUrl, lastHint, forceReload = true)
  }

  fun loadRandomAgain() {
    load(null, null, hint = "random", forceReload = true)
  }

  fun selectServer(index: Int) {
    val current = _uiState.value as? DetailUiState.Success ?: return
    val stream = current.detail.streams.getOrNull(index) ?: return

    viewModelScope.launch { prefs.setPreferredServer(index + 1) }

    val directPlayable = stream.playableUrl
    if (!directPlayable.isNullOrBlank()) {
      val isHls =
        stream.type.equals("m3u8", ignoreCase = true) || !stream.hlsProxyUrl.isNullOrBlank()
      _uiState.value =
        current.copy(
          selectedServerIndex = index,
          activeStreamUrl = directPlayable,
          activeIsHls = isHls,
          streamMessage = null,
        )
    } else {
      extractFreshForServer(index, stream)
    }
  }

  fun refreshCurrentServer() {
    val current = _uiState.value as? DetailUiState.Success ?: return
    val idx = current.selectedServerIndex
    val stream = current.detail.streams.getOrNull(idx)
    extractFreshForServer(idx, stream)
  }

  private fun extractFreshForServer(index: Int, stream: StreamInfo?) {
    val current = _uiState.value as? DetailUiState.Success ?: return
    val detail = current.detail
    _uiState.update {
      (it as? DetailUiState.Success)?.copy(
        selectedServerIndex = index,
        isRefreshingStream = true,
        streamMessage = null,
      ) ?: it
    }
    viewModelScope.launch {
      val res =
        repository.extractStream(
          slug = detail.slug.takeIf { it.isNotBlank() },
          url = stream?.url?.takeIf { it.isNotBlank() } ?: detail.url.takeIf { it.isNotBlank() },
          server = index + 1,
          fresh = true,
        )
      res
        .onSuccess { extracted ->
          val updatedInfo = extracted.toStreamInfo(stream?.server ?: "Server ${index + 1}")
          val updatedStreams =
            detail.streams.mapIndexed { i, existing -> if (i == index) updatedInfo else existing }
          val isHls =
            updatedInfo.type.equals("m3u8", ignoreCase = true) ||
              !updatedInfo.hlsProxyUrl.isNullOrBlank()
          _uiState.value =
            current.copy(
              detail = detail.copy(streams = updatedStreams),
              selectedServerIndex = index,
              activeStreamUrl = updatedInfo.playableUrl,
              activeIsHls = isHls,
              isRefreshingStream = false,
              streamMessage =
                if (updatedInfo.playableUrl == null) "Stream tidak tersedia pada server ini."
                else null,
            )
        }
        .onFailure { err ->
          _uiState.update {
            (it as? DetailUiState.Success)?.copy(
              isRefreshingStream = false,
              streamMessage = err.message ?: "Ekstraksi server gagal.",
            ) ?: it
          }
        }
    }
  }
}

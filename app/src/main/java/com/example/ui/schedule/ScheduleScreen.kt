package com.example.ui.schedule

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ScheduleItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.NetworkPosterImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
  onOpenDetailUrl: (String) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: ScheduleViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val keyboard = LocalSoftwareKeyboardController.current

  val statuses =
    listOf(
      "all" to "Semua",
      "upcoming" to "Segera Rilis",
      "released" to "Sudah Rilis",
    )

  Column(
    modifier = modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(statuses) { (key, label) ->
        val selected = uiState.statusFilter == key
        Surface(
          shape = RoundedCornerShape(50),
          color =
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
          modifier =
            Modifier.clip(RoundedCornerShape(50))
              .clickable { viewModel.selectStatus(key) }
              .testTag("schedule_status_$key"),
        ) {
          Text(
            text = label,
            style =
              MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
              ),
            color =
              if (selected) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          )
        }
      }
    }

    OutlinedTextField(
      value = uiState.producerFilter,
      onValueChange = viewModel::onProducerFilterChange,
      modifier =
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("schedule_producer_input"),
      placeholder = { Text("Filter studio/producer (misal: Queen Bee)...") },
      leadingIcon = {
        Icon(
          Icons.Outlined.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      trailingIcon = {
        if (uiState.producerFilter.isNotEmpty()) {
          IconButton(onClick = { viewModel.applyProducerFilter("") }) {
            Icon(Icons.Outlined.Clear, contentDescription = "Hapus filter")
          }
        }
      },
      singleLine = true,
      shape = MaterialTheme.shapes.large,
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.outline,
          unfocusedBorderColor = Color.Transparent,
          focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
          unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
      keyboardActions =
        KeyboardActions(
          onSearch = {
            keyboard?.hide()
            viewModel.applyProducerFilter()
          }
        ),
    )

    when {
      uiState.isLoading && uiState.items.isEmpty() -> LoadingStateView("Memuat jadwal rilis...")
      uiState.errorMessage != null && uiState.items.isEmpty() ->
        ErrorStateView(
          message = uiState.errorMessage ?: "Gagal memuat jadwal.",
          onRetry = viewModel::loadSchedule,
        )
      uiState.items.isEmpty() ->
        EmptyStateView(
          title = "Jadwal tidak ditemukan",
          subtitle = "Coba ubah status rilis atau nama studio.",
        )
      else -> {
        PullToRefreshBox(
          isRefreshing = uiState.isLoading,
          onRefresh = viewModel::loadSchedule,
          modifier = Modifier.fillMaxSize(),
        ) {
          BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columns = if (maxWidth >= 700.dp) 2 else 1
            val rows = if (columns > 1) uiState.items.chunked(columns) else emptyList()

            LazyColumn(
              modifier = Modifier.fillMaxSize().testTag("schedule_list"),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
              verticalArrangement = Arrangement.spacedBy(if (columns == 1) 2.dp else 14.dp),
            ) {
              if (columns == 1) {
                items(uiState.items, key = { "${it.title}_${it.episode}_${it.releaseDate}" }) { item ->
                  ScheduleRow(
                    item = item,
                    onClick = {
                      val targetUrl = item.url
                      if (!targetUrl.isNullOrBlank()) onOpenDetailUrl(targetUrl)
                    },
                    onProducerClick = { producer -> viewModel.applyProducerFilter(producer) },
                  )
                }
              } else {
                items(rows) { rowItems ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                  ) {
                    rowItems.forEach { item ->
                      ScheduleRow(
                        item = item,
                        onClick = {
                          val targetUrl = item.url
                          if (!targetUrl.isNullOrBlank()) onOpenDetailUrl(targetUrl)
                        },
                        onProducerClick = { producer -> viewModel.applyProducerFilter(producer) },
                        modifier = Modifier.weight(1f),
                      )
                    }
                    repeat(columns - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ScheduleRow(
  item: ScheduleItem,
  onClick: () -> Unit,
  onProducerClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val canOpen = item.isReleased && !item.url.isNullOrBlank()
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .then(if (canOpen) Modifier.clickable(onClick = onClick) else Modifier)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      NetworkPosterImage(
        imageUrl = item.bestImage,
        contentDescription = item.title,
        modifier =
          Modifier.width(74.dp)
            .aspectRatio(0.72f)
            .clip(MaterialTheme.shapes.small),
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        val statusLabel = if (item.isReleased) "Rilis" else "Segera"
        val topMeta =
          listOfNotNull(
            statusLabel,
            item.episode.takeIf { it.isNotBlank() },
            item.releaseDate.takeIf { it.isNotBlank() },
          )
            .joinToString(" · ")
        Text(
          text = topMeta,
          style = MaterialTheme.typography.labelSmall,
          color =
            if (item.isReleased) MaterialTheme.colorScheme.tertiary
            else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Text(
          text = item.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        val bottomMeta =
          listOfNotNull(
            item.producer.takeIf { it.isNotBlank() },
            item.subIndo.takeIf { it.isNotBlank() }?.let { "Sub: $it" },
          )
            .joinToString(" · ")
        if (bottomMeta.isNotBlank()) {
          Text(
            text = bottomMeta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier =
              if (item.producer.isNotBlank()) {
                Modifier.clickable { onProducerClick(item.producer) }
              } else Modifier,
          )
        }
      }
    }
    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
  }
}

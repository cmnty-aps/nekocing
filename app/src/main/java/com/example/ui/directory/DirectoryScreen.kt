package com.example.ui.directory

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.SeriesPosterCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectoryScreen(
  onOpenSeries: (slug: String?, url: String?) -> Unit,
  onOpenDetail: (slug: String?, url: String?) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: DirectoryViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val keyboard = LocalSoftwareKeyboardController.current

  Column(
    modifier = modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Minimal Segmented Pill Switch
    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        listOf(
          DirectoryType.HENTAI to "Hentai A-Z",
          DirectoryType.JAV to "JAV A-Z",
        )
          .forEach { (type, label) ->
            val selected = uiState.type == type
            Surface(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .clip(MaterialTheme.shapes.medium)
                  .clickable { viewModel.selectType(type) }
                  .testTag(if (type == DirectoryType.HENTAI) "dir_tab_hentai" else "dir_tab_jav"),
              shape = MaterialTheme.shapes.medium,
              color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                  text = label,
                  style =
                    MaterialTheme.typography.labelLarge.copy(
                      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                  color =
                    if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
      }
    }

    OutlinedTextField(
      value = uiState.query,
      onValueChange = viewModel::onQueryChange,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("dir_search_input"),
      placeholder = {
        Text(
          if (uiState.type == DirectoryType.HENTAI) "Filter judul atau nama Jepang..."
          else "Filter judul atau kode JAV..."
        )
      },
      leadingIcon = {
        Icon(
          Icons.Outlined.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      trailingIcon = {
        if (uiState.query.isNotEmpty()) {
          IconButton(
            onClick = {
              viewModel.onQueryChange("")
              viewModel.submitFilter()
            }
          ) {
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
            viewModel.submitFilter()
          }
        ),
    )

    // Minimal A-Z Letter Strip
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      items(uiState.letters) { letter ->
        val selected = uiState.selectedLetter.equals(letter, ignoreCase = true)
        Surface(
          shape = RoundedCornerShape(8.dp),
          color =
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surface,
          modifier =
            Modifier.clip(RoundedCornerShape(8.dp))
              .clickable { viewModel.selectLetter(letter) }
              .testTag("letter_chip_$letter"),
        ) {
          Text(
            text = letter,
            style =
              MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
              ),
            color =
              if (selected) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text =
          if (uiState.selectedLetter.isNotBlank()) "Indeks ${uiState.selectedLetter}"
          else "Semua Indeks",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "${uiState.items.size} judul",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    when {
      uiState.isLoading && uiState.items.isEmpty() -> LoadingStateView("Memuat direktori...")
      uiState.errorMessage != null && uiState.items.isEmpty() ->
        ErrorStateView(
          message = uiState.errorMessage ?: "Gagal memuat direktori.",
          onRetry = viewModel::loadDirectory,
        )
      uiState.items.isEmpty() ->
        EmptyStateView(
          title = "Direktori kosong",
          subtitle = "Tidak ada judul pada indeks atau filter ini.",
        )
      else -> {
        PullToRefreshBox(
          isRefreshing = uiState.isLoading,
          onRefresh = viewModel::loadDirectory,
          modifier = Modifier.fillMaxSize(),
        ) {
          BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val minCell = if (maxWidth >= 600.dp) 144.dp else 110.dp
            LazyVerticalGrid(
              columns = GridCells.Adaptive(minSize = minCell),
              modifier = Modifier.fillMaxSize().testTag("directory_grid"),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(uiState.items, key = { "${it.slug}_${it.title}" }) { item ->
                SeriesPosterCard(
                  item = item,
                  onClick = {
                    if (uiState.type == DirectoryType.HENTAI) {
                      onOpenSeries(item.slug, item.url)
                    } else {
                      onOpenDetail(item.slug, item.url)
                    }
                  },
                )
              }
            }
          }
        }
      }
    }
  }
}

package com.example.ui.explore

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.model.CategoryInfo
import com.example.ui.components.EmptyStateView
import com.example.ui.components.EpisodeFeedCard
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.PaginationBar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
  initialCategory: String? = null,
  initialGenre: String? = null,
  onOpenDetail: (slug: String?, url: String?) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: ExploreViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
  val keyboardController = LocalSoftwareKeyboardController.current
  var showGenreSheet by remember { mutableStateOf(false) }

  LaunchedEffect(initialCategory) {
    if (!initialCategory.isNullOrBlank()) {
      viewModel.selectCategory(initialCategory)
    }
  }
  LaunchedEffect(initialGenre) {
    if (!initialGenre.isNullOrBlank()) {
      viewModel.selectGenre(initialGenre)
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    // Minimal Search Bar + Genre trigger
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = uiState.searchInput,
        onValueChange = viewModel::onSearchInputChange,
        modifier = Modifier.weight(1f).testTag("explore_search_input"),
        placeholder = { Text("Cari judul, parodi, produser...", maxLines = 1) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "Cari",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        trailingIcon = {
          if (uiState.searchInput.isNotEmpty()) {
            IconButton(
              onClick = {
                viewModel.onSearchInputChange("")
                viewModel.loadLatest(1)
              }
            ) {
              Icon(imageVector = Icons.Outlined.Clear, contentDescription = "Hapus")
            }
          }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions =
          KeyboardActions(
            onSearch = {
              keyboardController?.hide()
              viewModel.submitSearch()
            }
          ),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.outline,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
          ),
      )

      Surface(
        onClick = {
          viewModel.loadGenres()
          showGenreSheet = true
        },
        shape = MaterialTheme.shapes.large,
        color =
          if (uiState.activeMode == ExploreMode.GENRE) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(52.dp).testTag("explore_genre_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Outlined.Tune,
            contentDescription = "Pilih Genre",
            tint =
              if (uiState.activeMode == ExploreMode.GENRE) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Minimal recent search pills
    if (recentSearches.isNotEmpty() && uiState.searchInput.isBlank()) {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items(recentSearches) { query ->
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { viewModel.submitSearch(query) },
          ) {
            Text(
              text = query,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
        item {
          TextButton(onClick = viewModel::clearRecentSearches) {
            Text(
              text = "Hapus",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Minimal pill tabs for Categories
    val categoryItems =
      remember(uiState.categories) {
        val base = listOf(CategoryInfo(slug = "latest", name = "Terbaru"))
        val dynamic =
          uiState.categories.ifEmpty {
            listOf(
              CategoryInfo(slug = "hentai", name = "Hentai"),
              CategoryInfo(slug = "2d-animation", name = "2D Animation"),
              CategoryInfo(slug = "3d-hentai", name = "3D Hentai"),
              CategoryInfo(slug = "jav", name = "JAV"),
              CategoryInfo(slug = "jav-cosplay", name = "JAV Cosplay"),
              CategoryInfo(slug = "info", name = "Info"),
            )
          }
        base + dynamic
      }

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(categoryItems, key = { it.slug }) { cat ->
        val selected =
          (uiState.activeMode == ExploreMode.LATEST && cat.slug == "latest") ||
            (uiState.activeMode == ExploreMode.CATEGORY && uiState.activeCategorySlug == cat.slug)
        Surface(
          shape = RoundedCornerShape(50),
          color =
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
          modifier =
            Modifier.clip(RoundedCornerShape(50))
              .clickable { viewModel.selectCategory(cat.slug) }
              .testTag("category_chip_${cat.slug}"),
        ) {
          Text(
            text = cat.name,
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

    val statusText =
      when (uiState.activeMode) {
        ExploreMode.LATEST -> "Terbaru"
        ExploreMode.SEARCH -> "Hasil: \"${uiState.activeSearchQuery}\""
        ExploreMode.CATEGORY ->
          categoryItems.firstOrNull { it.slug == uiState.activeCategorySlug }?.name
            ?: uiState.activeCategorySlug
        ExploreMode.GENRE -> "Genre: ${uiState.activeGenreName ?: uiState.activeGenreSlug}"
      }
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = statusText,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      uiState.feed?.let { feed ->
        Text(
          text = "Hal ${feed.page}/${feed.totalPages.coerceAtLeast(1)}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    when {
      uiState.isLoadingFeed && uiState.feed == null -> LoadingStateView("Memuat rilis...")
      uiState.errorMessage != null && uiState.feed == null ->
        ErrorStateView(
          message = uiState.errorMessage ?: "Gagal memuat data.",
          onRetry = viewModel::retry,
        )
      uiState.feed == null || uiState.feed!!.results.isEmpty() ->
        EmptyStateView(
          title = "Tidak ada hasil",
          subtitle = "Coba kata kunci atau kategori yang berbeda.",
        )
      else -> {
        val feed = uiState.feed!!
        PullToRefreshBox(
          isRefreshing = uiState.isLoadingFeed,
          onRefresh = viewModel::retry,
          modifier = Modifier.fillMaxSize(),
        ) {
          BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columns =
              when {
                maxWidth >= 900.dp -> 3
                maxWidth >= 600.dp -> 2
                else -> 1
              }
            val rows = if (columns > 1) feed.results.chunked(columns) else emptyList()

            LazyColumn(
              modifier = Modifier.fillMaxSize().testTag("explore_results_list"),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
              verticalArrangement = Arrangement.spacedBy(if (columns == 1) 4.dp else 16.dp),
            ) {
              if (columns == 1) {
                items(feed.results, key = { "${it.slug}_${it.title}" }) { post ->
                  EpisodeFeedCard(
                    item = post,
                    onClick = { onOpenDetail(post.slug, post.url) },
                    compactGridStyle = false,
                  )
                }
              } else {
                items(rows) { rowItems ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                  ) {
                    rowItems.forEach { post ->
                      EpisodeFeedCard(
                        item = post,
                        onClick = { onOpenDetail(post.slug, post.url) },
                        compactGridStyle = true,
                        modifier = Modifier.weight(1f),
                      )
                    }
                    repeat(columns - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                  }
                }
              }
              item {
                PaginationBar(
                  currentPage = feed.page,
                  totalPages = feed.totalPages,
                  hasPrev = feed.hasPrev,
                  hasNext = feed.hasNext,
                  onPrev = viewModel::prevPage,
                  onNext = viewModel::nextPage,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showGenreSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var genreFilter by remember { mutableStateOf("") }
    ModalBottomSheet(
      onDismissRequest = { showGenreSheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text("Pilih Genre", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
          value = genreFilter,
          onValueChange = { genreFilter = it },
          placeholder = { Text("Filter genre...") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.outline,
              unfocusedBorderColor = Color.Transparent,
              focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        )
        if (uiState.isLoadingGenres) {
          Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
            LoadingStateView("Memuat daftar genre...")
          }
        } else {
          val filtered =
            remember(uiState.allGenres, genreFilter) {
              if (genreFilter.isBlank()) uiState.allGenres
              else uiState.allGenres.filter {
                it.name.contains(genreFilter, ignoreCase = true) ||
                  it.slug.contains(genreFilter, ignoreCase = true)
              }
            }
          LazyColumn(
            modifier = Modifier.fillMaxWidth().height(360.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
          ) {
            item {
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                filtered.forEach { genre ->
                  val active = uiState.activeGenreSlug == genre.slug
                  Surface(
                    shape = RoundedCornerShape(50),
                    color =
                      if (active) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.surfaceVariant,
                    modifier =
                      Modifier.clip(RoundedCornerShape(50)).clickable {
                        showGenreSheet = false
                        viewModel.selectGenre(genre.slug, genre.name)
                      },
                  ) {
                    Text(
                      text = genre.name,
                      style = MaterialTheme.typography.labelLarge,
                      color =
                        if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    )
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

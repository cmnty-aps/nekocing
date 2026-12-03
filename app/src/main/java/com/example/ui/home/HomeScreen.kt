package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.HomeData
import com.example.data.model.PostItem
import com.example.data.model.SeriesGridItem
import com.example.data.model.SimpleMediaItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.EpisodeFeedCard
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.NetworkPosterImage
import com.example.ui.components.PaginationBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeriesPosterCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  onOpenSeries: (slug: String?, url: String?) -> Unit,
  onOpenEpisode: (slug: String?, url: String?) -> Unit,
  onOpenDetail: (slug: String?, url: String?) -> Unit,
  onNavigateToCategory: (String) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: HomeViewModel = viewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  when (val ui = state) {
    is HomeUiState.Loading -> LoadingStateView("Memuat katalog...", modifier)
    is HomeUiState.Error ->
      ErrorStateView(
        message = ui.message,
        onRetry = { viewModel.loadHome(1) },
        modifier = modifier,
      )
    is HomeUiState.Success ->
      PullToRefreshBox(
        isRefreshing = ui.isPaging,
        onRefresh = { viewModel.loadHome(1) },
        modifier = modifier.fillMaxSize(),
      ) {
        HomeContent(
          data = ui.data,
          isPaging = ui.isPaging,
          onOpenSeries = onOpenSeries,
          onOpenEpisode = onOpenEpisode,
          onOpenDetail = onOpenDetail,
          onNavigateToCategory = onNavigateToCategory,
          onPrevPage = { viewModel.prevPage() },
          onNextPage = { viewModel.nextPage() },
        )
      }
  }
}

@Composable
private fun HomeContent(
  data: HomeData,
  isPaging: Boolean,
  onOpenSeries: (String?, String?) -> Unit,
  onOpenEpisode: (String?, String?) -> Unit,
  onOpenDetail: (String?, String?) -> Unit,
  onNavigateToCategory: (String) -> Unit,
  onPrevPage: () -> Unit,
  onNextPage: () -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val columns =
      when {
        maxWidth >= 900.dp -> 3
        maxWidth >= 600.dp -> 2
        else -> 1
      }
    val posterWidth = if (maxWidth >= 600.dp) 152.dp else 128.dp
    val heroHeight = if (maxWidth >= 600.dp) 260.dp else 210.dp
    val latest = data.latestEpisodes
    val episodeRows =
      if (latest != null && columns > 1) latest.results.chunked(columns) else emptyList()

    LazyColumn(
      modifier = Modifier.fillMaxSize().testTag("home_feed_list"),
      contentPadding = PaddingValues(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      if (isPaging) {
        item {
          LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth().height(2.dp),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = Color.Transparent,
          )
        }
      }

      if (data.recommended.isNotEmpty()) {
        item {
          EditorialHeroPager(
            items = data.recommended.take(8),
            heroHeightDp = heroHeight.value,
            onOpenItem = { item -> onOpenSeries(item.slug, item.url) },
          )
        }
      }

      if (data.newHentai.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeader(
              title = "Hentai Terbaru",
              actionLabel = "Semua",
              onActionClick = { onNavigateToCategory("hentai") },
            )
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(data.newHentai, key = { it.slug.ifBlank { it.title } }) { item ->
                SeriesPosterCard(
                  item = item,
                  onClick = { onOpenSeries(item.slug, item.url) },
                  modifier = Modifier.width(posterWidth),
                )
              }
            }
          }
        }
      }

      if (data.latestJav.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeader(
              title = "JAV Terbaru",
              actionLabel = "Semua",
              onActionClick = { onNavigateToCategory("jav") },
            )
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(data.latestJav, key = { it.slug.ifBlank { it.title } }) { jav ->
                MinimalJavCard(
                  item = jav,
                  onClick = { onOpenDetail(jav.slug, jav.url) },
                )
              }
            }
          }
        }
      }

      if (data.announcements.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader(
              title = "Info Terkini",
              actionLabel = "Semua",
              onActionClick = { onNavigateToCategory("info") },
            )
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(data.announcements, key = { it.slug.ifBlank { it.title } }) { info ->
                MinimalAnnouncementRow(
                  item = info,
                  onClick = { onOpenDetail(info.slug, info.url) },
                )
              }
            }
          }
        }
      }

      item {
        SectionHeader(
          title = "Episode Terbaru",
          subtitle =
            if (latest != null) "Halaman ${latest.page} dari ${latest.totalPages.coerceAtLeast(1)}"
            else null,
        )
      }

      if (latest == null || latest.results.isEmpty()) {
        item {
          EmptyStateView(
            title = "Belum ada episode",
            subtitle = "Tarik ke bawah untuk menyegarkan rilis terbaru.",
          )
        }
      } else {
        if (columns == 1) {
          items(latest.results, key = { "${it.slug}_${it.title}" }) { ep ->
            EpisodeFeedCard(
              item = ep,
              onClick = { onOpenEpisode(ep.slug, ep.url) },
              compactGridStyle = false,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        } else {
          items(episodeRows) { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              rowItems.forEach { ep ->
                EpisodeFeedCard(
                  item = ep,
                  onClick = { onOpenEpisode(ep.slug, ep.url) },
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
            currentPage = latest.page,
            totalPages = latest.totalPages,
            hasPrev = latest.hasPrev,
            hasNext = latest.hasNext,
            onPrev = onPrevPage,
            onNext = onNextPage,
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun EditorialHeroPager(
  items: List<SeriesGridItem>,
  heroHeightDp: Float,
  onOpenItem: (SeriesGridItem) -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { items.size })

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    HorizontalPager(
      state = pagerState,
      contentPadding = PaddingValues(horizontal = 16.dp),
      pageSpacing = 12.dp,
      modifier = Modifier.fillMaxWidth(),
    ) { page ->
      val item = items[page]
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(heroHeightDp.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable { onOpenItem(item) }
            .testTag("hero_recommended_$page")
      ) {
        NetworkPosterImage(
          imageUrl = item.bestImage,
          contentDescription = item.title,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  0f to Color.Transparent,
                  0.35f to Color(0x5509090B),
                  1f to Color(0xF009090B),
                )
              )
        )

        Row(
          modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(16.dp),
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            val eyebrow =
              listOfNotNull(
                "Pilihan",
                item.metadata?.type?.takeIf { it.isNotBlank() },
                item.metadata?.score?.takeIf { it.isNotBlank() && it != "N/A" }?.let { "★ $it" },
              )
                .joinToString(" · ")
            Text(
              text = eyebrow,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.72f),
              maxLines = 1,
            )
            Text(
              text = item.title,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Button(
            onClick = { onOpenItem(item) },
            modifier = Modifier.minimumInteractiveComponentSize(),
            shape = MaterialTheme.shapes.medium,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Lihat", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    if (items.size > 1) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        repeat(items.size) { index ->
          val active = pagerState.currentPage == index
          Box(
            modifier =
              Modifier.padding(horizontal = 3.dp)
                .height(4.dp)
                .width(if (active) 16.dp else 4.dp)
                .clip(CircleShape)
                .background(
                  if (active) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline
                )
          )
        }
      }
    }
  }
}

@Composable
private fun MinimalJavCard(
  item: SimpleMediaItem,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier.width(176.dp)
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("jav_card_${item.slug}"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    NetworkPosterImage(
      imageUrl = item.bestImage,
      contentDescription = item.title,
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(16f / 10f)
          .clip(MaterialTheme.shapes.medium),
    )
    Text(
      text = item.title,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
      color = MaterialTheme.colorScheme.onBackground,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun MinimalAnnouncementRow(
  item: PostItem,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier.width(248.dp)
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("announcement_card_${item.slug}"),
    color = MaterialTheme.colorScheme.surface,
    shape = MaterialTheme.shapes.medium,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = item.date.ifBlank { "Info" },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = item.title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
      if (item.excerpt.isNotBlank()) {
        Text(
          text = item.excerpt,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

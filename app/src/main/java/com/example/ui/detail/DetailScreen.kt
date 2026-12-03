package com.example.ui.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.DetailData
import com.example.data.model.EpisodeSummary
import com.example.data.model.RelatedEpisodeItem
import com.example.ui.components.BadgePill
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.NetworkPosterImage
import com.example.ui.components.SeriesPosterCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
  slug: String?,
  url: String?,
  hint: String,
  onBack: () -> Unit,
  onNavigateToDetail: (slug: String?, url: String?, hint: String) -> Unit,
  onNavigateToGenre: (genreSlug: String) -> Unit,
  viewModel: DetailViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(slug, url, hint) {
    viewModel.load(
      slug = slug?.takeIf { it.isNotBlank() },
      url = url?.takeIf { it.isNotBlank() },
      hint = hint,
    )
  }

  val titleText =
    when (val s = uiState) {
      is DetailUiState.Success ->
        if (s.detail.isSeries) s.detail.title.ifBlank { "Seri" }
        else s.detail.series?.title?.takeIf { it.isNotBlank() } ?: "Tonton"
      else -> if (hint == "random") "Judul Acak" else ""
    }

  Scaffold(
    topBar = {
      Column {
        TopAppBar(
          title = {
            Text(
              text = titleText,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          navigationIcon = {
            IconButton(
              onClick = onBack,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("detail_back_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
          },
          actions = {
            if (hint == "random") {
              IconButton(
                onClick = viewModel::loadRandomAgain,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("random_reroll_button"),
              ) {
                Icon(Icons.Outlined.Casino, contentDescription = "Acak Lagi")
              }
            }
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.onBackground,
            ),
        )
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
      }
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    when (val state = uiState) {
      is DetailUiState.Loading ->
        LoadingStateView(
          message =
            if (hint == "random") "Memilih judul acak..."
            else "Mengambil detail & stream...",
          modifier = Modifier.padding(innerPadding),
        )
      is DetailUiState.Error ->
        ErrorStateView(
          message = state.message,
          onRetry = viewModel::retry,
          modifier = Modifier.padding(innerPadding),
        )
      is DetailUiState.Success -> {
        if (state.detail.isSeries) {
          SeriesDetailContent(
            detail = state.detail,
            onOpenEpisode = { epSlug, epUrl -> onNavigateToDetail(epSlug, epUrl, "episode") },
            onGenreClick = onNavigateToGenre,
            modifier = Modifier.padding(innerPadding),
          )
        } else {
          EpisodeWatchContent(
            state = state,
            onSelectServer = viewModel::selectServer,
            onRefreshServer = viewModel::refreshCurrentServer,
            onOpenDetail = onNavigateToDetail,
            onGenreClick = onNavigateToGenre,
            modifier = Modifier.padding(innerPadding),
          )
        }
      }
    }
  }
}

@Composable
private fun SeriesDetailContent(
  detail: DetailData,
  onOpenEpisode: (String?, String?) -> Unit,
  onGenreClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 840.dp

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        LazyColumn(
          modifier = Modifier.width(360.dp).fillMaxHeight(),
          contentPadding = PaddingValues(vertical = 20.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          item { SeriesSummaryHeader(detail = detail, compact = false) }
          item { SeriesWatchLatestButton(detail = detail, onOpenEpisode = onOpenEpisode) }
          item {
            InfoAndSynopsisCard(
              synopsis = detail.synopsis,
              fullWidthRows =
                listOfNotNull(
                  detail.japaneseTitle.takeIf { it.isNotBlank() }?.let { "Judul Jepang" to it },
                ),
              gridRows =
                listOfNotNull(
                  detail.producers.takeIf { it.isNotBlank() }?.let { "Produser" to it },
                  detail.duration.takeIf { it.isNotBlank() }?.let { "Durasi" to it },
                  detail.totalEpisodes.takeIf { it.isNotBlank() }?.let { "Episode" to it },
                  detail.aired.takeIf { it.isNotBlank() }?.let { "Tayang" to it },
                ),
              sizes = emptyMap(),
              genres = detail.genres.map { it.name to it.slug },
              onGenreClick = onGenreClick,
            )
          }
        }
        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxHeight().testTag("series_detail_list"),
          contentPadding = PaddingValues(vertical = 20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Daftar Episode", style = MaterialTheme.typography.titleLarge)
              Text(
                text = "${detail.episodes.size} tersedia",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          items(detail.episodes, key = { "${it.slug}_${it.title}" }) { ep ->
            SeriesEpisodeRow(
              episode = ep,
              onClick = { onOpenEpisode(ep.slug, ep.url) },
            )
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("series_detail_list"),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        item { SeriesHeroHeader(detail = detail) }
        item {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            SeriesWatchLatestButton(detail = detail, onOpenEpisode = onOpenEpisode)
          }
        }
        item {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            InfoAndSynopsisCard(
              synopsis = detail.synopsis,
              fullWidthRows =
                listOfNotNull(
                  detail.japaneseTitle.takeIf { it.isNotBlank() }?.let { "Judul Jepang" to it },
                ),
              gridRows =
                listOfNotNull(
                  detail.producers.takeIf { it.isNotBlank() }?.let { "Produser" to it },
                  detail.duration.takeIf { it.isNotBlank() }?.let { "Durasi" to it },
                  detail.totalEpisodes.takeIf { it.isNotBlank() }?.let { "Episode" to it },
                  detail.aired.takeIf { it.isNotBlank() }?.let { "Tayang" to it },
                ),
              sizes = emptyMap(),
              genres = detail.genres.map { it.name to it.slug },
              onGenreClick = onGenreClick,
            )
          }
        }
        item {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Daftar Episode", style = MaterialTheme.typography.titleLarge)
            Text(
              text = "${detail.episodes.size} Episode",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        items(detail.episodes, key = { "${it.slug}_${it.title}" }) { ep ->
          SeriesEpisodeRow(
            episode = ep,
            onClick = { onOpenEpisode(ep.slug, ep.url) },
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SeriesHeroHeader(detail: DetailData) {
  Box(modifier = Modifier.fillMaxWidth().height(248.dp)) {
    NetworkPosterImage(
      imageUrl = detail.bestImage,
      contentDescription = detail.title,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              0f to MaterialTheme.colorScheme.background.copy(alpha = 0.25f),
              0.55f to MaterialTheme.colorScheme.background.copy(alpha = 0.86f),
              1f to MaterialTheme.colorScheme.background,
            )
          )
    )
    Box(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
      SeriesSummaryHeader(detail = detail, compact = true)
    }
  }
}

@Composable
private fun SeriesSummaryHeader(detail: DetailData, compact: Boolean) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalAlignment = Alignment.Bottom,
  ) {
    NetworkPosterImage(
      imageUrl = detail.bestImage,
      contentDescription = detail.title,
      modifier =
        Modifier.width(if (compact) 98.dp else 118.dp)
          .aspectRatio(0.70f)
          .clip(MaterialTheme.shapes.medium),
    )
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      val eyebrow =
        listOfNotNull(
          detail.status.takeIf { it.isNotBlank() },
          detail.seriesType.takeIf { it.isNotBlank() },
          detail.score.takeIf { it.isNotBlank() }?.let { "★ $it" },
        )
          .joinToString(" · ")
      if (eyebrow.isNotBlank()) {
        Text(
          text = eyebrow,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
      Text(
        text = detail.title,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
      if (detail.japaneseTitle.isNotBlank()) {
        Text(
          text = detail.japaneseTitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (detail.views.isNotBlank()) {
        Text(
          text = "${detail.views} tayangan",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun SeriesWatchLatestButton(
  detail: DetailData,
  onOpenEpisode: (String?, String?) -> Unit,
) {
  val latest = detail.latestEpisode
  if (latest != null && (!latest.slug.isNullOrBlank() || !latest.url.isNullOrBlank())) {
    Button(
      onClick = { onOpenEpisode(latest.slug, latest.url) },
      modifier =
        Modifier.fillMaxWidth()
          .minimumInteractiveComponentSize()
          .testTag("series_watch_latest_button"),
      shape = MaterialTheme.shapes.medium,
      colors =
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
      contentPadding = PaddingValues(vertical = 13.dp),
    ) {
      Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "Tonton ${latest.label?.ifBlank { "Episode Terbaru" } ?: "Episode Terbaru"}",
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

/**
 * Clean elevated editorial card combining Synopsis, 2-column Metadata specs, Sizes, and Genre pills.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InfoAndSynopsisCard(
  synopsis: String,
  fullWidthRows: List<Pair<String, String>>,
  gridRows: List<Pair<String, String>>,
  sizes: Map<String, String>,
  genres: List<Pair<String, String>>,
  onGenreClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val hasContent =
    synopsis.isNotBlank() ||
      fullWidthRows.isNotEmpty() ||
      gridRows.isNotEmpty() ||
      sizes.isNotEmpty() ||
      genres.isNotEmpty()
  if (!hasContent) return

  var expandSynopsis by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier.fillMaxWidth().testTag("info_synopsis_card"),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (synopsis.isNotBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Sinopsis",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = synopsis,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (expandSynopsis) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
          )
          if (synopsis.length > 140) {
            TextButton(
              onClick = { expandSynopsis = !expandSynopsis },
              contentPadding = PaddingValues(0.dp),
            ) {
              Text(
                text = if (expandSynopsis) "Sembunyikan" else "Selengkapnya",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }

      if (synopsis.isNotBlank() && (fullWidthRows.isNotEmpty() || gridRows.isNotEmpty())) {
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
      }

      if (fullWidthRows.isNotEmpty() || gridRows.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          fullWidthRows.forEach { (label, value) ->
            MetadataCell(label = label, value = value, modifier = Modifier.fillMaxWidth())
          }
          gridRows.chunked(2).forEach { pair ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              pair.forEach { (label, value) ->
                MetadataCell(label = label, value = value, modifier = Modifier.weight(1f))
              }
              if (pair.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }

      if (sizes.isNotEmpty() || genres.isNotEmpty()) {
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          if (sizes.isNotEmpty()) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              sizes.forEach { (quality, size) ->
                BadgePill(
                  text = "$quality · $size",
                  containerColor = MaterialTheme.colorScheme.surfaceVariant,
                  contentColor = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
          if (genres.isNotEmpty()) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              genres.forEach { (name, slug) ->
                Surface(
                  shape = RoundedCornerShape(50),
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onGenreClick(slug) },
                ) {
                  Text(
                    text = name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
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

@Composable
private fun MetadataCell(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun SeriesEpisodeRow(
  episode: EpisodeSummary,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("series_ep_${episode.slug}")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = episode.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        val sub =
          listOfNotNull(
            episode.badge.takeIf { it.isNotBlank() },
            episode.date.takeIf { it.isNotBlank() },
          )
            .joinToString(" · ")
        if (sub.isNotBlank()) {
          Text(
            text = sub,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
  }
}

/**
 * Clean Watch Page: Pinned 16:9 Native ExoPlayer outside LazyColumn so scrolling never disposes
 * or re-buffers the video, paired with unified Info/Synopsis and Download cards.
 */
@Composable
private fun EpisodeWatchContent(
  state: DetailUiState.Success,
  onSelectServer: (Int) -> Unit,
  onRefreshServer: () -> Unit,
  onOpenDetail: (String?, String?, String) -> Unit,
  onGenreClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val detail = state.detail
  val context = LocalContext.current

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 840.dp

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        Column(modifier = Modifier.weight(1.35f).fillMaxHeight()) {
          Spacer(modifier = Modifier.height(12.dp))
          EpisodeMediaBlock(state = state, onRefreshServer = onRefreshServer)
          LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            item { EpisodeTitleAndMeta(detail = detail) }
            if (detail.streams.isNotEmpty()) {
              item {
                ServerStrip(
                  state = state,
                  onSelectServer = onSelectServer,
                  onRefreshServer = onRefreshServer,
                )
              }
            }
            item { EpisodePrevNextRow(detail = detail, onOpenDetail = onOpenDetail) }
            item {
              EpisodeInfoAndSynopsisCard(detail = detail, onGenreClick = onGenreClick)
            }
          }
        }

        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxHeight().testTag("episode_detail_list"),
          contentPadding = PaddingValues(vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          item { ParentSeriesBlock(detail = detail, onOpenDetail = onOpenDetail) }
          if (detail.downloads.isNotEmpty()) {
            item {
              DownloadsCard(
                detail = detail,
                onOpenUrl = { url ->
                  runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                },
              )
            }
          }
          if (detail.relatedEpisodes.isNotEmpty()) {
            item { RelatedEpisodesRail(detail = detail, onOpenDetail = onOpenDetail, padded = false) }
          }
          if (detail.relatedHentai.isNotEmpty()) {
            item { RelatedSeriesRail(detail = detail, onOpenDetail = onOpenDetail, padded = false) }
          }
        }
      }
    } else {
      Column(modifier = Modifier.fillMaxSize()) {
        EpisodeMediaBlock(state = state, onRefreshServer = onRefreshServer)

        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth().testTag("episode_detail_list"),
          contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            Column(
              modifier = Modifier.padding(horizontal = 16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              EpisodeTitleAndMeta(detail = detail)
              if (detail.streams.isNotEmpty()) {
                ServerStrip(
                  state = state,
                  onSelectServer = onSelectServer,
                  onRefreshServer = onRefreshServer,
                )
              }
              EpisodePrevNextRow(detail = detail, onOpenDetail = onOpenDetail)
            }
          }

          item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
              ParentSeriesBlock(detail = detail, onOpenDetail = onOpenDetail)
            }
          }

          item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
              EpisodeInfoAndSynopsisCard(detail = detail, onGenreClick = onGenreClick)
            }
          }

          if (detail.downloads.isNotEmpty()) {
            item {
              Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                DownloadsCard(
                  detail = detail,
                  onOpenUrl = { url ->
                    runCatching {
                      context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                  },
                )
              }
            }
          }

          if (detail.relatedEpisodes.isNotEmpty()) {
            item { RelatedEpisodesRail(detail = detail, onOpenDetail = onOpenDetail, padded = true) }
          }

          if (detail.relatedHentai.isNotEmpty()) {
            item { RelatedSeriesRail(detail = detail, onOpenDetail = onOpenDetail, padded = true) }
          }
        }
      }
    }
  }
}

@Composable
private fun EpisodeInfoAndSynopsisCard(
  detail: DetailData,
  onGenreClick: (String) -> Unit,
) {
  val fullRows =
    listOfNotNull(
      detail.originalTitle.takeIf { it.isNotBlank() }?.let { "Judul Asli" to it },
      detail.note.takeIf { it.isNotBlank() }?.let { "Catatan" to it },
    )
  val gridRows =
    listOfNotNull(
      detail.parody.takeIf { it.isNotBlank() }?.let { "Parodi" to it },
      detail.actress.takeIf { it.isNotBlank() }?.let { "Aktris" to it },
      detail.nuclearCode.takeIf { it.isNotBlank() }?.let { "Kode" to it },
      detail.producers.takeIf { it.isNotBlank() }?.let { "Produser" to it },
      detail.duration.takeIf { it.isNotBlank() }?.let { "Durasi" to it },
    )
  InfoAndSynopsisCard(
    synopsis = detail.synopsis,
    fullWidthRows = fullRows,
    gridRows = gridRows,
    sizes = detail.sizes,
    genres = detail.genres.map { it.name to it.slug },
    onGenreClick = onGenreClick,
  )
}

@Composable
private fun EpisodeMediaBlock(
  state: DetailUiState.Success,
  onRefreshServer: () -> Unit,
) {
  val detail = state.detail
  if (detail.streams.isNotEmpty() || !state.activeStreamUrl.isNullOrBlank()) {
    NativeVideoPlayer(
      streamUrl = state.activeStreamUrl,
      isHls = state.activeIsHls,
      posterUrl = detail.bestImage,
      isExtracting = state.isRefreshingStream,
      errorText = state.streamMessage,
      onRequestFreshExtract = onRefreshServer,
    )
  } else if (detail.bestImage.isNotBlank()) {
    NetworkPosterImage(
      imageUrl = detail.bestImage,
      contentDescription = detail.title,
      modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
    )
  }
}

@Composable
private fun ServerStrip(
  state: DetailUiState.Success,
  onSelectServer: (Int) -> Unit,
  onRefreshServer: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    LazyRow(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      itemsIndexed(state.detail.streams) { index, stream ->
        val selected = index == state.selectedServerIndex
        val label = buildString {
          append(stream.server.ifBlank { "Server ${index + 1}" })
          if (stream.host.isNotBlank()) append(" · ${stream.host}")
        }
        Surface(
          shape = RoundedCornerShape(50),
          color =
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
          modifier =
            Modifier.clip(RoundedCornerShape(50))
              .clickable { onSelectServer(index) }
              .testTag("server_chip_$index"),
        ) {
          Text(
            text = label,
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
              ),
            color =
              if (selected) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
          )
        }
      }
    }

    IconButton(
      onClick = onRefreshServer,
      enabled = !state.isRefreshingStream,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("refresh_stream_button"),
    ) {
      Icon(
        imageVector = Icons.Outlined.Refresh,
        contentDescription = "Muat Ulang Stream",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
private fun EpisodeTitleAndMeta(detail: DetailData) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = detail.title,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
      color = MaterialTheme.colorScheme.onBackground,
    )
    val subLine =
      listOfNotNull(
        detail.views.takeIf { it.isNotBlank() }?.let { "$it tayangan" },
        detail.duration.takeIf { it.isNotBlank() },
        detail.date.takeIf { it.isNotBlank() },
      )
        .joinToString(" · ")
    if (subLine.isNotBlank()) {
      Text(
        text = subLine,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun EpisodePrevNextRow(
  detail: DetailData,
  onOpenDetail: (String?, String?, String) -> Unit,
) {
  val nav = detail.navigation ?: return
  val hasPrev = !nav.prev?.slug.isNullOrBlank() || !nav.prev?.url.isNullOrBlank()
  val hasNext = !nav.next?.slug.isNullOrBlank() || !nav.next?.url.isNullOrBlank()
  if (!hasPrev && !hasNext) return

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedButton(
      onClick = { onOpenDetail(nav.prev?.slug, nav.prev?.url, "episode") },
      enabled = hasPrev,
      shape = MaterialTheme.shapes.medium,
      modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
      contentPadding = PaddingValues(vertical = 10.dp),
    ) {
      Icon(
        Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text("Sebelumnya", style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
    Button(
      onClick = { onOpenDetail(nav.next?.slug, nav.next?.url, "episode") },
      enabled = hasNext,
      shape = MaterialTheme.shapes.medium,
      modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
      contentPadding = PaddingValues(vertical = 10.dp),
    ) {
      Text("Selanjutnya", style = MaterialTheme.typography.labelLarge, maxLines = 1)
      Spacer(modifier = Modifier.width(6.dp))
      Icon(
        Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
      )
    }
  }
}

@Composable
private fun ParentSeriesBlock(
  detail: DetailData,
  onOpenDetail: (String?, String?, String) -> Unit,
) {
  val parentSeries = detail.series ?: return
  val title = parentSeries.title?.takeIf { it.isNotBlank() } ?: return

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable { onOpenDetail(parentSeries.slug, parentSeries.url, "series") },
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "Seri Induk",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = "Buka Seri",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

/**
 * Unified Download Card with clean quality rows and mirror chips.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DownloadsCard(
  detail: DetailData,
  onOpenUrl: (String) -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("downloads_card"),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Unduhan",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${detail.downloads.size} pilihan",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      detail.downloads.forEachIndexed { idx, group ->
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = group.quality.ifBlank { group.name },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            group.links.forEach { link ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onOpenUrl(link.url) },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(15.dp),
                  )
                  Text(
                    text = link.host.ifBlank { "Unduh" },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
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

@Composable
private fun RelatedEpisodesRail(
  detail: DetailData,
  onOpenDetail: (String?, String?, String) -> Unit,
  padded: Boolean,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Episode Terkait",
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
      modifier = if (padded) Modifier.padding(horizontal = 16.dp) else Modifier,
    )
    LazyRow(
      contentPadding = PaddingValues(horizontal = if (padded) 16.dp else 0.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(detail.relatedEpisodes, key = { "${it.slug}_${it.title}" }) { rel ->
        RelatedEpisodeCard(
          item = rel,
          onClick = { onOpenDetail(rel.slug, rel.url, "episode") },
        )
      }
    }
  }
}

@Composable
private fun RelatedSeriesRail(
  detail: DetailData,
  onOpenDetail: (String?, String?, String) -> Unit,
  padded: Boolean,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Rekomendasi Terkait",
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
      modifier = if (padded) Modifier.padding(horizontal = 16.dp) else Modifier,
    )
    LazyRow(
      contentPadding = PaddingValues(horizontal = if (padded) 16.dp else 0.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(detail.relatedHentai, key = { "${it.slug}_${it.title}" }) { item ->
        SeriesPosterCard(
          item = item,
          onClick = { onOpenDetail(item.slug, item.url, "series") },
          modifier = Modifier.width(124.dp),
        )
      }
    }
  }
}

@Composable
private fun RelatedEpisodeCard(
  item: RelatedEpisodeItem,
  onClick: () -> Unit,
) {
  Column(
    modifier = Modifier.width(160.dp).clip(MaterialTheme.shapes.medium).clickable(onClick = onClick),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    NetworkPosterImage(
      imageUrl = item.image,
      contentDescription = item.title,
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(16f / 9f)
          .clip(MaterialTheme.shapes.medium),
    )
    Text(
      text = item.title,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
      color = MaterialTheme.colorScheme.onBackground,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

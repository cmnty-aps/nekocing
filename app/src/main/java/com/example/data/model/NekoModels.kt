package com.example.data.model

import com.squareup.moshi.FromJson
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.ToJson

@JsonClass(generateAdapter = true)
data class ApiResponse<T>(
  val status: Int = 200,
  val success: Boolean = false,
  val data: T? = null,
  val message: String? = null,
  val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class HomeData(
  val recommended: List<SeriesGridItem> = emptyList(),
  val newHentai: List<SeriesGridItem> = emptyList(),
  val latestEpisodes: PaginatedPosts? = null,
  val announcements: List<PostItem> = emptyList(),
  val latestJav: List<SimpleMediaItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class SeriesGridItem(
  val id: Long? = null,
  val title: String = "",
  val slug: String = "",
  val url: String = "",
  val image: String = "",
  val cover: String = "",
  val letter: String? = null,
  val tooltipTitle: String? = null,
  val metadata: SeriesTooltipMetadata? = null,
) {
  val bestImage: String
    get() = cover.ifBlank { image }
}

@JsonClass(generateAdapter = true)
data class SeriesTooltipMetadata(
  val japaneseTitle: String? = null,
  val producers: String? = null,
  val type: String? = null,
  val status: String? = null,
  val genres: List<String> = emptyList(),
  val duration: String? = null,
  val score: String? = null,
  val raw: Map<String, String> = emptyMap(),
)

@JsonClass(generateAdapter = true)
data class SimpleMediaItem(
  val title: String = "",
  val slug: String = "",
  val url: String = "",
  val image: String = "",
  val cover: String = "",
) {
  val bestImage: String
    get() = cover.ifBlank { image }
}

@JsonClass(generateAdapter = true)
data class PaginatedPosts(
  val query: String? = null,
  val category: String? = null,
  val genre: String? = null,
  val page: Int = 1,
  val totalPages: Int = 1,
  val hasNext: Boolean = false,
  val hasPrev: Boolean = false,
  val count: Int = 0,
  val results: List<PostItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class PostItem(
  val type: String? = null,
  val title: String = "",
  val slug: String = "",
  val url: String = "",
  val id: Long? = null,
  val image: String = "",
  val cover: String = "",
  val date: String = "",
  val series: SeriesRef? = null,
  val excerpt: String = "",
  val genres: List<String> = emptyList(),
  val metadata: PostMetadata? = null,
) {
  val bestImage: String
    get() = cover.ifBlank { image }
}

@JsonClass(generateAdapter = true)
data class SeriesRef(
  val title: String? = null,
  val url: String? = null,
  val slug: String? = null,
  val image: String? = null,
)

@JsonClass(generateAdapter = true)
data class PostMetadata(
  val originalTitle: String? = null,
  val parody: String? = null,
  val nuclearCode: String? = null,
  val actress: String? = null,
  val producers: String? = null,
  val duration: String? = null,
  val genres: String? = null,
  val size: String? = null,
)

@JsonClass(generateAdapter = true)
data class CategoriesData(
  val total: Int = 0,
  val categories: List<CategoryInfo> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CategoryInfo(
  val slug: String = "",
  val name: String = "",
  val url: String = "",
  val description: String = "",
)

@JsonClass(generateAdapter = true)
data class GenresData(
  val total: Int = 0,
  val count: Int = 0,
  val genres: List<GenreItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class GenreItem(
  val name: String = "",
  val slug: String = "",
  val url: String = "",
  val title: String = "",
)

@JsonClass(generateAdapter = true)
data class DirectoryData(
  val total: Int = 0,
  val count: Int = 0,
  val letters: List<String> = emptyList(),
  val results: List<SeriesGridItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ScheduleData(
  val total: Int = 0,
  val count: Int = 0,
  val schedule: List<ScheduleItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ScheduleItem(
  val title: String = "",
  val episode: String = "",
  val image: String = "",
  val cover: String = "",
  val producer: String = "",
  val releaseDate: String = "",
  val subIndo: String = "",
  val url: String? = null,
  val isReleased: Boolean = false,
) {
  val bestImage: String
    get() = cover.ifBlank { image }
}

@JsonClass(generateAdapter = true)
data class LatestEpisodeRef(
  val label: String? = null,
  val url: String? = null,
  val slug: String? = null,
)

@JsonClass(generateAdapter = true)
data class EpisodeSummary(
  val title: String = "",
  val badge: String = "",
  val slug: String = "",
  val url: String = "",
  val date: String = "",
  val image: String = "",
)

@JsonClass(generateAdapter = true)
data class EpisodeNavigation(
  val prev: EpisodeNavTarget? = null,
  val next: EpisodeNavTarget? = null,
)

@JsonClass(generateAdapter = true)
data class EpisodeNavTarget(
  val title: String? = null,
  val url: String? = null,
  val slug: String? = null,
)

@JsonClass(generateAdapter = true)
data class StreamInfo(
  val server: String = "",
  val targetId: String = "",
  val url: String = "",
  val embedUrl: String = "",
  val m3u8: String? = null,
  val directUrl: String? = null,
  val type: String = "mp4",
  val title: String = "",
  val poster: String = "",
  val host: String = "",
  val solvedTurnstile: Boolean = false,
  val solveTimeMs: Long = 0L,
  val streamUrl: String? = null,
  val hlsProxyUrl: String? = null,
  val playerUrl: String? = null,
  val extractionError: String? = null,
) {
  val playableUrl: String?
    get() =
      when {
        type.equals("m3u8", ignoreCase = true) && !hlsProxyUrl.isNullOrBlank() -> hlsProxyUrl
        !streamUrl.isNullOrBlank() -> streamUrl
        !hlsProxyUrl.isNullOrBlank() -> hlsProxyUrl
        !directUrl.isNullOrBlank() -> directUrl
        !m3u8.isNullOrBlank() -> m3u8
        else -> null
      }
}

@JsonClass(generateAdapter = true)
data class StreamExtractData(
  val embedUrl: String = "",
  val directUrl: String? = null,
  val type: String = "mp4",
  val title: String = "",
  val poster: String = "",
  val host: String = "",
  val solvedTurnstile: Boolean = false,
  val solveTimeMs: Long = 0L,
  val streamUrl: String? = null,
  val hlsProxyUrl: String? = null,
  val playerUrl: String? = null,
) {
  fun toStreamInfo(serverName: String): StreamInfo =
    StreamInfo(
      server = serverName,
      embedUrl = embedUrl,
      directUrl = directUrl,
      type = type,
      title = title,
      poster = poster,
      host = host,
      solvedTurnstile = solvedTurnstile,
      solveTimeMs = solveTimeMs,
      streamUrl = streamUrl,
      hlsProxyUrl = hlsProxyUrl,
      playerUrl = playerUrl,
    )
}

@JsonClass(generateAdapter = true)
data class DownloadGroup(
  val name: String = "",
  val quality: String = "",
  val links: List<DownloadLink> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class DownloadLink(
  val host: String = "",
  val url: String = "",
)

@JsonClass(generateAdapter = true)
data class RelatedEpisodeItem(
  val title: String = "",
  val slug: String = "",
  val url: String = "",
  val image: String = "",
)

/**
 * Custom flexible genre wrapper so endpoints returning either GenreItem objects (series) or plain
 * String tags (episodes) deserialize reliably without crashing.
 */
data class FlexibleGenre(
  val name: String = "",
  val slug: String = "",
  val url: String = "",
)

class FlexibleGenreAdapter {
  @FromJson
  fun fromJson(reader: JsonReader): FlexibleGenre {
    return when (reader.peek()) {
      JsonReader.Token.STRING -> {
        val label = reader.nextString().orEmpty()
        FlexibleGenre(
          name = label,
          slug = label.lowercase().replace(" ", "-"),
        )
      }
      JsonReader.Token.BEGIN_OBJECT -> {
        var name = ""
        var slug = ""
        var url = ""
        reader.beginObject()
        while (reader.hasNext()) {
          when (reader.nextName()) {
            "name" -> name = reader.nextStringOrEmpty()
            "slug" -> slug = reader.nextStringOrEmpty()
            "url" -> url = reader.nextStringOrEmpty()
            else -> reader.skipValue()
          }
        }
        reader.endObject()
        FlexibleGenre(
          name = name,
          slug = slug.ifBlank { name.lowercase().replace(" ", "-") },
          url = url,
        )
      }
      else -> {
        reader.skipValue()
        FlexibleGenre()
      }
    }
  }

  @ToJson
  fun toJson(writer: JsonWriter, value: FlexibleGenre?) {
    if (value == null) {
      writer.nullValue()
    } else {
      writer.beginObject()
      writer.name("name").value(value.name)
      writer.name("slug").value(value.slug)
      writer.name("url").value(value.url)
      writer.endObject()
    }
  }

  private fun JsonReader.nextStringOrEmpty(): String {
    return if (peek() == JsonReader.Token.NULL) {
      nextNull<Unit>()
      ""
    } else {
      nextString().orEmpty()
    }
  }
}

/**
 * Unified detail DTO supporting /api/series, /api/episode, /api/detail, and /api/random.
 */
@JsonClass(generateAdapter = true)
data class DetailData(
  val type: String = "episode",
  val id: Long? = null,
  val title: String = "",
  val slug: String = "",
  val url: String = "",
  val poster: String = "",
  val image: String = "",
  val cover: String = "",
  val views: String = "",
  val viewsCount: Long? = null,
  val date: String = "",
  val synopsis: String = "",
  // Series-specific fields
  val latestEpisode: LatestEpisodeRef? = null,
  val genres: List<FlexibleGenre> = emptyList(),
  val metadata: Map<String, String> = emptyMap(),
  val japaneseTitle: String = "",
  val seriesType: String = "",
  val totalEpisodes: String = "",
  val status: String = "",
  val aired: String = "",
  val producers: String = "",
  val duration: String = "",
  val score: String = "",
  val episodesCount: Int = 0,
  val episodes: List<EpisodeSummary> = emptyList(),
  // Episode-specific fields
  val series: SeriesRef? = null,
  val navigation: EpisodeNavigation? = null,
  val animeLabel: String = "",
  val originalTitle: String = "",
  val parody: String = "",
  val nuclearCode: String = "",
  val actress: String = "",
  val note: String = "",
  val sizes: Map<String, String> = emptyMap(),
  val streams: List<StreamInfo> = emptyList(),
  val streamUrl: String? = null,
  val hlsProxyUrl: String? = null,
  val directUrl: String? = null,
  val streamType: String? = null,
  val playerUrl: String? = null,
  val m3u8s: List<String> = emptyList(),
  val downloads: List<DownloadGroup> = emptyList(),
  val relatedEpisodes: List<RelatedEpisodeItem> = emptyList(),
  val relatedHentai: List<SeriesGridItem> = emptyList(),
) {
  val bestImage: String
    get() = poster.ifBlank { cover.ifBlank { image } }

  val isSeries: Boolean
    get() = type.equals("series", ignoreCase = true)

  val primaryPlayableUrl: String?
    get() =
      when {
        streamType.equals("m3u8", ignoreCase = true) && !hlsProxyUrl.isNullOrBlank() -> hlsProxyUrl
        !streamUrl.isNullOrBlank() -> streamUrl
        !hlsProxyUrl.isNullOrBlank() -> hlsProxyUrl
        !directUrl.isNullOrBlank() -> directUrl
        else -> streams.firstOrNull { !it.playableUrl.isNullOrBlank() }?.playableUrl
      }
}

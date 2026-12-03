package com.example.ui.navigation

import android.net.Uri

object AppRoutes {
  const val HOME = "home"
  const val EXPLORE = "explore"
  const val DIRECTORY = "directory"
  const val SCHEDULE = "schedule"

  const val DETAIL = "detail?slug={slug}&url={url}&hint={hint}"
  const val RANDOM = "random"

  fun detailRoute(
    slug: String? = null,
    url: String? = null,
    hint: String = "auto",
  ): String {
    val encodedSlug = Uri.encode(slug.orEmpty())
    val encodedUrl = Uri.encode(url.orEmpty())
    return "detail?slug=$encodedSlug&url=$encodedUrl&hint=$hint"
  }

  fun exploreGenreRoute(genreSlug: String): String {
    return "explore?genre=${Uri.encode(genreSlug)}"
  }
}

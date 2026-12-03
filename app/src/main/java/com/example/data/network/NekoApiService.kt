package com.example.data.network

import com.example.data.model.ApiResponse
import com.example.data.model.CategoriesData
import com.example.data.model.DetailData
import com.example.data.model.DirectoryData
import com.example.data.model.GenresData
import com.example.data.model.HomeData
import com.example.data.model.PaginatedPosts
import com.example.data.model.ScheduleData
import com.example.data.model.StreamExtractData
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface NekoApiService {

  @GET("api/home")
  suspend fun getHome(@Query("page") page: Int = 1): ApiResponse<HomeData>

  @GET("api/latest")
  suspend fun getLatest(@Query("page") page: Int = 1): ApiResponse<PaginatedPosts>

  @GET("api/search")
  suspend fun search(
    @Query("q") query: String,
    @Query("page") page: Int = 1,
  ): ApiResponse<PaginatedPosts>

  @GET("api/categories")
  suspend fun getCategories(): ApiResponse<CategoriesData>

  @GET("api/category/{category}")
  suspend fun getCategory(
    @Path("category") category: String,
    @Query("page") page: Int = 1,
  ): ApiResponse<PaginatedPosts>

  @GET("api/info")
  suspend fun getInfo(@Query("page") page: Int = 1): ApiResponse<PaginatedPosts>

  @GET("api/genres")
  suspend fun getGenres(@Query("q") query: String? = null): ApiResponse<GenresData>

  @GET("api/genre/{genre}")
  suspend fun getByGenre(
    @Path("genre") genre: String,
    @Query("page") page: Int = 1,
  ): ApiResponse<PaginatedPosts>

  @GET("api/hentai-list")
  suspend fun getHentaiList(
    @Query("letter") letter: String? = null,
    @Query("q") query: String? = null,
  ): ApiResponse<DirectoryData>

  @GET("api/jav-list")
  suspend fun getJavList(
    @Query("letter") letter: String? = null,
    @Query("q") query: String? = null,
  ): ApiResponse<DirectoryData>

  @GET("api/schedule")
  suspend fun getSchedule(
    @Query("producer") producer: String? = null,
    @Query("status") status: String = "all",
  ): ApiResponse<ScheduleData>

  @GET("api/series")
  suspend fun getSeries(
    @Query("slug") slug: String? = null,
    @Query("url") url: String? = null,
  ): ApiResponse<DetailData>

  @GET("api/episode")
  suspend fun getEpisode(
    @Query("slug") slug: String? = null,
    @Query("url") url: String? = null,
    @Query("server") server: Int = 1,
    @Query("all") all: Boolean = true,
    @Query("resolve") resolve: Boolean = true,
  ): ApiResponse<DetailData>

  @GET("api/detail")
  suspend fun getDetail(
    @Query("slug") slug: String? = null,
    @Query("url") url: String? = null,
    @Query("server") server: Int = 1,
    @Query("all") all: Boolean = true,
    @Query("resolve") resolve: Boolean = true,
  ): ApiResponse<DetailData>

  @GET("api/random")
  suspend fun getRandom(
    @Query("server") server: Int = 1,
    @Query("all") all: Boolean = true,
    @Query("resolve") resolve: Boolean = true,
  ): ApiResponse<DetailData>

  @GET("api/stream/extract")
  suspend fun extractStream(
    @Query("slug") slug: String? = null,
    @Query("url") url: String? = null,
    @Query("server") server: Int = 1,
    @Query("fresh") fresh: Boolean = false,
  ): ApiResponse<StreamExtractData>
}

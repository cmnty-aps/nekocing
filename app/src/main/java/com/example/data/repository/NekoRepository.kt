package com.example.data.repository

import com.example.data.model.ApiResponse
import com.example.data.model.CategoryInfo
import com.example.data.model.DetailData
import com.example.data.model.DirectoryData
import com.example.data.model.GenreItem
import com.example.data.model.HomeData
import com.example.data.model.PaginatedPosts
import com.example.data.model.ScheduleData
import com.example.data.model.StreamExtractData
import com.example.data.network.NekoApiService
import com.example.data.network.NetworkClient
import java.io.IOException
import java.net.SocketTimeoutException
import retrofit2.HttpException

class NekoRepository(private val api: NekoApiService = NetworkClient.apiService) {

  suspend fun getHome(page: Int = 1): Result<HomeData> = safeCall { api.getHome(page) }

  suspend fun getLatest(page: Int = 1): Result<PaginatedPosts> = safeCall { api.getLatest(page) }

  suspend fun search(query: String, page: Int = 1): Result<PaginatedPosts> = safeCall {
    api.search(query = query.trim(), page = page)
  }

  suspend fun getCategories(): Result<List<CategoryInfo>> =
    safeCall { api.getCategories() }.map { it.categories }

  suspend fun getCategory(categorySlug: String, page: Int = 1): Result<PaginatedPosts> = safeCall {
    if (categorySlug == "info") api.getInfo(page) else api.getCategory(categorySlug, page)
  }

  suspend fun getGenres(query: String? = null): Result<List<GenreItem>> =
    safeCall { api.getGenres(query?.takeIf { it.isNotBlank() }) }.map { it.genres }

  suspend fun getByGenre(genreSlug: String, page: Int = 1): Result<PaginatedPosts> = safeCall {
    api.getByGenre(genre = genreSlug, page = page)
  }

  suspend fun getHentaiList(letter: String? = null, query: String? = null): Result<DirectoryData> =
    safeCall {
      api.getHentaiList(
        letter = letter?.takeIf { it.isNotBlank() },
        query = query?.takeIf { it.isNotBlank() },
      )
    }

  suspend fun getJavList(letter: String? = null, query: String? = null): Result<DirectoryData> =
    safeCall {
      api.getJavList(
        letter = letter?.takeIf { it.isNotBlank() },
        query = query?.takeIf { it.isNotBlank() },
      )
    }

  suspend fun getSchedule(producer: String? = null, status: String = "all"): Result<ScheduleData> =
    safeCall {
      api.getSchedule(producer = producer?.takeIf { it.isNotBlank() }, status = status)
    }

  suspend fun getSeries(slug: String? = null, url: String? = null): Result<DetailData> = safeCall {
    api.getSeries(
      slug = slug?.takeIf { it.isNotBlank() },
      url = url?.takeIf { it.isNotBlank() },
    )
  }

  suspend fun getEpisode(
    slug: String? = null,
    url: String? = null,
    server: Int = 1,
    all: Boolean = true,
    resolve: Boolean = true,
  ): Result<DetailData> = safeCall {
    api.getEpisode(
      slug = slug?.takeIf { it.isNotBlank() },
      url = url?.takeIf { it.isNotBlank() },
      server = server,
      all = all,
      resolve = resolve,
    )
  }

  suspend fun getDetail(
    slug: String? = null,
    url: String? = null,
    server: Int = 1,
  ): Result<DetailData> = safeCall {
    api.getDetail(
      slug = slug?.takeIf { it.isNotBlank() },
      url = url?.takeIf { it.isNotBlank() },
      server = server,
      all = true,
      resolve = true,
    )
  }

  suspend fun getRandom(server: Int = 1): Result<DetailData> = safeCall {
    api.getRandom(server = server, all = true, resolve = true)
  }

  suspend fun extractStream(
    slug: String? = null,
    url: String? = null,
    server: Int = 1,
    fresh: Boolean = true,
  ): Result<StreamExtractData> = safeCall {
    api.extractStream(
      slug = slug?.takeIf { it.isNotBlank() },
      url = url?.takeIf { it.isNotBlank() },
      server = server,
      fresh = fresh,
    )
  }

  private suspend fun <T> safeCall(block: suspend () -> ApiResponse<T>): Result<T> {
    return try {
      val response = block()
      val data = response.data
      if (response.success && data != null) {
        Result.success(data)
      } else {
        Result.failure(
          IllegalStateException(
            response.message ?: response.error ?: mapStatusCode(response.status)
          )
        )
      }
    } catch (e: HttpException) {
      Result.failure(IllegalStateException(mapStatusCode(e.code()), e))
    } catch (e: SocketTimeoutException) {
      Result.failure(
        IllegalStateException("Waktu habis saat menghubungi server atau menyelesaikan proteksi.", e)
      )
    } catch (e: IOException) {
      Result.failure(
        IllegalStateException("Koneksi terputus. Periksa jaringan internet Anda.", e)
      )
    } catch (e: Exception) {
      Result.failure(IllegalStateException(e.localizedMessage ?: "Terjadi kesalahan tidak terduga.", e))
    }
  }

  private fun mapStatusCode(code: Int): String =
    when (code) {
      400 -> "Parameter atau tautan tidak valid (400)."
      404 -> "Halaman atau konten tidak ditemukan (404)."
      429 -> "Terlalu banyak permintaan. Coba lagi sebentar lagi (429)."
      502 -> "Gagal terhubung ke server sumber sementara (502)."
      504 -> "Timeout saat memproses halaman atau proteksi stream (504)."
      else -> "Server mengembalikan error ($code)."
    }
}

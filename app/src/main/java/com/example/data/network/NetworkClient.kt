package com.example.data.network

import com.example.data.model.FlexibleGenreAdapter
import com.squareup.moshi.Moshi
import java.util.concurrent.TimeUnit
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object NetworkClient {
  const val BASE_URL = "https://anime-h-ytta.vercel.app/"

  val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(30, TimeUnit.SECONDS)
      .readTimeout(60, TimeUnit.SECONDS)
      .writeTimeout(30, TimeUnit.SECONDS)
      .retryOnConnectionFailure(true)
      .followRedirects(true)
      .followSslRedirects(true)
      .addInterceptor { chain ->
        val req =
          chain
            .request()
            .newBuilder()
            .header("Accept", "application/json")
            .header("User-Agent", "Cuaca-Android/1.0")
            .build()
        chain.proceed(req)
      }
      .build()
  }

  val mediaOkHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(25, TimeUnit.SECONDS)
      .readTimeout(120, TimeUnit.SECONDS)
      .writeTimeout(30, TimeUnit.SECONDS)
      .retryOnConnectionFailure(true)
      .connectionPool(ConnectionPool(5, 3, TimeUnit.MINUTES))
      .followRedirects(true)
      .followSslRedirects(true)
      .addInterceptor { chain ->
        val req =
          chain
            .request()
            .newBuilder()
            .header("User-Agent", "NekoStream-Android/1.0")
            .build()
        chain.proceed(req)
      }
      .build()
  }

  private val moshi: Moshi by lazy {
    Moshi.Builder()
      .add(FlexibleGenreAdapter())
      .build()
  }

  val apiService: NekoApiService by lazy {
    Retrofit.Builder()
      .baseUrl(BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(NekoApiService::class.java)
  }
}

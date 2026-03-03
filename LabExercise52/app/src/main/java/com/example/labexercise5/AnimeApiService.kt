package com.example.labexercise5

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface GhibliApiService {
    @GET("films")
    suspend fun getFilms(): List<GhibliFilm>
}

object RetrofitClient {
    private const val BASE_URL = "https://ghibliapi.vercel.app/api/"

    val apiService: GhibliApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GhibliApiService::class.java)
    }
}
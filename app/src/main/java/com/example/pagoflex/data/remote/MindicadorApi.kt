package com.example.pagoflex.data.remote

import com.example.pagoflex.data.remote.dto.MindicadorDto
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

interface MindicadorApi {
    @GET("api")
    suspend fun indicadores(): Response<MindicadorDto>

    companion object {
        fun crear(): MindicadorApi {
            val cliente = OkHttpClient.Builder()
                .callTimeout(5, TimeUnit.SECONDS)
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                .baseUrl("https://mindicador.cl/")
                .client(cliente)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(MindicadorApi::class.java)
        }
    }
}

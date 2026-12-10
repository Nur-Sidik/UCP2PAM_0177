package com.example.ucp2pam.repositori

import android.app.Application
import android.content.Context
import com.example.ucp2pam.apiservice.AuthInterceptor
import com.example.ucp2pam.apiservice.ServiceApiTernak
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface ContainerApp {
    val repositoryKatalog: RepositoryKatalog
    val tokenManager: TokenManager
}
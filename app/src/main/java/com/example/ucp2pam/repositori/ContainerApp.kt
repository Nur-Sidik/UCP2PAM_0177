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

class DefaultContainerApp(context: Context) : ContainerApp {
    // janlup ganti alamat IP ini sesuai dengan alamat IP di jaringan yang sama(laptop dan hp harus sama alamatnya)
    private val baseUrl = "http://192.168.0.176:3000/api/v1/"

    override val tokenManager: TokenManager by lazy {
        TokenManager(context)
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .addInterceptor(logging)
        .build()

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
    }

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
        .client(klien)
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryKatalog: RepositoryKatalog by lazy {
        JaringanRepositoryKatalog(retrofitService)
    }
}

class AplikasiTernak : Application() {
    lateinit var container: ContainerApp
    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
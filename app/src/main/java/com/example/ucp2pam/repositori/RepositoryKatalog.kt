package com.example.ucp2pam.repositori

import com.example.ucp2pam.apiservice.ServiceApiTernak
import com.example.ucp2pam.modeldata.DeleteResponse
import com.example.ucp2pam.modeldata.HewanListResponse
import com.example.ucp2pam.modeldata.HewanRequest
import com.example.ucp2pam.modeldata.HewanSingleResponse
import com.example.ucp2pam.modeldata.LoginRequest
import com.example.ucp2pam.modeldata.LoginResponse
import com.example.ucp2pam.modeldata.RegisterRequest
import com.example.ucp2pam.modeldata.RegisterResponse
import retrofit2.Response

interface RepositoryKatalog {
    suspend fun register(request: RegisterRequest): Response<RegisterResponse>
    suspend fun login(request: LoginRequest): Response<LoginResponse>
    suspend fun getAllHewan(): Response<HewanListResponse>
    suspend fun getHewanById(id: Int): Response<HewanSingleResponse>
    suspend fun insertHewan(request: HewanRequest): Response<HewanSingleResponse>
    suspend fun updateHewan(id: Int, request: HewanRequest): Response<HewanSingleResponse>
    suspend fun deleteHewan(id: Int): Response<DeleteResponse>
}

class JaringanRepositoryKatalog(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryKatalog {
    override suspend fun register(request: RegisterRequest): Response<RegisterResponse> =
        serviceApiTernak.register(request)

    override suspend fun login(request: LoginRequest): Response<LoginResponse> =
        serviceApiTernak.login(request)

    override suspend fun getAllHewan(): Response<HewanListResponse> =
        serviceApiTernak.getAllHewan()

    override suspend fun getHewanById(id: Int): Response<HewanSingleResponse> =
        serviceApiTernak.getHewanById(id)

    override suspend fun insertHewan(request: HewanRequest): Response<HewanSingleResponse> =
        serviceApiTernak.insertHewan(request)

    override suspend fun updateHewan(id: Int, request: HewanRequest): Response<HewanSingleResponse> =
        serviceApiTernak.updateHewan(id, request)

    override suspend fun deleteHewan(id: Int): Response<DeleteResponse> =
        serviceApiTernak.deleteHewan(id)
}
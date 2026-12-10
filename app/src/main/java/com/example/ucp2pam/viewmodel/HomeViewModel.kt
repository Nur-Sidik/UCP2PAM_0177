package com.example.ucp2pam.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.modeldata.DataHewan
import com.example.ucp2pam.repositori.RepositoryKatalog
import com.example.ucp2pam.repositori.TokenManager
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan>) : StatusUiHewan
    data class Error(val message: String, val isUnauthorized: Boolean = false) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryKatalog: RepositoryKatalog,
    private val tokenManager: TokenManager
) : ViewModel() {

    var statusUiHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var semuaHewan: List<DataHewan> = emptyList()

    val namaPengguna: String
        get() = tokenManager.getUsername()

    init {
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            try {
                val response = repositoryKatalog.getAllHewan()
                if (response.isSuccessful && response.body() != null) {
                    semuaHewan = response.body()!!.data
                    filterHewan(searchQuery)
                } else if (response.code() == 401) {
                    tokenManager.clearSession()
                    statusUiHewan = StatusUiHewan.Error("Sesi berakhir, silakan login ulang", isUnauthorized = true)
                } else {
                    statusUiHewan = StatusUiHewan.Error("Gagal memuat data (${response.code()})")
                }
            } catch (e: Exception) {
                statusUiHewan = StatusUiHewan.Error("Koneksi gagal: ${e.localizedMessage}")
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        filterHewan(query)
    }

    private fun filterHewan(query: String) {
        val hasil = if (query.isBlank()) {
            semuaHewan
        } else {
            semuaHewan.filter {
                it.nama.contains(query, ignoreCase = true) ||
                        it.jenis.contains(query, ignoreCase = true) ||
                        it.status.contains(query, ignoreCase = true)
            }
        }
        statusUiHewan = StatusUiHewan.Success(hasil)
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            try {
                val response = repositoryKatalog.deleteHewan(id)
                if (response.isSuccessful) {
                    loadHewan()
                }
            } catch (_: Exception) { }
        }
    }

    fun logout() {
        tokenManager.clearSession()
    }
}
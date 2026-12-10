package com.example.ucp2pam.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ucp2pam.modeldata.DetailHewan
import com.example.ucp2pam.modeldata.UIStateHewan
import com.example.ucp2pam.modeldata.toHewanRequest
import com.example.ucp2pam.repositori.RepositoryKatalog

class EntryViewModel(
    private val repositoryKatalog: RepositoryKatalog
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private fun validasiInput(uiState: DetailHewan = uiStateHewan.detailHewan): Boolean {
        return uiState.nama.isNotBlank() &&
                uiState.jenis.isNotBlank() &&
                uiState.harga.toIntOrNull() != null &&
                (uiState.harga.toIntOrNull() ?: 0) > 0
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan)
        )
        errorMessage = null
    }

    suspend fun addHewan(): Boolean {
        if (!validasiInput()) return false
        return try {
            val response = repositoryKatalog.insertHewan(uiStateHewan.detailHewan.toHewanRequest())
            if (response.isSuccessful) {
                true
            } else {
                errorMessage = "Gagal menyimpan data (${response.code()})"
                false
            }
        } catch (e: Exception) {
            errorMessage = "Error jaringan: ${e.localizedMessage}"
            false
        }
    }
}
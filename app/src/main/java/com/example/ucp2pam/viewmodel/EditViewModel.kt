package com.example.ucp2pam.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.modeldata.DetailHewan
import com.example.ucp2pam.modeldata.UIStateHewan
import com.example.ucp2pam.modeldata.toHewanRequest
import com.example.ucp2pam.modeldata.toUIStateHewan
import com.example.ucp2pam.repositori.RepositoryKatalog
import com.example.ucp2pam.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryKatalog: RepositoryKatalog
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        viewModelScope.launch {
            try {
                val response = repositoryKatalog.getHewanById(idHewan)
                if (response.isSuccessful && response.body()?.data != null) {
                    uiStateHewan = response.body()!!.data!!.toUIStateHewan(isEntryValid = true)
                }
            } catch (_: Exception) { }
        }
    }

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
    }

    suspend fun editHewan(): Boolean {
        if (!validasiInput()) return false
        return try {
            val response = repositoryKatalog.updateHewan(
                idHewan,
                uiStateHewan.detailHewan.toHewanRequest()
            )
            response.isSuccessful
        } catch (_: Exception) {
            false
        }
    }
}
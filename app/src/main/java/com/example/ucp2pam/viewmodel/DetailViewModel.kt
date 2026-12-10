package com.example.ucp2pam.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.modeldata.DataHewan
import com.example.ucp2pam.repositori.RepositoryKatalog
import com.example.ucp2pam.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUiDetail {
    data class Success(val hewan: DataHewan) : StatusUiDetail
    data class Error(val message: String) : StatusUiDetail
    object Loading : StatusUiDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryKatalog: RepositoryKatalog
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUiDetail: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    init {
        getDetailHewan()
    }

    fun getDetailHewan() {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetail.Loading
            try {
                val response = repositoryKatalog.getHewanById(idHewan)
                if (response.isSuccessful && response.body()?.data != null) {
                    statusUiDetail = StatusUiDetail.Success(response.body()!!.data!!)
                } else {
                    statusUiDetail = StatusUiDetail.Error("Data hewan tidak ditemukan")
                }
            } catch (e: Exception) {
                statusUiDetail = StatusUiDetail.Error("Koneksi gagal: ${e.localizedMessage}")
            }
        }
    }

    suspend fun deleteHewan(): Boolean {
        return try {
            val response = repositoryKatalog.deleteHewan(idHewan)
            response.isSuccessful
        } catch (_: Exception) {
            false
        }
    }
}
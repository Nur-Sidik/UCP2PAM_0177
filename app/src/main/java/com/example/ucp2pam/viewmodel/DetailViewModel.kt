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
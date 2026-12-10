package com.example.ucp2pam.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam.repositori.AplikasiTernak

fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(
                aplikasiTernak().container.repositoryKatalog,
                aplikasiTernak().container.tokenManager
            )
        }
        initializer {
            HomeViewModel(
                aplikasiTernak().container.repositoryKatalog,
                aplikasiTernak().container.tokenManager
            )
        }
        initializer {
            EntryViewModel(aplikasiTernak().container.repositoryKatalog)
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiTernak().container.repositoryKatalog
            )
        }
        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                aplikasiTernak().container.repositoryKatalog
            )
        }
    }
}
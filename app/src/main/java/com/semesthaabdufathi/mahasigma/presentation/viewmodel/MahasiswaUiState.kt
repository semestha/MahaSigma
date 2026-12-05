package com.semesthaabdufathi.mahasigma.presentation.viewmodel

import com.semesthaabdufathi.mahasigma.domain.model.Mahasiswa

sealed interface MahasiswaUiState {
    data object Loading : MahasiswaUiState
    data class Success(val data: List<Mahasiswa>) : MahasiswaUiState
    data class Empty(val isSearchResult: Boolean = false) : MahasiswaUiState
    data class Error(val message: String) : MahasiswaUiState
}

sealed interface DetailUiState {
    data object Idle : DetailUiState
    data object Loading : DetailUiState
    data class Success(val mahasiswa: Mahasiswa) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

sealed interface ActionUiState {
    data object Idle : ActionUiState
    data object Loading : ActionUiState
    data class Success(val message: String) : ActionUiState
    data class Error(val message: String) : ActionUiState
}
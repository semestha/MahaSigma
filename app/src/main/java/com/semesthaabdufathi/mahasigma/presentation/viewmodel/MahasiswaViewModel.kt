package com.semesthaabdufathi.mahasigma.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.semesthaabdufathi.mahasigma.domain.model.Mahasiswa
import com.semesthaabdufathi.mahasigma.domain.usecase.MahasiswaUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MahasiswaViewModel(
    private val useCases: MahasiswaUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow<MahasiswaUiState>(MahasiswaUiState.Loading)
    val uiState: StateFlow<MahasiswaUiState> = _uiState.asStateFlow()

    private val _detailState = MutableStateFlow<DetailUiState>(DetailUiState.Idle)
    val detailState: StateFlow<DetailUiState> = _detailState.asStateFlow()

    private val _actionState = MutableStateFlow<ActionUiState>(ActionUiState.Idle)
    val actionState: StateFlow<ActionUiState> = _actionState.asStateFlow()

    private var cachedMahasiswaList: List<Mahasiswa> = emptyList()
    private var currentSearchQuery: String = ""

    fun loadMahasiswa() {
        viewModelScope.launch {
            _uiState.value = MahasiswaUiState.Loading
            try {
                val result = useCases.getAllMahasiswa()
                cachedMahasiswaList = result
                applySearchFilter()
            } catch (e: Exception) {
                _uiState.value = MahasiswaUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun searchMahasiswa(query: String) {
        currentSearchQuery = query
        if (_uiState.value is MahasiswaUiState.Success || _uiState.value is MahasiswaUiState.Empty) {
            applySearchFilter()
        }
    }

    private fun applySearchFilter() {
        if (cachedMahasiswaList.isEmpty()) {
            _uiState.value = MahasiswaUiState.Empty(isSearchResult = false)
            return
        }

        val keyword = currentSearchQuery.trim()
        val filtered = if (keyword.isEmpty()) {
            cachedMahasiswaList
        } else {
            cachedMahasiswaList.filter {
                it.nama.contains(keyword, ignoreCase = true) ||
                        it.nim.contains(keyword, ignoreCase = true)
            }
        }

        if (filtered.isEmpty()) {
            _uiState.value = MahasiswaUiState.Empty(isSearchResult = true)
        } else {
            _uiState.value = MahasiswaUiState.Success(filtered)
        }
    }

    fun loadMahasiswaById(id: String) {
        viewModelScope.launch {
            _detailState.value = DetailUiState.Loading
            try {
                val mahasiswa = useCases.getMahasiswaById(id)
                _detailState.value = DetailUiState.Success(mahasiswa)
            } catch (e: Exception) {
                _detailState.value = DetailUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun createMahasiswa(mahasiswa: Mahasiswa) {
        viewModelScope.launch {
            _actionState.value = ActionUiState.Loading
            try {
                useCases.createMahasiswa(mahasiswa)
                _actionState.value = ActionUiState.Success("Data mahasiswa berhasil ditambahkan.")
            } catch (e: Exception) {
                _actionState.value = ActionUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun updateMahasiswa(id: String, mahasiswa: Mahasiswa) {
        viewModelScope.launch {
            _actionState.value = ActionUiState.Loading
            try {
                useCases.updateMahasiswa(id, mahasiswa)
                _actionState.value = ActionUiState.Success("Data mahasiswa berhasil diperbarui.")
            } catch (e: Exception) {
                _actionState.value = ActionUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun deleteMahasiswa(id: String) {
        viewModelScope.launch {
            _actionState.value = ActionUiState.Loading
            try {
                useCases.deleteMahasiswa(id)
                _actionState.value = ActionUiState.Success("Data mahasiswa berhasil dihapus.")
                loadMahasiswa()
            } catch (e: Exception) {
                _actionState.value = ActionUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun resetActionState() {
        _actionState.value = ActionUiState.Idle
    }

    private fun formatErrorMessage(e: Exception): String {
        return when (e) {
            is IllegalArgumentException -> e.message ?: "Input tidak valid."
            is IOException -> "Koneksi internet terputus. Periksa jaringan Anda lalu coba lagi."
            is HttpException -> "Server gagal merespons (Kode HTTP ${e.code()})."
            else -> e.message ?: "Terjadi kesalahan yang tidak diketahui."
        }
    }
}
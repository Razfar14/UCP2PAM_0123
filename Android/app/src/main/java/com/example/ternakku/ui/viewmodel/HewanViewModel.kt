package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val hewanList: List<Hewan> = emptyList(),
    val filteredList: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val selectedJenis: String = "Semua",
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null
)

/**
 * ViewModel untuk manajemen CRUDS (Create, Read, Update, Delete, Search & Filter) katalog hewan.
 */
class HewanViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun loadHewanList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            hewanRepository.getAllHewan()
                .onSuccess { list ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            hewanList = list,
                            filteredList = filterList(list, state.searchQuery, state.selectedJenis)
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat data hewan"
                        )
                    }
                }
        }
    }

    /**
     * Fitur Search (S dari CRUDS) berdasarkan nama, jenis, atau status hewan.
     */
    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredList = filterList(state.hewanList, query, state.selectedJenis)
            )
        }
    }

    /**
     * Filter kategori jenis hewan pada chip (Semua, Sapi, Kambing, Domba, dll.)
     */
    fun onJenisFilterChange(jenis: String) {
        _uiState.update { state ->
            state.copy(
                selectedJenis = jenis,
                filteredList = filterList(state.hewanList, state.searchQuery, jenis)
            )
        }
    }

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedHewan = null) }
            hewanRepository.getHewanById(id)
                .onSuccess { hewan ->
                    _uiState.update { it.copy(isLoading = false, selectedHewan = hewan) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat detail hewan"
                        )
                    }
                }
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        harga: Int,
        status: String = "tersedia"
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, actionSuccessMessage = null) }
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = tanggalLahir?.takeIf { it.isNotBlank() },
                harga = harga,
                status = status
            )
            hewanRepository.createHewan(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionSuccessMessage = "Data hewan berhasil ditambahkan"
                        )
                    }
                    loadHewanList()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal menambahkan data hewan"
                        )
                    }
                }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        harga: Int,
        status: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, actionSuccessMessage = null) }
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = tanggalLahir?.takeIf { it.isNotBlank() },
                harga = harga,
                status = status
            )
            hewanRepository.updateHewan(id, request)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedHewan = updated,
                            actionSuccessMessage = "Data hewan berhasil diperbarui"
                        )
                    }
                    loadHewanList()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memperbarui data hewan"
                        )
                    }
                }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, actionSuccessMessage = null) }
            hewanRepository.deleteHewan(id)
                .onSuccess { message ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedHewan = null,
                            actionSuccessMessage = message
                        )
                    }
                    loadHewanList()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal menghapus data hewan"
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, actionSuccessMessage = null) }
    }

    fun clearSelectedHewan() {
        _uiState.update { it.copy(selectedHewan = null) }
    }

    private fun filterList(list: List<Hewan>, query: String, selectedJenis: String): List<Hewan> {
        val byJenis = if (selectedJenis.equals("Semua", ignoreCase = true)) {
            list
        } else {
            list.filter { it.jenis.equals(selectedJenis, ignoreCase = true) || it.jenis.contains(selectedJenis, ignoreCase = true) }
        }

        if (query.isBlank()) return byJenis
        val keyword = query.trim().lowercase()
        return byJenis.filter { hewan ->
            hewan.nama.lowercase().contains(keyword) ||
                hewan.jenis.lowercase().contains(keyword) ||
                hewan.status.lowercase().contains(keyword)
        }
    }
}

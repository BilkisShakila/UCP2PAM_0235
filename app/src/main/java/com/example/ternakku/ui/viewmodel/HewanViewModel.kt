package com.example.ternakku.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.network.RetrofitClient
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HewanUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null,
    val selectedHewan: Hewan? = null
)

class HewanViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = RetrofitClient.getApiService(application)
    private val repository = HewanRepository(apiService)

    private val _allHewanList = MutableStateFlow<List<Hewan>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredHewanList: StateFlow<List<Hewan>> = combine(_allHewanList, _searchQuery) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter { hewan ->
                hewan.nama.contains(query, ignoreCase = true) ||
                        hewan.jenis.contains(query, ignoreCase = true) ||
                        hewan.status.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun fetchAllHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAllHewan()
                .onSuccess { data ->
                    _allHewanList.value = data
                    _uiState.update { it.copy(isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun fetchHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedHewan = null) }
            repository.getHewanById(id)
                .onSuccess { hewan ->
                    _uiState.update { it.copy(isLoading = false, selectedHewan = hewan) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    private fun isValidNamaHewan(nama: String): Boolean {
        val regex = Regex("^[a-zA-Z\\s]+$")
        return regex.matches(nama.trim())
    }

    private fun isFutureDate(tanggalLahir: String): Boolean {
        if (tanggalLahir.isBlank()) return false
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return tanggalLahir.trim() > todayStr
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.update { it.copy(errorMessage = "Nama, jenis, dan harga valid wajib diisi") }
            return
        }
        if (!isValidNamaHewan(nama)) {
            _uiState.update { it.copy(errorMessage = "Nama hewan hanya boleh berisi huruf dan spasi (tidak boleh angka)") }
            return
        }
        if (isFutureDate(tanggalLahir)) {
            _uiState.update { it.copy(errorMessage = "Tanggal lahir tidak boleh melebihi hari ini") }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = harga,
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.createHewan(request)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, actionSuccessMessage = msg) }
                    fetchAllHewan()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.update { it.copy(errorMessage = "Nama, jenis, dan harga valid wajib diisi") }
            return
        }
        if (!isValidNamaHewan(nama)) {
            _uiState.update { it.copy(errorMessage = "Nama hewan hanya boleh berisi huruf dan spasi (tidak boleh angka)") }
            return
        }
        if (isFutureDate(tanggalLahir)) {
            _uiState.update { it.copy(errorMessage = "Tanggal lahir tidak boleh melebihi hari ini") }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = harga,
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.updateHewan(id, request)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, actionSuccessMessage = msg) }
                    fetchAllHewan()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.deleteHewan(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, actionSuccessMessage = msg) }
                    fetchAllHewan()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, actionSuccessMessage = null) }
    }
}
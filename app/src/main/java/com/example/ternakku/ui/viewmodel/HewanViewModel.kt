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

    private fun normalizeSpaces(text: String): String {
        return text.trim().replace(Regex("\\s+"), " ")
    }

    private fun isValidLettersOnly(text: String): Boolean {
        return Regex("^[a-zA-Z\\s]+$").matches(text)
    }

    private fun isFutureDate(tanggalLahir: String): Boolean {
        if (tanggalLahir.isBlank()) return false
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return tanggalLahir.trim() > todayStr
    }

    private fun validateHewanInput(
        cleanNama: String,
        cleanJenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String,
        excludeId: Int? = null
    ): String? {
        if (cleanNama.isBlank() || cleanJenis.isBlank() || hargaText.isBlank()) {
            return "Nama, jenis, dan harga hewan wajib diisi"
        }
        if (!isValidLettersOnly(cleanNama) || !isValidLettersOnly(cleanJenis)) {
            return "Nama dan jenis hewan hanya boleh berisi huruf dan spasi"
        }
        if (cleanNama.length < 3 || cleanNama.length > 50) {
            return "Nama hewan harus terdiri dari 3–50 karakter"
        }
        if (cleanJenis.length < 3 || cleanJenis.length > 30) {
            return "Jenis hewan harus terdiri dari 3–30 karakter"
        }

        val isDuplicate = _allHewanList.value.any { existing ->
            existing.id != excludeId && existing.nama.equals(cleanNama, ignoreCase = true)
        }
        if (isDuplicate) {
            return "Nama hewan \"$cleanNama\" sudah terdaftar di katalog"
        }

        val hargaLong = hargaText.toLongOrNull()
            ?: return "Format harga tidak valid"
        if (hargaLong < 10_000L) {
            return "Harga hewan minimal Rp 10.000"
        }
        if (hargaLong > 1_000_000_000L) {
            return "Harga hewan maksimal Rp 1.000.000.000"
        }

        if (isFutureDate(tanggalLahir)) {
            return "Tanggal lahir tidak boleh melebihi hari ini"
        }
        if (status !in listOf("tersedia", "terjual")) {
            return "Status ketersediaan tidak valid"
        }
        return null
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val cleanNama = normalizeSpaces(nama)
        val cleanJenis = normalizeSpaces(jenis)

        val validationError = validateHewanInput(cleanNama, cleanJenis, tanggalLahir, hargaText, status)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            nama = cleanNama,
            jenis = cleanJenis,
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = hargaText.toInt(),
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
        val cleanNama = normalizeSpaces(nama)
        val cleanJenis = normalizeSpaces(jenis)

        val validationError = validateHewanInput(cleanNama, cleanJenis, tanggalLahir, hargaText, status, excludeId = id)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            nama = cleanNama,
            jenis = cleanJenis,
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = hargaText.toInt(),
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
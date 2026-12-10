package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KatalogViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow<String?>(null)
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    private val _rawListState = MutableStateFlow<Resource<List<HewanDto>>>(Resource.Loading)

    val listState: StateFlow<Resource<List<HewanDto>>> = combine(
        _rawListState,
        _statusFilter
    ) { state, filter ->
        when (state) {
            is Resource.Success -> {
                val filtered = if (filter == null) {
                    state.data
                } else {
                    state.data.filter { it.status.equals(filter, ignoreCase = true) }
                }
                Resource.Success(filtered)
            }
            else -> state
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = Resource.Loading
    )

    private val _detailState = MutableStateFlow<Resource<HewanDto>>(Resource.Loading)
    val detailState: StateFlow<Resource<HewanDto>> = _detailState.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _formError = MutableStateFlow<String?>(null)
    val formError: StateFlow<String?> = _formError.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private var searchJob: Job? = null

    fun loadHewan(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _rawListState.value = Resource.Loading
            _rawListState.value = hewanRepository.getAllHewan(query)
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadHewan(newQuery)
        }
    }

    fun onStatusFilterChange(status: String?) {
        _statusFilter.value = status
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _statusFilter.value = null
        loadHewan("")
    }

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = Resource.Loading
            _detailState.value = hewanRepository.getHewanById(id)
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val request = buildValidatedRequest(nama, jenis, tanggalLahir, hargaText, status) ?: return

        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            when (val result = hewanRepository.createHewan(request)) {
                is Resource.Success -> {
                    _isSubmitting.value = false
                    _actionMessage.value = "Data ternak berhasil ditambahkan."
                    loadHewan()
                    onSuccess()
                }
                is Resource.Error -> {
                    _isSubmitting.value = false
                    _formError.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val request = buildValidatedRequest(nama, jenis, tanggalLahir, hargaText, status) ?: return

        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            when (val result = hewanRepository.updateHewan(id, request)) {
                is Resource.Success -> {
                    _isSubmitting.value = false
                    _detailState.value = Resource.Success(result.data)
                    _actionMessage.value = "Data ternak berhasil diperbarui."
                    loadHewan()
                    onSuccess()
                }
                is Resource.Error -> {
                    _isSubmitting.value = false
                    _formError.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun deleteHewan(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            when (val result = hewanRepository.deleteHewan(id)) {
                is Resource.Success -> {
                    _isSubmitting.value = false
                    _actionMessage.value = result.data
                    loadHewan()
                    onSuccess()
                }
                is Resource.Error -> {
                    _isSubmitting.value = false
                    _actionMessage.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun buildValidatedRequest(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ): HewanRequest? {
        val cleanNama = nama.trim()
        val cleanJenis = jenis.trim()
        val cleanDate = tanggalLahir.trim()
        val parsedHarga = hargaText.trim().toIntOrNull()

        if (cleanNama.isEmpty()) {
            _formError.value = "Nama hewan wajib diisi."
            return null
        }
        if (cleanJenis.isEmpty()) {
            _formError.value = "Jenis hewan wajib diisi."
            return null
        }
        if (parsedHarga == null || parsedHarga <= 0) {
            _formError.value = "Harga harus berupa angka lebih dari 0."
            return null
        }
        if (cleanDate.isNotEmpty() && !DATE_REGEX.matches(cleanDate)) {
            _formError.value = "Format tanggal lahir harus YYYY-MM-DD."
            return null
        }

        return HewanRequest(
            nama = cleanNama,
            jenis = cleanJenis,
            tanggalLahir = cleanDate.ifEmpty { null },
            harga = parsedHarga,
            status = if (status == "terjual") "terjual" else "tersedia"
        )
    }

    fun clearFormError() {
        _formError.value = null
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    companion object {
        private val DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    }
}

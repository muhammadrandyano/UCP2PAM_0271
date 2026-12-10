package com.example.ternakku.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.ApiClient
import com.example.ternakku.data.HewanItem
import com.example.ternakku.data.HewanRequest
import com.example.ternakku.data.LoginRequest
import com.example.ternakku.data.TernakApiService
import com.example.ternakku.data.TokenManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TernakUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val hewanList: List<HewanItem> = emptyList(),
    val currentTab: Int = 0, // 0: Ringkasan, 1: Katalog
    val currentScreen: String = "MAIN", // "MAIN", "ADD", "DETAIL", "EDIT"
    val selectedHewan: HewanItem? = null,
    val searchQuery: String = "",
    val filterStatus: String = "Semua" // "Semua", "Tersedia", "Terjual"
)

class TernakViewModel(
    private val tokenManager: TokenManager,
    private val apiService: TernakApiService = ApiClient.create(tokenManager),
) : ViewModel() {

    private val gson = Gson()

    val savedToken: StateFlow<String?> = tokenManager.tokenFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _uiState = MutableStateFlow(TernakUiState())
    val uiState: StateFlow<TernakUiState> = _uiState.asStateFlow()

    fun setTab(tab: Int) {
        _uiState.value = _uiState.value.copy(currentTab = tab)
    }

    fun setScreen(screen: String, hewan: HewanItem? = null) {
        _uiState.value = _uiState.value.copy(
            currentScreen = screen,
            selectedHewan = hewan ?: _uiState.value.selectedHewan
        )
    }

    val username: String = "Randy"

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun setFilterStatus(status: String) {
        _uiState.value = _uiState.value.copy(filterStatus = status)
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = apiService.login(LoginRequest(email.trim(), password))
                if (response.isSuccessful) {
                    val token = response.body()?.extractToken()
                    if (!token.isNullOrBlank()) {
                        tokenManager.saveToken(token)
                        fetchHewan()
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Login berhasil, tetapi token tidak ditemukan di respons.",
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Login gagal (${response.code()}): ${response.errorBody()?.string()}",
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "cek server/URL"}",
                )
            }
        }
    }

    fun fetchHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = apiService.getHewan()
                if (response.isSuccessful) {
                    val items = parseHewanList(response.body())
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        hewanList = items,
                        errorMessage = null,
                    )
                } else if ((response.code() == 401) || (response.code() == 403)) {
                    tokenManager.clearToken()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Sesi berakhir / token tidak valid (${response.code()}). Silakan login ulang.",
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal mengambil data hewan (${response.code()})",
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error memuat hewan: ${e.localizedMessage}",
                )
            }
        }
    }

    fun addHewan(
        nama: String,
        jenis: String,
        umur: Int? = null,
        status: String? = null,
        harga: Int? = null,
        tanggal_lahir: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = apiService.createHewan(
                    HewanRequest(nama, jenis, umur, status ?: "tersedia", harga, tanggal_lahir)
                )
                if (response.isSuccessful) {
                    fetchHewan()
                    _uiState.value = _uiState.value.copy(currentScreen = "MAIN")
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal tambah hewan (${response.code()})",
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error tambah hewan: ${e.localizedMessage}",
                )
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        umur: Int? = null,
        status: String? = null,
        harga: Int? = null,
        tanggal_lahir: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = apiService.updateHewan(
                    id,
                    HewanRequest(nama, jenis, umur, status ?: "tersedia", harga, tanggal_lahir)
                )
                if (response.isSuccessful) {
                    fetchHewan()
                    _uiState.value = _uiState.value.copy(currentScreen = "MAIN", selectedHewan = null)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal ubah hewan (${response.code()})",
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error ubah hewan: ${e.localizedMessage}",
                )
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
            )
            try {
                val response = apiService.deleteHewan(id)
                if (response.isSuccessful) {
                    fetchHewan()
                    _uiState.value = _uiState.value.copy(currentScreen = "MAIN", selectedHewan = null)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal hapus hewan (${response.code()})",
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error hapus hewan: ${e.localizedMessage}",
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearToken()
            _uiState.value = TernakUiState()
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private fun parseHewanList(rawBody: Any?): List<HewanItem> {
        if (rawBody == null) return emptyList()
        val jsonStr = gson.toJson(rawBody)
        val listType = object : TypeToken<List<HewanItem>>() {}.type
        return try {
            gson.fromJson<List<HewanItem>>(jsonStr, listType) ?: emptyList()
        } catch (_: Exception) {
            data class Wrapped(val data: List<HewanItem>?)
            gson.fromJson(jsonStr, Wrapped::class.java)?.data ?: emptyList()
        }
    }

    class Factory(private val tokenManager: TokenManager) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TernakViewModel(tokenManager) as T
        }
    }
}

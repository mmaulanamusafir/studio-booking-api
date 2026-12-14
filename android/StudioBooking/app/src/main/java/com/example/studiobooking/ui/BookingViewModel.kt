package com.example.studiobooking.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studiobooking.data.BookingRepository
import com.example.studiobooking.data.BookingRequest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BookingViewModel : ViewModel() {
    private val repo = BookingRepository()

    private val _state = MutableStateFlow<BookingUiState>(BookingUiState.Loading)
    val state: StateFlow<BookingUiState> = _state.asStateFlow()

    private val _filter = MutableStateFlow<String?>(null)
    val filter: StateFlow<String?> = _filter.asStateFlow()

    private val _pesan = MutableSharedFlow<String>()
    val pesan: SharedFlow<String> = _pesan.asSharedFlow()

    init { muat() }

    fun muat(tampilLoading: Boolean = true) {
        if (tampilLoading) _state.value = BookingUiState.Loading
        viewModelScope.launch {
            repo.ambil(_filter.value)
                .onSuccess { _state.value = BookingUiState.Success(it) }
                .onFailure { _state.value = BookingUiState.Error(it.message ?: "Terjadi kesalahan") }
        }
    }

    fun pilihFilter(status: String?) {
        _filter.value = status
        muat()
    }

    fun simpan(id: Int, r: BookingRequest) {
        val salah = when {
            r.nama.isBlank() -> "Nama pelanggan wajib diisi"
            r.paket.isBlank() -> "Paket wajib diisi"
            !Regex("\\d{4}-\\d{2}-\\d{2}").matches(r.tanggal) -> "Tanggal harus berformat yyyy-MM-dd"
            r.jam.isBlank() -> "Jam wajib diisi"
            else -> null
        }
        if (salah != null) {
            viewModelScope.launch { _pesan.emit(salah) }
            return
        }
        viewModelScope.launch {
            val hasil = if (id == 0) repo.tambah(r).map { } else repo.ubah(id, r).map { }
            hasil.onSuccess {
                _pesan.emit(if (id == 0) "Booking ditambahkan" else "Booking diperbarui")
                muat(tampilLoading = false)
            }.onFailure { _pesan.emit(it.message ?: "Gagal menyimpan") }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            repo.hapus(id)
                .onSuccess { _pesan.emit("Booking dihapus"); muat(tampilLoading = false) }
                .onFailure { _pesan.emit(it.message ?: "Gagal menghapus") }
        }
    }
}

package com.example.studiobooking.ui

import com.example.studiobooking.data.BookingDto

sealed interface BookingUiState {
    data object Loading : BookingUiState
    data class Success(val daftar: List<BookingDto>) : BookingUiState
    data class Error(val pesan: String) : BookingUiState
}

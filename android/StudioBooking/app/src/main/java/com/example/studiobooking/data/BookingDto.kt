package com.example.studiobooking.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookingDto(
    val id: Int = 0,
    @SerialName("nama_pelanggan") val nama: String,
    val paket: String = "",
    val tanggal: String = "",
    val jam: String = "",
    val status: String = "menunggu",
    val catatan: String? = null,
    @SerialName("created_at") val dibuat: String? = null
)

@Serializable
data class BookingRequest(
    @SerialName("nama_pelanggan") val nama: String,
    val paket: String,
    val tanggal: String,
    val jam: String,
    val status: String,
    val catatan: String
)

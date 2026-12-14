package com.example.studiobooking.data

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class BookingRepository(private val api: BookingApiService = RetrofitClient.apiService) {

    suspend fun ambil(status: String?): Result<List<BookingDto>> = aman { api.getBookings(status) }

    suspend fun tambah(r: BookingRequest): Result<BookingDto> = aman { api.createBooking(r) }

    suspend fun ubah(id: Int, r: BookingRequest): Result<BookingDto> = aman { api.updateBooking(id, r) }

    suspend fun hapus(id: Int): Result<Unit> = aman {
        val res = api.deleteBooking(id)
        if (!res.isSuccessful) throw HttpException(res)
    }

    private suspend fun <T> aman(blok: suspend () -> T): Result<T> = try {
        Result.success(blok())
    } catch (e: IOException) {
        Result.failure(Exception("Tidak ada koneksi ke server. Periksa Wi-Fi dan pastikan Apache aktif."))
    } catch (e: HttpException) {
        Result.failure(Exception("Server menolak permintaan (kode ${e.code()})."))
    } catch (e: SerializationException) {
        Result.failure(Exception("Format data dari server tidak sesuai."))
    } catch (e: Exception) {
        Result.failure(Exception("Terjadi kesalahan tak terduga."))
    }
}

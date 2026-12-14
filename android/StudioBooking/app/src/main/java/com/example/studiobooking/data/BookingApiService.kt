package com.example.studiobooking.data

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface BookingApiService {
    @GET("bookings")
    suspend fun getBookings(
        @Query("status") status: String? = null,
        @Query("_limit") limit: Int = 50
    ): List<BookingDto>

    @POST("bookings")
    suspend fun createBooking(@Body request: BookingRequest): BookingDto

    @PUT("bookings/{id}")
    suspend fun updateBooking(@Path("id") id: Int, @Body request: BookingRequest): BookingDto

    @DELETE("bookings/{id}")
    suspend fun deleteBooking(@Path("id") id: Int): Response<ResponseBody>
}

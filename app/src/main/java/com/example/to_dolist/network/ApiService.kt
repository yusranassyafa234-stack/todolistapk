package com.example.to_dolist.network

import com.example.to_dolist.model.User
import retrofit2.http.GET

/**
 * Interface Retrofit menggunakan suspend function (tanpa Call/enqueue).
 */
interface ApiService {
    @GET("users")
    suspend fun getUsers(): List<User>
}

package com.example.to_dolist.model

/**
 * Model data pengguna dari JSONPlaceholder API (/users).
 */
data class User(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String = "",
    val website: String = ""
)

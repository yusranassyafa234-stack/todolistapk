package com.example.to_dolist

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

@Serializable
data class TaskDetail(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val priority: String,
    val estimatedMinutes: Int,
    val targetTime: String,
    val urgencyStatus: String,
    val focusTips: String,
    val startHour: Int,
    val startMinute: Int
) : NavKey

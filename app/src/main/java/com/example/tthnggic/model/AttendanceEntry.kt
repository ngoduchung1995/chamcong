package com.example.tthnggic.model

import kotlinx.serialization.Serializable

@Serializable
data class AttendanceEntry(
    val workerId: String,
    val dateKey: String, // yyyy-MM-dd
    val amount: WorkAmount,
    val note: String = ""
)
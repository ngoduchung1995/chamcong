package com.example.tthnggic.model

import kotlinx.serialization.Serializable

@Serializable
data class AppData(
    val workers: List<Worker> = emptyList(),
    val attendance: List<AttendanceEntry> = emptyList(),
    val projects: List<Project> = emptyList()
)
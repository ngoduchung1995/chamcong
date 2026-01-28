package com.example.tthnggic.model

import kotlinx.serialization.Serializable

@Serializable
data class Worker(
    val id: String,
    val fullName: String,
    val code: String,
    val team: String
)
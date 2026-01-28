package com.example.tthnggic.model

import kotlinx.serialization.Serializable

@Serializable
data class Project(
    val id: Long = 0L,
    val name: String,
    val address: String,
    val ownerName: String,
    val description: String
)
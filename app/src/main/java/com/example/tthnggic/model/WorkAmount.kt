package com.example.tthnggic.model

import kotlinx.serialization.Serializable

@Serializable
enum class WorkAmount(val value: Double) {
    ABSENT(0.0),
    HALF(0.5),
    PRESENT(1.0)
}

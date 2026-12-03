package com.example.shared.data.models

data class PointWithTime (
    val point: Point,
    val timestamp: Long,
    val pressure: Float? = null
)
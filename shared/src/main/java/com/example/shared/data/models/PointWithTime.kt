package com.example.shared.data.models

data class PointWithTime (
    val point: Point,
    val timeReached: Float,
    val pressure: Float? = null
)
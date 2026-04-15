package com.example.ecologiactividad.model

data class EcoActivity(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val category: String,
    val impact: Double,
    val date: String = "Hoy"
)

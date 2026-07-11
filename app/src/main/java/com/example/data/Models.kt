package com.example.data

data class Specialty(
    val id: String,
    val name: String,
    val description: String,
    val iconName: String // E.g., "favorite" for heart, etc.
)

data class Doctor(
    val id: String,
    val name: String,
    val title: String,
    val specialtyId: String,
    val specialtyName: String,
    val experience: Int,
    val availability: List<String>,
    val imageResName: String,
    val rating: Float = 4.8f,
    val price: Int = 100
)

data class HealthTip(
    val id: String,
    val title: String,
    val category: String,
    val content: String,
    val iconName: String,
    val readTime: String
)

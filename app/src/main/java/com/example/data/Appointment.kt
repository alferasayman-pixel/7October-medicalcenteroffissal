package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientName: String,
    val phoneNumber: String,
    val age: Int,
    val department: String,
    val doctorName: String,
    val date: String,
    val timeSlot: String,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

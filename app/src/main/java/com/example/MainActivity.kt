package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.AppDatabase
import com.example.data.MedicalRepository
import com.example.ui.MedicalAppContainer
import com.example.ui.theme.MedicalTheme
import com.example.viewmodel.MedicalViewModel
import com.example.viewmodel.MedicalViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database, DAOs, and repository layer
        val database = AppDatabase.getDatabase(this)
        val repository = MedicalRepository(database.appointmentDao())

        // Obtain ViewModel instance utilizing factory pattern
        val factory = MedicalViewModelFactory(application, repository)
        val viewModel: MedicalViewModel by viewModels { factory }

        setContent {
            MedicalTheme {
                MedicalAppContainer(viewModel = viewModel)
            }
        }
    }
}


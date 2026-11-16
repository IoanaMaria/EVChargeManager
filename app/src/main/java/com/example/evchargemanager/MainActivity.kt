package com.example.evchargemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.evchargemanager.ui.screens.ChargingScreen
import androidx.lifecycle.ViewModelProvider
import com.example.evchargemanager.repository.EVChargingRepository
import com.example.evchargemanager.ui.theme.EVChargeManagerTheme
import com.example.evchargemanager.viewmodel.ChargingViewModelFactory
import com.example.evchargemanager.viewmodel.EVChargingViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 1. Create the repository
        val repository = EVChargingRepository()

        // 2. Create the factory and provide the repository
        val factory = ChargingViewModelFactory(repository)

        // 3. Ask Android to create or retrieve the ViewModel
        val viewModel = ViewModelProvider(this, factory)
            .get(EVChargingViewModel::class.java)

        // 4. Display the Charging screen
        setContent {
            EVChargeManagerTheme {
                ChargingScreen(viewModel = viewModel)
            }
        }
    }
}
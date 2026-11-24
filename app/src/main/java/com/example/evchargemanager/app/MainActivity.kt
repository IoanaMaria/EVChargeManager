package com.example.evchargemanager.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.evchargemanager.ui.charging.ChargingScreen
import com.example.evchargemanager.ui.theme.EVChargeManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EVChargeManagerTheme {
                ChargingScreen()
            }
        }
    }
}
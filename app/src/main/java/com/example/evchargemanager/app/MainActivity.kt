package com.example.evchargemanager.app

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.example.evchargemanager.car.CarConnection
import com.example.evchargemanager.ui.charging.ChargingScreen
import com.example.evchargemanager.ui.theme.EVChargeManagerTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

class MainActivity : ComponentActivity() {

    private val carPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            // Subscriptions that failed for lack of permission are retried now.
            (application as EvChargeApplication).container.carConnection?.onPermissionsChanged()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestCarPermissions()

        setContent {
            val base = LocalDensity.current
            // Scales every dp and sp in the app by 1.3, without touching the system density
            CompositionLocalProvider(
                LocalDensity provides Density(base.density * 1.3f, base.fontScale)
            ) {
                EVChargeManagerTheme {
                    ChargingScreen()
                }
            }
        }
    }

    private fun requestCarPermissions() {
        if (!packageManager.hasSystemFeature(PackageManager.FEATURE_AUTOMOTIVE)) return

        val missing = CarConnection.RUNTIME_PERMISSIONS.filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            carPermissionLauncher.launch(missing.toTypedArray())
        }
    }
}

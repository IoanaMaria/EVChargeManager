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
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.example.evchargemanager.kuksa.KuksaConnectionState
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.evchargemanager.kuksa.VssPaths
import com.example.evchargemanager.kuksa.KuksaEnergySource
import com.example.evchargemanager.kuksa.dto.KuksaWriteValue
import kotlinx.coroutines.flow.first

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
    /*
        lifecycleScope.launch {
            val connection = (application as EvChargeApplication).container.kuksaConnection
            connection.connect()
            KuksaEnergySource(connection).readings().collect {
                Log.d("KuksaTest", it.toString())
            }
        }
        /*
*/
        lifecycleScope.launch(Dispatchers.IO) {
            val connection = (application as EvChargeApplication).container.kuksaConnection
            connection.state.first { it is KuksaConnectionState.Connected }
            val client = connection.client
            val limit = VssPaths.CHARGE_LIMIT

            Log.d("KuksaTest", "getValues: ${client.getValues(listOf(limit, VssPaths.CURRENT_POWER))}")
            Log.d("KuksaTest", "actuate:   ${runCatching { client.actuate(limit, KuksaWriteValue.Uint32(70)) }}")
            Log.d("KuksaTest", "publish:   ${runCatching { client.publishValue(limit, KuksaWriteValue.Uint32(70)) }}")
            Log.d("KuksaTest", "after:     ${client.getValues(listOf(limit))}")
        }
*/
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

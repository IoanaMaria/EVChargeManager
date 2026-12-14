package com.example.evchargemanager.kuksa

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

/** Where the databroker is. 10.0.2.2 is how the Android emulator reaches your computer. */
data class KuksaConfig(
    val host: String = "10.0.2.2",
    val port: Int = 55555
)

sealed interface KuksaConnectionState {
    data object Disconnected : KuksaConnectionState
    data object Connecting : KuksaConnectionState
    data class Connected(val serverInfo: String) : KuksaConnectionState
    data class Failed(val reason: String) : KuksaConnectionState
}

/**
 * Owns the one client of the app and says whether it is connected.
 * The sources that read signals take the client from here.
 */
class KuksaConnection(private val config: KuksaConfig = KuksaConfig()) {

    val client = KuksaValClient()

    private val _state = MutableStateFlow<KuksaConnectionState>(KuksaConnectionState.Disconnected)
    val state: StateFlow<KuksaConnectionState> = _state.asStateFlow()

    /** The client makes blocking network calls, so it runs on the IO dispatcher. */
    suspend fun connect() {
        _state.value = KuksaConnectionState.Connecting
        _state.value = try {
            val info = withContext(Dispatchers.IO) { client.connect(config.host, config.port) }
            KuksaConnectionState.Connected(info)
        } catch (e: CancellationException) {
            throw e   // a cancelled coroutine is not a connection failure
        } catch (e: Exception) {
            KuksaConnectionState.Failed(e.message ?: "Could not connect")
        }
    }

    /** Keeps trying until the databroker answers. */
    suspend fun connectWithRetry(retryDelayMs: Long = 3_000) {
        while (state.value !is KuksaConnectionState.Connected) {
            connect()
            if (state.value !is KuksaConnectionState.Connected) delay(retryDelayMs)
        }
    }

    fun disconnect() {
        client.close()
        _state.value = KuksaConnectionState.Disconnected
    }
}
package com.dynatools.sensor360.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager

/**
 * Battery and connectivity snapshot via [BatteryManager] and [ConnectivityManager].
 * These are polled (no continuous stream needed) and refreshed on a timer by the ViewModel.
 */
class SystemInfoSource(private val context: Context) {

    fun snapshot(): List<SensorReading> = listOf(
        batteryReading(),
        networkReading(),
    )

    private fun batteryReading(): SensorReading {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)

        val status: Intent? = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
        )
        val chargePlug = status?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
        val temperature = (status?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1) / 10.0
        val charging = chargePlug > 0

        return SensorReading(
            id = "system_battery",
            name = "Bateria",
            category = SensorCategory.SYSTEM,
            displayValue = if (level >= 0) "$level %" else "—",
            detail = buildString {
                append(if (charging) "Carregando" else "Descarregando")
                if (temperature > 0) append("  ·  ${temperature} °C")
            },
            unit = "%",
        )
    }

    private fun networkReading(): SensorReading {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }

        val type = when {
            caps == null -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Celular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Outra"
        }
        val down = caps?.linkDownstreamBandwidthKbps ?: 0

        return SensorReading(
            id = "system_network",
            name = "Rede",
            category = SensorCategory.SYSTEM,
            displayValue = type,
            detail = if (down > 0) "Downlink ~${down / 1000} Mbps" else "",
        )
    }
}

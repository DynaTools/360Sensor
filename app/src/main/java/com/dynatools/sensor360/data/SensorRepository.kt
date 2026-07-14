package com.dynatools.sensor360.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale

/**
 * Wraps [SensorManager]. Enumerates every physical sensor the device exposes and
 * turns their events into a live [Flow] of [SensorReading]s.
 *
 * This is the "coração curtíssimo" of the aggregator: `getSensorList(TYPE_ALL)`
 * discovers whatever the hardware has, and a single [SensorEventListener] fans the
 * events back out into our normalised model.
 */
class SensorRepository(context: Context) {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    /** All sensors the device reports, deduplicated to the default sensor per type. */
    val sensors: List<Sensor> =
        sensorManager.getSensorList(Sensor.TYPE_ALL)
            .distinctBy { it.type }
            .sortedBy { it.type }

    /** Static snapshot used to render rows before the first event arrives. */
    fun initialReadings(): List<SensorReading> = sensors.map { sensor ->
        SensorReading(
            id = "sensor_${sensor.type}",
            name = friendlyName(sensor),
            category = SensorCategory.fromSensorType(sensor.type),
            displayValue = "—",
            detail = sensor.vendor,
            unit = unitFor(sensor.type),
        )
    }

    /**
     * Emits a fresh [SensorReading] every time any registered sensor fires.
     * Registration/unregistration is tied to the flow's lifecycle.
     */
    fun readings(
        samplingPeriodUs: Int = SensorManager.SENSOR_DELAY_UI,
    ): Flow<SensorReading> = callbackFlow {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                trySend(event.toReading())
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { /* no-op */ }
        }

        sensors.forEach { sensor ->
            sensorManager.registerListener(listener, sensor, samplingPeriodUs)
        }

        awaitClose { sensorManager.unregisterListener(listener) }
    }

    private fun SensorEvent.toReading(): SensorReading {
        val type = sensor.type
        return SensorReading(
            id = "sensor_$type",
            name = friendlyName(sensor),
            category = SensorCategory.fromSensorType(type),
            displayValue = formatValue(type, values),
            detail = buildString {
                append(sensor.vendor)
                if (values.size > 1) {
                    append("  ·  ")
                    append(values.take(3).joinToString(", ") { fmt(it) })
                }
            },
            rawValues = values.copyOf(),
            unit = unitFor(type),
        )
    }

    /** Human-readable value string, formatted per sensor type. */
    private fun formatValue(type: Int, values: FloatArray): String {
        if (values.isEmpty()) return "—"
        val v = values[0]
        return when (type) {
            Sensor.TYPE_LIGHT -> "${v.toInt()} lux"
            Sensor.TYPE_PRESSURE -> "${fmt(v)} hPa"
            Sensor.TYPE_PROXIMITY -> "${fmt(v)} cm"
            Sensor.TYPE_AMBIENT_TEMPERATURE,
            Sensor.TYPE_TEMPERATURE -> "${fmt(v)} °C"
            Sensor.TYPE_RELATIVE_HUMIDITY -> "${fmt(v)} %"
            Sensor.TYPE_STEP_COUNTER -> "${v.toInt()} passos"

            Sensor.TYPE_ACCELEROMETER,
            Sensor.TYPE_LINEAR_ACCELERATION,
            Sensor.TYPE_GRAVITY -> "${fmt(magnitude(values))} m/s²"

            Sensor.TYPE_GYROSCOPE,
            Sensor.TYPE_GYROSCOPE_UNCALIBRATED -> "${fmt(magnitude(values))} rad/s"

            Sensor.TYPE_MAGNETIC_FIELD,
            Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED -> "${fmt(magnitude(values))} µT"

            else -> fmt(v)
        }
    }

    private fun magnitude(values: FloatArray): Float {
        var sum = 0.0
        for (i in 0 until minOf(values.size, 3)) sum += values[i] * values[i]
        return Math.sqrt(sum).toFloat()
    }

    private fun unitFor(type: Int): String = when (type) {
        Sensor.TYPE_LIGHT -> "lux"
        Sensor.TYPE_PRESSURE -> "hPa"
        Sensor.TYPE_PROXIMITY -> "cm"
        Sensor.TYPE_AMBIENT_TEMPERATURE, Sensor.TYPE_TEMPERATURE -> "°C"
        Sensor.TYPE_RELATIVE_HUMIDITY -> "%"
        Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_LINEAR_ACCELERATION,
        Sensor.TYPE_GRAVITY -> "m/s²"
        Sensor.TYPE_GYROSCOPE -> "rad/s"
        Sensor.TYPE_MAGNETIC_FIELD -> "µT"
        else -> ""
    }

    private fun friendlyName(sensor: Sensor): String =
        sensor.name.ifBlank { "Sensor tipo ${sensor.type}" }

    private fun fmt(f: Float): String = String.format(Locale.US, "%.2f", f)
}

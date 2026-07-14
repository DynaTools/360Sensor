package com.dynatools.sensor360.data

import android.hardware.Sensor

/**
 * A single live reading coming from any source (physical sensor, mic, GPS, system).
 *
 * We normalise every source into the same shape so the UI can render them uniformly,
 * regardless of whether the value came from [android.hardware.SensorManager],
 * [android.media.AudioRecord], the fused location provider or a system service.
 */
data class SensorReading(
    val id: String,
    val name: String,
    val category: SensorCategory,
    /** Primary formatted value, e.g. "512 lux" or "-38.4 dB". */
    val displayValue: String,
    /** Extra detail line, e.g. vendor, axes, accuracy. */
    val detail: String = "",
    /** Raw axis values when applicable (accelerometer x/y/z, etc.). Empty otherwise. */
    val rawValues: FloatArray = FloatArray(0),
    val unit: String = "",
    val available: Boolean = true,
) {
    // data class with a FloatArray needs explicit equals/hashCode.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SensorReading) return false
        return id == other.id &&
            displayValue == other.displayValue &&
            detail == other.detail &&
            available == other.available &&
            rawValues.contentEquals(other.rawValues)
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + displayValue.hashCode()
        result = 31 * result + detail.hashCode()
        result = 31 * result + available.hashCode()
        result = 31 * result + rawValues.contentHashCode()
        return result
    }
}

enum class SensorCategory(val label: String) {
    MOTION("Movimento"),
    POSITION("Posição"),
    ENVIRONMENT("Ambiente"),
    AUDIO("Áudio"),
    LOCATION("Localização"),
    SYSTEM("Sistema"),
    OTHER("Outros");

    companion object {
        /** Map an Android [Sensor] type to one of our display categories. */
        fun fromSensorType(type: Int): SensorCategory = when (type) {
            Sensor.TYPE_ACCELEROMETER,
            Sensor.TYPE_LINEAR_ACCELERATION,
            Sensor.TYPE_GYROSCOPE,
            Sensor.TYPE_GYROSCOPE_UNCALIBRATED,
            Sensor.TYPE_GRAVITY,
            Sensor.TYPE_SIGNIFICANT_MOTION,
            Sensor.TYPE_STEP_COUNTER,
            Sensor.TYPE_STEP_DETECTOR,
            Sensor.TYPE_ACCELEROMETER_UNCALIBRATED -> MOTION

            Sensor.TYPE_MAGNETIC_FIELD,
            Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED,
            Sensor.TYPE_ORIENTATION,
            Sensor.TYPE_ROTATION_VECTOR,
            Sensor.TYPE_GAME_ROTATION_VECTOR,
            Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> POSITION

            Sensor.TYPE_LIGHT,
            Sensor.TYPE_PROXIMITY,
            Sensor.TYPE_PRESSURE,
            Sensor.TYPE_AMBIENT_TEMPERATURE,
            Sensor.TYPE_RELATIVE_HUMIDITY,
            Sensor.TYPE_TEMPERATURE -> ENVIRONMENT

            else -> OTHER
        }
    }
}

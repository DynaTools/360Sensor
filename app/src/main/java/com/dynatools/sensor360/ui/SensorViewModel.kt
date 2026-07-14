package com.dynatools.sensor360.ui

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dynatools.sensor360.data.AudioNoiseMeter
import com.dynatools.sensor360.data.LocationSource
import com.dynatools.sensor360.data.SensorCategory
import com.dynatools.sensor360.data.SensorReading
import com.dynatools.sensor360.data.SensorRepository
import com.dynatools.sensor360.data.SystemInfoSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Central aggregator. Merges every source (physical sensors, mic, GPS, system) into a
 * single ordered map of [SensorReading]s that the UI observes as one [StateFlow].
 */
class SensorViewModel(app: Application) : AndroidViewModel(app) {

    private val sensorRepo = SensorRepository(app)
    private val noiseMeter = AudioNoiseMeter()
    private val locationSource = LocationSource(app)
    private val systemInfo = SystemInfoSource(app)

    // Keyed by reading id so updates replace in place while preserving order.
    private val readings = LinkedHashMap<String, SensorReading>()

    private val _state = MutableStateFlow(SensorUiState())
    val state: StateFlow<SensorUiState> = _state.asStateFlow()

    private var audioJob: Job? = null
    private var locationJob: Job? = null

    init {
        // Seed with the static list of every discovered sensor.
        sensorRepo.initialReadings().forEach { readings[it.id] = it }
        publish()

        // Live physical-sensor stream.
        viewModelScope.launch {
            sensorRepo.readings().catch { /* ignore transient sensor errors */ }
                .collect { upsert(it) }
        }

        // Periodic system info (battery / network).
        viewModelScope.launch {
            while (true) {
                systemInfo.snapshot().forEach { upsert(it) }
                delay(2_000)
            }
        }
    }

    /** Called after RECORD_AUDIO is granted. */
    @android.annotation.SuppressLint("MissingPermission")
    fun startAudio() {
        if (audioJob?.isActive == true) return
        audioJob = viewModelScope.launch {
            noiseMeter.levels()
                .catch { upsert(audioReading(null, error = true)) }
                .collect { db -> upsert(audioReading(db)) }
        }
    }

    /** Called after a location permission is granted. */
    @android.annotation.SuppressLint("MissingPermission")
    fun startLocation() {
        if (locationJob?.isActive == true) return
        locationJob = viewModelScope.launch {
            locationSource.updates()
                .catch { upsert(locationReading(null, error = true)) }
                .collect { loc -> upsert(locationReading(loc)) }
        }
    }

    private fun audioReading(db: Double?, error: Boolean = false) = SensorReading(
        id = "audio_mic",
        name = "Microfone (ruído)",
        category = SensorCategory.AUDIO,
        displayValue = when {
            error -> "Erro"
            db == null -> "—"
            else -> "${String.format(Locale.US, "%.1f", db)} dBFS"
        },
        detail = if (db != null && !error) "Nível relativo (0 dBFS = máximo)" else "",
        unit = "dBFS",
        available = !error,
    )

    private fun locationReading(loc: Location?, error: Boolean = false) = SensorReading(
        id = "location_gps",
        name = "GPS",
        category = SensorCategory.LOCATION,
        displayValue = when {
            error -> "Erro"
            loc == null -> "—"
            else -> String.format(Locale.US, "%.5f, %.5f", loc.latitude, loc.longitude)
        },
        detail = if (loc != null && !error) buildString {
            append("Alt ${String.format(Locale.US, "%.0f", loc.altitude)} m")
            append("  ·  ")
            append("Vel ${String.format(Locale.US, "%.1f", loc.speed)} m/s")
            append("  ·  ")
            append("±${String.format(Locale.US, "%.0f", loc.accuracy)} m")
        } else "",
        available = !error,
    )

    private fun upsert(reading: SensorReading) {
        readings[reading.id] = reading
        publish()
    }

    private fun publish() {
        val grouped = readings.values
            .groupBy { it.category }
            .toSortedMap(compareBy { it.ordinal })
        _state.value = SensorUiState(
            groups = grouped,
            totalSensors = sensorRepo.sensors.size,
        )
    }
}

data class SensorUiState(
    val groups: Map<SensorCategory, List<SensorReading>> = emptyMap(),
    val totalSensors: Int = 0,
)

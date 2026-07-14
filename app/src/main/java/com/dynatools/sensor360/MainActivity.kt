package com.dynatools.sensor360

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynatools.sensor360.ui.SensorScreen
import com.dynatools.sensor360.ui.SensorViewModel
import com.dynatools.sensor360.ui.theme.Sensor360Theme

/**
 * Single-activity host. Requests the runtime permissions the aggregator needs
 * (microphone + location) and hands control to the Compose UI, which observes the
 * [SensorViewModel]'s aggregated state.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: SensorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Sensor360Theme {
                // Multi-permission launcher: mic + location, requested together.
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { result ->
                    if (result[Manifest.permission.RECORD_AUDIO] == true) {
                        viewModel.startAudio()
                    }
                    val fine = result[Manifest.permission.ACCESS_FINE_LOCATION] == true
                    val coarse = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    if (fine || coarse) {
                        viewModel.startLocation()
                    }
                }

                // Request once when the screen first composes.
                LaunchedEffect(Unit) {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.RECORD_AUDIO,
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                        )
                    )
                }

                val state by viewModel.state.collectAsStateWithLifecycle()
                SensorScreen(state = state)
            }
        }
    }
}

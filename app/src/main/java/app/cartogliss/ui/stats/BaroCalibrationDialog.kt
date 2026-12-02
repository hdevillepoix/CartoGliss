package app.cartogliss.ui.stats

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.cartogliss.geo.Units
import app.cartogliss.location.Baro
import app.cartogliss.settings.BaroCalibration
import app.cartogliss.settings.DistanceUnit
import java.util.Locale

/**
 * Calibrate the barometric altitude (#6): match the current GPS altitude, or type a known altitude.
 * Either way the sea-level reference pressure is worked out from the current pressure [hpa].
 * [onSet] with null resets to the standard 1013.25 hPa.
 */
@Composable
fun BaroCalibrationDialog(
    hpa: Double,
    gpsAltitudeM: Double?,
    distanceUnit: DistanceUnit,
    calibrated: Boolean,
    onSet: (BaroCalibration?) -> Unit,
    onDismiss: () -> Unit,
) {
    val feet = distanceUnit == DistanceUnit.MILES
    val unitLabel = if (feet) "ft" else "m"
    var text by remember { mutableStateOf("") }
    val enteredM = text.trim().replace(',', '.').toDoubleOrNull()?.let { if (feet) it * Units.M_PER_FOOT else it }
        ?.takeIf { it in -500.0..9000.0 }

    fun set(altitudeM: Double) {
        onSet(BaroCalibration(Baro.seaLevelPressure(hpa, altitudeM), System.currentTimeMillis()))
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Calibrate barometric altitude") },
        text = {
            Column {
                Text(
                    "Air pressure changes with the weather, so recalibrate from time to time. " +
                        String.format(Locale.ROOT, "Pressure now: %.1f hPa.", hpa),
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedButton(
                    onClick = { gpsAltitudeM?.let(::set) },
                    enabled = gpsAltitudeM != null,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                ) {
                    Text(gpsAltitudeM?.let { "Use GPS altitude (${Units.altitude(it, distanceUnit)})" } ?: "Use GPS altitude (no recent fix)")
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Known altitude ($unitLabel)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = text.isNotBlank() && enteredM == null,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                )
                if (calibrated) {
                    TextButton(onClick = { onSet(null); onDismiss() }, modifier = Modifier.padding(top = 4.dp)) {
                        Text("Reset to standard (1013.25 hPa)")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { enteredM?.let(::set) }, enabled = enteredM != null) { Text("Set altitude") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

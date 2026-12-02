package app.cartogliss.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import app.cartogliss.geo.Coords

/** "Share link" (Google Maps link via the share sheet) and "Copy lat,long" (clipboard) for a position. */
@Composable
fun SharePositionButtons(lat: Double, lon: Double, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Row(modifier) {
        TextButton(onClick = { shareMapsLink(context, lat, lon) }) { Text("Share map link") }
        TextButton(onClick = { copyCoordinates(context, lat, lon) }) { Text("Copy lat,long") }
    }
}

fun shareMapsLink(context: Context, lat: Double, lon: Double) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, Coords.googleMapsUrl(lat, lon))
    }
    context.startActivity(Intent.createChooser(send, "Share position"))
}

fun copyCoordinates(context: Context, lat: Double, lon: Double) {
    val text = Coords.plain(lat, lon)
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Coordinates", text))
    // Android 13+ shows its own confirmation.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) Toast.makeText(context, "Copied $text", Toast.LENGTH_SHORT).show()
}

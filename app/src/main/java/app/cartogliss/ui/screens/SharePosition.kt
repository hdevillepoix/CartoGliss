package app.cartogliss.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.cartogliss.geo.Coords

/**
 * Share (Google Maps link via the share sheet) and copy ("lat,lon" to the clipboard) for a position,
 * stacked so they sit to the right of the latitude/longitude lines.
 */
@Composable
fun SharePositionButtons(lat: Double, lon: Double, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        TextButton(
            onClick = { shareMapsLink(context, lat, lon) },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("GMaps", modifier = Modifier.padding(start = 6.dp))
        }
        IconButton(onClick = { copyCoordinates(context, lat, lon) }) {
            Icon(CopyIcon, contentDescription = "Copy lat,long")
        }
    }
}

/** Material "content copy" glyph (not in material-icons-core). */
private val CopyIcon: ImageVector = ImageVector.Builder("Copy", 24.dp, 24.dp, 24f, 24f).addPath(
    pathData = addPathNodes(
        "M16,1L4,1c-1.1,0 -2,0.9 -2,2v14h2L4,3h12L16,1zM19,5L8,5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h11c1.1,0 2,-0.9 2,-2L21,7c0,-1.1 -0.9,-2 -2,-2zM19,21L8,21L8,7h11v14z",
    ),
    fill = SolidColor(Color.Black),
).build()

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

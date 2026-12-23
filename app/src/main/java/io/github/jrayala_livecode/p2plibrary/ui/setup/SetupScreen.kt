package io.github.jrayala_livecode.p2plibrary.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

const val SECURITY_WARNING =
    "The server has no password. Use it on your home network or a VPN such as Tailscale. " +
        "Never open it to the internet."

@Composable
fun SetupScreen(
    state: SetupState,
    onEdit: (String) -> Unit,
    onTest: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "Connect to your server",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(SECURITY_WARNING, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = state.address,
            onValueChange = onEdit,
            label = { Text("Server address") },
            placeholder = { Text("computer-name:8787") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Server address" },
        )
        if (state.publicWarning) {
            Text(
                "This looks like a public address without encryption. Anyone on the way can see " +
                    "and control your server. Use a VPN address or https.",
                color = MaterialTheme.colorScheme.error,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onTest, enabled = !state.testing) { Text("Test connection") }
            Button(onClick = onSave, enabled = !state.testing) { Text("Save") }
        }
        if (state.testing) {
            CircularProgressIndicator(Modifier.semantics { contentDescription = "Testing connection" })
        }
        state.message?.let {
            Text(
                it,
                color = if (state.success) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

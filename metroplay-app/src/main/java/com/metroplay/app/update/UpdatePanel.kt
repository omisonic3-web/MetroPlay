package com.metroplay.app.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.metroplay.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun UpdatePanel() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var release by remember { mutableStateOf<MetroPlayRelease?>(null) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Verificăm actualizările disponibile…") }

    suspend fun checkForUpdates() {
        busy = true
        message = "Se verifică versiunea publicată pe GitHub…"
        try {
            release = withContext(Dispatchers.IO) { UpdateService.check() }
            downloadedApk = null
            message = if (release == null) {
                "Ai instalată cea mai recentă versiune publicată."
            } else {
                "Este disponibilă versiunea ${release!!.versionName}."
            }
        } catch (error: Exception) {
            message = "Verificarea nu a reușit. Verifică conexiunea și încearcă din nou."
        } finally {
            busy = false
        }
    }

    LaunchedEffect(Unit) { checkForUpdates() }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF142B3D),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Actualizări", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text(
                "Versiunea instalată: ${BuildConfig.VERSION_NAME}",
                color = Color(0xFF9FB2C2),
                style = MaterialTheme.typography.bodySmall,
            )
            Text(message, color = Color(0xFFD4E1EA), style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    enabled = !busy,
                    onClick = {
                        scope.launch {
                            if (downloadedApk != null && downloadedApk!!.exists()) {
                                message = UpdateService.install(context, downloadedApk!!)
                            } else if (release != null) {
                                busy = true
                                message = "Se descarcă și se verifică pachetul…"
                                try {
                                    downloadedApk = withContext(Dispatchers.IO) {
                                        UpdateService.downloadAndVerify(context, release!!)
                                    }
                                    message = "Pachet verificat. Poți continua instalarea."
                                } catch (error: Exception) {
                                    message = error.message ?: "Descărcarea actualizării a eșuat."
                                } finally {
                                    busy = false
                                }
                            } else {
                                checkForUpdates()
                            }
                        }
                    },
                ) {
                    if (busy) CircularProgressIndicator()
                    else Text(
                        when {
                            downloadedApk != null -> "Instalează"
                            release != null -> "Descarcă actualizarea"
                            else -> "Verifică din nou"
                        }
                    )
                }
            }
        }
    }
}

package net.kravos.weather.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import net.kravos.weather.update.UpdateState
import net.kravos.weather.update.Updater

/** Thin banner shown over the content when a newer build is available. */
@Composable
fun UpdateBanner(updater: Updater, modifier: Modifier = Modifier) {
    val st by updater.state.collectAsState()
    val ctx = LocalContext.current
    val show = st is UpdateState.Available || st is UpdateState.Downloading || st is UpdateState.Ready
    if (!show) return
    Surface(modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primaryContainer, tonalElevation = 3.dp) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                when (val s = st) {
                    is UpdateState.Available -> Text("Nova verzija ${s.info.version}", style = MaterialTheme.typography.bodyMedium)
                    is UpdateState.Downloading -> {
                        Text("Preuzimam ${s.info.version}…", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(progress = { s.progress }, Modifier.fillMaxWidth().padding(top = 4.dp))
                    }
                    is UpdateState.Ready -> Text("Verzija ${s.info.version} je spremna", style = MaterialTheme.typography.bodyMedium)
                    else -> {}
                }
            }
            when (st) {
                is UpdateState.Available -> Button(onClick = { updater.download() }) { Text("Preuzmi") }
                is UpdateState.Ready -> Button(onClick = { updater.install(ctx) }) { Text("Instaliraj") }
                else -> {}
            }
        }
    }
}

/** Settings section body: current version, manual check, download/install. */
@Composable
fun UpdateSection(updater: Updater) {
    val st by updater.state.collectAsState()
    val ctx = LocalContext.current
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Trenutna verzija ${updater.currentVersion}", style = MaterialTheme.typography.bodyMedium)
        val line = when (val s = st) {
            UpdateState.Idle -> ""
            UpdateState.Checking -> "Proveravam…"
            UpdateState.UpToDate -> "Imaš najnoviju verziju."
            is UpdateState.Available -> "Dostupna je verzija ${s.info.version}."
            is UpdateState.Downloading -> "Preuzimam ${s.info.version}… ${(s.progress * 100).toInt()}%"
            is UpdateState.Ready -> "Verzija ${s.info.version} je preuzeta i spremna za instalaciju."
            is UpdateState.Failed -> s.message
        }
        if (line.isNotEmpty()) Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        when (st) {
            is UpdateState.Available -> Button(onClick = { updater.download() }) { Text("Preuzmi ažuriranje") }
            is UpdateState.Ready -> Button(onClick = { updater.install(ctx) }) { Text("Instaliraj") }
            is UpdateState.Checking, is UpdateState.Downloading -> {}
            else -> OutlinedButton(onClick = { updater.check(force = true) }) { Text("Proveri ažuriranja") }
        }
    }
}

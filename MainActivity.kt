package de.ares.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.work.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AresScheduler.schedule(this)
        setContent { AresApp() }
    }
}

@Composable
private fun AresApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("ares_local", 0) }
    var refresh by remember { mutableIntStateOf(0) }
    var taskText by remember { mutableStateOf("") }
    val progress = prefs.getInt("progress", 12)
    val lastCheck = prefs.getLong("last_check", 0L)
    val tasks = remember(refresh) { prefs.getStringSet("tasks", emptySet())?.toList()?.sorted() ?: emptyList() }
    val logs = remember(refresh) { prefs.getString("logs", "ARES Mobile wurde initialisiert.")!!.lines().filter { it.isNotBlank() } }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF55D6A5), secondary = Color(0xFF8BB8FF),
        background = Color(0xFF0D1117), surface = Color(0xFF171E27)
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Text("ARES MOBILE", style = MaterialTheme.typography.labelLarge, color = Color(0xFF55D6A5))
                    Text("Deine lokale ARES-Zentrale", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text("Version 0.1.0 · Local mode", color = Color.LightGray)
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171E27)), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Projektfortschritt", color = Color.White)
                                Text("$progress%", color = Color(0xFF55D6A5), style = MaterialTheme.typography.headlineMedium)
                            }
                            LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth().height(9.dp), color = Color(0xFF55D6A5), trackColor = Color(0xFF303A46))
                            Text("Lokaler Platzhalterwert – wird nicht automatisch aus ChatGPT-Projektdaten übernommen.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171E27))) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Systemstatus", color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Text("Betriebsmodus: lokal auf diesem Gerät", color = Color.LightGray)
                            Text("Letzte lokale Prüfung: ${if (lastCheck == 0L) "Noch nicht ausgeführt" else formatTime(lastCheck)}", color = Color.LightGray)
                            Button(onClick = {
                                AresWorker.runOnce(context)
                                refresh++
                            }, modifier = Modifier.fillMaxWidth()) { Text("Jetzt lokal prüfen") }
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171E27))) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Lokale Aufgaben", color = Color.White, style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(value = taskText, onValueChange = { taskText = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Neue Aufgabe") }, singleLine = true)
                            Button(onClick = {
                                val clean = taskText.trim()
                                if (clean.isNotEmpty()) {
                                    val updated = (prefs.getStringSet("tasks", emptySet()) ?: emptySet()).toMutableSet()
                                    updated.add(clean)
                                    prefs.edit().putStringSet("tasks", updated).apply()
                                    appendLog(prefs, "Aufgabe hinzugefügt: $clean")
                                    taskText = ""
                                    refresh++
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Aufgabe speichern") }
                            if (tasks.isEmpty()) Text("Noch keine Aufgaben gespeichert.", color = Color.LightGray)
                        }
                    }
                }
                items(tasks) { task ->
                    Row(Modifier.fillMaxWidth().background(Color(0xFF171E27), RoundedCornerShape(10.dp)).padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(task, color = Color.White, modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            val updated = (prefs.getStringSet("tasks", emptySet()) ?: emptySet()).toMutableSet()
                            updated.remove(task)
                            prefs.edit().putStringSet("tasks", updated).apply()
                            appendLog(prefs, "Aufgabe erledigt: $task")
                            refresh++
                        }) { Text("Erledigt") }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171E27))) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Aktivitätsprotokoll", color = Color.White, style = MaterialTheme.typography.titleMedium)
                            logs.takeLast(8).reversed().forEach { Text("• $it", color = Color.LightGray, style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
                item { Text("Hinweis: Hintergrundprüfungen laufen über Android WorkManager. Android garantiert dabei kein exaktes 5-Minuten-Intervall; periodische Jobs haben mindestens 15 Minuten Abstand.", color = Color.Gray, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

internal fun formatTime(time: Long): String = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY).format(Date(time))
internal fun appendLog(prefs: android.content.SharedPreferences, message: String) {
    val old = prefs.getString("logs", "") ?: ""
    val line = "${formatTime(System.currentTimeMillis())} – $message"
    prefs.edit().putString("logs", (old.lines() + line).takeLast(40).joinToString("\n")).apply()
}

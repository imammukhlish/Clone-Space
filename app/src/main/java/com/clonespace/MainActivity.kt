package com.clonespace

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.UUID

data class ImportedApk(
    val id: String = UUID.randomUUID().toString(),
    val uri: Uri,
    val name: String,
    val packageName: String,
    val versionName: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CloneSpaceScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CloneSpaceScreen() {
    val context = LocalContext.current
    val pm = context.packageManager
    val imported = remember { mutableStateListOf<ImportedApk>() }
    var message by remember { mutableStateOf("Virtualization runtime belum terpasang.") }

    val apkPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) { }
            val temp = java.io.File(context.cacheDir, "inspect-${System.currentTimeMillis()}.apk")
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
                @Suppress("DEPRECATION")
                val info = pm.getPackageArchiveInfo(
                    temp.absolutePath,
                    PackageManager.GET_ACTIVITIES or PackageManager.GET_META_DATA
                )
                val pkg = info?.packageName
                if (info != null && pkg != null) {
                    val label = info.applicationInfo?.loadLabel(pm)?.toString()
                        ?: pkg
                    imported.add(
                        ImportedApk(
                            uri = uri,
                            name = label,
                            packageName = pkg,
                            versionName = info.versionName ?: "unknown"
                        )
                    )
                    message = "APK berhasil dibaca. Belum dijalankan sebagai clone."
                } else {
                    message = "File tidak dikenali sebagai APK yang valid."
                }
            } catch (e: Exception) {
                message = "Gagal membaca APK: ${e.message ?: "unknown error"}"
            } finally {
                temp.delete()
            }
        }
    }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("CloneSpace", fontWeight = FontWeight.Bold)
                            Text("Virtual Android App Manager", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { apkPicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream")) },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Import APK") }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("MVP 0.1 · APK Import", fontWeight = FontWeight.Bold)
                            Text("Impor APK dan baca metadata paket. Virtual execution akan diaktifkan setelah engine terintegrasi.")
                            Text(message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Apps, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Imported applications (${imported.size})", fontWeight = FontWeight.SemiBold)
                    }
                }
                if (imported.isEmpty()) {
                    item {
                        Card {
                            Column(
                                Modifier.fillMaxWidth().padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Apps, null, modifier = Modifier.size(42.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Text("Belum ada APK")
                                Text("Tekan Import APK untuk memilih file.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                items(imported, key = { it.id }) { app ->
                    Card {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(app.name, fontWeight = FontWeight.Bold)
                            Text(app.packageName, style = MaterialTheme.typography.bodySmall)
                            Text("Version: ${app.versionName}", style = MaterialTheme.typography.labelSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { message = "Clone belum dibuat: runtime virtual belum terintegrasi." },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Add, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Create clone")
                                }
                                IconButton(onClick = {
                                    imported.remove(app)
                                    message = "Item dihapus dari daftar impor."
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove import")
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        "Catatan: tombol Create clone belum membuat instance virtual. CloneSpace tidak akan memasang APK secara normal sebagai pengganti virtualisasi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
}

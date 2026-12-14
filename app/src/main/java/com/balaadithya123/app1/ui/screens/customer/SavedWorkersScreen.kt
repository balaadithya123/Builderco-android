package com.balaadithya123.app1.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.local.PersistedAppData
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedWorkersScreen(
    data: PersistedAppData,
    onBack: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onRemoveSaved: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val savedPairs = remember(data.savedWorkers, data.workers) {
        data.savedWorkers.mapNotNull { entry ->
            data.workers.find { it.id == entry.workerId }?.let { entry to it }
        }
    }
    val recentWorkers = remember(data.recentlyViewedIds, data.workers) {
        data.recentlyViewedIds.mapNotNull { id -> data.workers.find { it.id == id } }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("My Saved Circle", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                        Text("Trusted pros & personal job notes", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("saved_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (savedPairs.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(34.dp))
                            Text("No saved professionals yet", fontWeight = FontWeight.Bold)
                            Text("Tap the bookmark icon on any worker profile to pin them with private notes.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(savedPairs, key = { it.first.workerId }) { (entry, w) ->
                    var note by remember(entry.personalNote, w.id) { mutableStateOf(entry.personalNote) }
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenWorkerProfile(w.id) },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("${w.category} • ${w.locality} • ${w.rating}★", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onRemoveSaved(w.id) }) {
                                    Icon(Icons.Rounded.BookmarkRemove, contentDescription = "Remove from circle", tint = DangerRose)
                                }
                            }
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { Text("Personal note") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onUpdateNote(w.id, note) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) { Text("Save Note") }
                                IconButton(onClick = { IntentActions.dialWorker(context, w.phone) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Rounded.Phone, contentDescription = "Call", tint = BrandOrange)
                                }
                                IconButton(onClick = { IntentActions.openWhatsApp(context, w.phone, "Hi ${w.name}, reaching out from my Builderco Circle.") }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp", tint = WhatsAppGreen)
                                }
                            }
                        }
                    }
                }
            }

            if (recentWorkers.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Recently Viewed Pros", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                items(recentWorkers, key = { "rec-${it.id}" }) { w ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenWorkerProfile(w.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(w.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${w.category} • ${w.locality}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

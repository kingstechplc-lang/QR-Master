package com.qrmaster.app.ui.screens.history

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.qrmaster.app.data.model.QRHistoryItem
import com.qrmaster.app.ui.components.*
import com.qrmaster.app.ui.theme.*
import com.qrmaster.app.util.HistoryExporter
import com.qrmaster.app.util.QRTypeHelper
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val history by viewModel.history.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    GradientBackground {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Header
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "History",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${history.size} items",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF888899)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (history.isNotEmpty()) {
                            IconBubble(
                                icon = Icons.Filled.IosShare,
                                contentDescription = "Export",
                                onClick = { showExportDialog = true },
                                color = AccentGradient1
                            )
                            IconBubble(
                                icon = Icons.Filled.DeleteSweep,
                                contentDescription = "Clear All",
                                onClick = { showClearDialog = true },
                                color = ErrorColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tabs
                GlassCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        listOf("All", "Favorites").forEachIndexed { index, title ->
                            val isSelected = selectedTab == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) AccentGradient1.copy(alpha = 0.2f)
                                        else Color.Transparent
                                    )
                                    .clickable { selectedTab = index }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    color = if (isSelected) AccentGradient1 else Color(0xFF888899),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // List
            val items = if (selectedTab == 0) history else favorites

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (selectedTab == 0) "\uD83D\uDCCB" else "\u2764\uFE0F",
                            fontSize = 48.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (selectedTab == 0) "No history yet" else "No favorites",
                            color = Color(0xFF888899),
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(items) { index, item ->
                        HistoryItem(
                            item = item,
                            onFavorite = { viewModel.toggleFavorite(item) },
                            onDelete = { viewModel.deleteItem(item) }
                        )
                        // Native ad every 5 items
                        if (index > 0 && index % 5 == 4) {
                            Spacer(modifier = Modifier.height(8.dp))
                            com.qrmaster.app.ads.NativeAdCard()
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // Clear dialog
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear History") },
            text = { Text("Are you sure you want to clear all history?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAll()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear", color = ErrorColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = AccentGradient1)
                }
            },
            containerColor = DarkSurface,
            titleContentColor = Color.White,
            textContentColor = Color(0xFFCCCCCC)
        )
    }

    // Export dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export History") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Choose export format:",
                        color = Color(0xFFCCCCCC)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    ExportOption(
                        icon = Icons.Filled.Code,
                        title = "JSON",
                        subtitle = "Structured data format",
                        onClick = {
                            val json = HistoryExporter.exportAsJson(history)
                            val file = HistoryExporter.saveToFile(context, json, "qr_history.json", "application/json")
                            HistoryExporter.shareFile(context, file, "application/json")
                            showExportDialog = false
                        }
                    )
                    ExportOption(
                        icon = Icons.Filled.TableChart,
                        title = "CSV",
                        subtitle = "Spreadsheet compatible",
                        onClick = {
                            val csv = HistoryExporter.exportAsCsv(history)
                            val file = HistoryExporter.saveToFile(context, csv, "qr_history.csv", "text/csv")
                            HistoryExporter.shareFile(context, file, "text/csv")
                            showExportDialog = false
                        }
                    )
                    ExportOption(
                        icon = Icons.Filled.Description,
                        title = "Text",
                        subtitle = "Human-readable format",
                        onClick = {
                            val text = HistoryExporter.exportAsText(history)
                            val file = HistoryExporter.saveToFile(context, text, "qr_history.txt", "text/plain")
                            HistoryExporter.shareFile(context, file, "text/plain")
                            showExportDialog = false
                        }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Cancel", color = Color(0xFF888899))
                }
            },
            containerColor = DarkSurface,
            titleContentColor = Color.White
        )
    }
}

@Composable
private fun ExportOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    GlassCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = AccentGradient1
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF888899)
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF555566)
            )
        }
    }
}

@Composable
private fun HistoryItem(
    item: QRHistoryItem,
    onFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

    GlassCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Type icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentGradient1.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = QRTypeHelper.getIcon(item.type),
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = QRTypeHelper.getDisplayName(item.type),
                        fontWeight = FontWeight.SemiBold,
                        color = AccentGradient1,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = dateFormat.format(Date(item.timestamp)),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF666677)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCCCCCC),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FavoriteButton(
                    isFavorite = item.isFavorite,
                    onClick = onFavorite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy",
                    tint = Color(0xFF666677),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("QR", item.content)
                            clipboard.setPrimaryClip(clip)
                            android.widget.Toast.makeText(context, "Copied!", android.widget.Toast.LENGTH_SHORT).show()
                        }
                )
            }
        }
    }
}

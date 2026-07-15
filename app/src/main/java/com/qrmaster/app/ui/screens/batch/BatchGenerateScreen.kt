package com.qrmaster.app.ui.screens.batch

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.qrmaster.app.ui.components.*
import com.qrmaster.app.ui.theme.*

@Composable
fun BatchGenerateScreen(
    viewModel: BatchGenerateViewModel = hiltViewModel()
) {
    val items by viewModel.items
    val generatedBitmaps by viewModel.generatedBitmaps
    val isGenerating by viewModel.isGenerating
    val progress by viewModel.progress
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var newInput by remember { mutableStateOf("") }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Batch Generate",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${items.size} items queued",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF888899)
                    )
                }

                IconBubble(
                    icon = Icons.Filled.Add,
                    contentDescription = "Add Item",
                    onClick = { showAddDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar
            if (isGenerating) {
                GlassCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Generating...",
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                color = AccentGradient1,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = AccentGradient1,
                            trackColor = Color(0xFF2A2A3E)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Items list
            if (items.isEmpty() && generatedBitmaps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "\uD83E\uDDEE", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No items yet",
                            color = Color(0xFF888899),
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add text items to generate QR codes in bulk",
                            color = Color(0xFF666677),
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(items) { index, item ->
                        GlassCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    color = AccentGradient1,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(32.dp)
                                )
                                Text(
                                    text = item,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove",
                                    tint = Color(0xFF666677),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { viewModel.removeItem(index) }
                                )
                            }
                        }
                    }

                    if (generatedBitmaps.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Generated (${generatedBitmaps.size})",
                                fontWeight = FontWeight.SemiBold,
                                color = AccentGradient1
                            )
                        }
                        itemsIndexed(generatedBitmaps) { index, bitmap ->
                            GlassCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White)
                                            .padding(4.dp)
                                    ) {
                                        Image(
                                            bitmap = bitmap.asImageBitmap(),
                                            contentDescription = "QR ${index + 1}",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "QR #${index + 1}",
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = items.getOrElse(index) { "" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF888899),
                                            maxLines = 1
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "Copy",
                                        tint = AccentGradient1,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clip = ClipData.newPlainText("QR", items.getOrElse(index) { "" })
                                                clipboard.setPrimaryClip(clip)
                                                Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GradientButton(
                    text = "Add Item",
                    onClick = { showAddDialog = true },
                    modifier = Modifier.weight(1f),
                    gradient = Brush.horizontalGradient(
                        listOf(AccentGradient1, Color(0xFF8B5CF6))
                    )
                )
                GradientButton(
                    text = if (isGenerating) "Generating..." else "Generate All",
                    onClick = { viewModel.generateAll(context) },
                    modifier = Modifier.weight(1f),
                    enabled = items.isNotEmpty() && !isGenerating,
                    gradient = Brush.horizontalGradient(
                        listOf(AccentGradient2, Color(0xFFFF6B6B))
                    )
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add QR Content") },
            text = {
                OutlinedTextField(
                    value = newInput,
                    onValueChange = { newInput = it },
                    label = { Text("Enter text or URL") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentGradient1,
                        unfocusedBorderColor = Color(0xFF3A3A5E)
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newInput.isNotBlank()) {
                            viewModel.addItem(newInput.trim())
                            newInput = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Add", color = AccentGradient1)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = Color(0xFF888899))
                }
            },
            containerColor = DarkSurface,
            titleContentColor = Color.White
        )
    }
}

package com.qrmaster.app.ui.screens.templates

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qrmaster.app.data.model.QRTemplate
import com.qrmaster.app.data.model.QRTemplates
import com.qrmaster.app.ui.components.*

@Composable
fun TemplatesScreen(
    onTemplateSelected: (QRTemplate) -> Unit
) {
    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Templates",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Quick start with pre-built templates",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF888899)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Categories
            val templates = QRTemplates.templates
            val categories = templates.groupBy { it.type }

            categories.forEach { (type, typeTemplates) ->
                GlassCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = QRTypeHelper.getDisplayName(type) + " Templates",
                            fontWeight = FontWeight.SemiBold,
                            color = AccentGradient1
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            typeTemplates.forEach { template ->
                                TemplateCard(
                                    template = template,
                                    onClick = { onTemplateSelected(template) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun TemplateCard(
    template: QRTemplate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(template.color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = template.icon, fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = template.name,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = template.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF888899),
                textAlign = TextAlign.Center,
                fontSize = 10.sp
            )
        }
    }
}

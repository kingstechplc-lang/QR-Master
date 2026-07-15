package com.qrmaster.app.ui.screens.scan

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.qrmaster.app.data.model.QRType
import com.qrmaster.app.ui.components.*
import com.qrmaster.app.ui.theme.*
import com.qrmaster.app.util.ScanAction
import com.qrmaster.app.util.ScanActions
import com.qrmaster.app.ads.BannerAd

@Composable
fun ScanScreen(
    viewModel: ScanViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val hasScannedResult by viewModel.hasScannedResult
    val scannedContent by viewModel.scannedContent
    val scannedType by viewModel.scannedType
    val scannedTypeLabel by viewModel.scannedTypeLabel
    val hasClipboardContent by viewModel.hasClipboardContent
    val clipboardContent by viewModel.clipboardContent

    var hasCameraPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
        viewModel.checkClipboard(context)
    }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Scan QR Code",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Point camera at QR code",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF6E6E8A)
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (hasCameraPermission) {
                // Camera Preview
                GlassCard {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .clip(RoundedCornerShape(20.dp))
                    ) {
                        CameraPreview(
                            onBarcodeScanned = { content, type ->
                                viewModel.onBarcodeScanned(context, content, type)
                            }
                        )

                        // Scan overlay
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            ScanOverlay()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Clipboard suggestion
                AnimatedVisibility(
                    visible = hasClipboardContent,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 2 }
                ) {
                    GlassCard(onClick = { viewModel.useClipboardContent(context) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AccentGradient3.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentPaste,
                                    contentDescription = "Paste",
                                    tint = AccentGradient3,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "QR content in clipboard",
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = clipboardContent?.take(40) ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF6E6E8A),
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                            PillBadge(text = "PASTE", color = AccentGradient3)
                        }
                    }
                }
            } else {
                // Permission denied
                GlassCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = null,
                            tint = AccentGradient2,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Camera Permission Required",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Grant camera access to scan QR codes in real-time",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6E6E8A),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        GradientButton(
                            text = "Grant Permission",
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scan Result with Smart Actions
            AnimatedVisibility(
                visible = hasScannedResult,
                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 2 },
                exit = fadeOut(tween(200))
            ) {
                GlassCard(showGlow = true, glowColor = SuccessColor) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Success badge
                        PillBadge(text = "QR CODE DETECTED", color = SuccessColor)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Type badge
                        scannedType?.let { type ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = QRTypeHelper.getIcon(type),
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = QRTypeHelper.getDisplayName(type),
                                    fontWeight = FontWeight.SemiBold,
                                    color = AccentGradient1,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Content
                        Text(
                            text = scannedContent,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCCCCCC),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x0AFFFFFF))
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Smart action buttons based on QR type
                        val actions = scannedType?.let { type ->
                            ScanActions.getActions(type, scannedContent)
                        } ?: emptyList()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            actions.forEach { action ->
                                ScanActionButton(
                                    action = action,
                                    context = context,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(
                            onClick = {
                                viewModel.clearResult()
                                viewModel.checkClipboard(context)
                            }
                        ) {
                            Text("Scan Another", color = Color(0xFF6E6E8A), fontSize = 13.sp)
                        }
                    }
                }
            }

            // Banner Ad
            Spacer(modifier = Modifier.height(12.dp))
            BannerAd()

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ScanActionButton(
    action: ScanAction,
    context: Context,
    modifier: Modifier = Modifier
) {
    val isPrimary = action.label == "Open Link" || action.label == "Call" ||
        action.label == "Email" || action.label == "SMS" ||
        action.label == "Maps" || action.label == "Connect" ||
        action.label == "Add Contact" || action.label == "Calendar"

    GradientButton(
        text = action.label,
        onClick = { action.action(context) },
        modifier = modifier,
        icon = action.icon,
        gradient = if (isPrimary) Brush.horizontalGradient(
            listOf(AccentGradient1, AccentGradient2)
        ) else Brush.horizontalGradient(
            listOf(Color(0xFF2A2A44), Color(0xFF1E1E38))
        )
    )
}

@Composable
private fun CameraPreview(
    onBarcodeScanned: (String, String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasScanned by remember { mutableStateOf(false) }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = surfaceProvider
                    }

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { analysis ->
                            analysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                                if (!hasScanned) {
                                    val mediaImage = imageProxy.image
                                    if (mediaImage != null) {
                                        val image = InputImage.fromMediaImage(
                                            mediaImage,
                                            imageProxy.imageInfo.rotationDegrees
                                        )

                                        val scanner = BarcodeScanning.getClient()
                                        scanner.process(image)
                                            .addOnSuccessListener { barcodes ->
                                                if (barcodes.isNotEmpty() && !hasScanned) {
                                                    hasScanned = true
                                                    val barcode = barcodes.first()
                                                    val content = barcode.rawValue ?: ""
                                                    val type = when (barcode.valueType) {
                                                        Barcode.TYPE_URL -> "URL"
                                                        Barcode.TYPE_PHONE -> "Phone"
                                                        Barcode.TYPE_EMAIL -> "Email"
                                                        Barcode.TYPE_WIFI -> "WiFi"
                                                        Barcode.TYPE_CONTACT_INFO -> "Contact"
                                                        Barcode.TYPE_LOCATION -> "Location"
                                                        Barcode.TYPE_CALENDAR_EVENT -> "Event"
                                                        else -> "Text"
                                                    }
                                                    onBarcodeScanned(content, type)
                                                }
                                            }
                                            .addOnCompleteListener {
                                                imageProxy.close()
                                            }
                                    } else {
                                        imageProxy.close()
                                    }
                                } else {
                                    imageProxy.close()
                                }
                            }
                        }

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageAnalysis
                        )
                    } catch (_: Exception) {}
                }, ContextCompat.getExecutor(ctx))
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ScanOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        val cornerColor = AccentGradient1
        val cornerSize = 40.dp
        val strokeWidth = 3.dp
        val padding = 32.dp

        // Four corners
        listOf(
            Alignment.TopStart to Modifier.padding(padding),
            Alignment.TopEnd to Modifier.padding(padding),
            Alignment.BottomStart to Modifier.padding(padding),
            Alignment.BottomEnd to Modifier.padding(padding)
        ).forEach { (alignment, mod) ->
            Box(modifier = mod.align(alignment).size(cornerSize)) {
                val isTop = alignment == Alignment.TopStart || alignment == Alignment.TopEnd
                val isStart = alignment == Alignment.TopStart || alignment == Alignment.BottomStart

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(strokeWidth)
                        .background(cornerColor)
                        .align(if (isTop) Alignment.TopCenter else Alignment.BottomCenter)
                )
                Box(
                    modifier = Modifier
                        .width(strokeWidth)
                        .fillMaxHeight()
                        .background(cornerColor)
                        .align(if (isStart) Alignment.CenterStart else Alignment.CenterEnd)
                )
            }
        }

        // Animated scan line
        Box(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(2.dp)
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    translationY = scanLineY * 260f
                }
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            AccentGradient1,
                            AccentGradient2,
                            AccentGradient1,
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

private object QRTypeHelper {
    fun getDisplayName(type: QRType) = when (type) {
        QRType.TEXT -> "Text"
        QRType.URL -> "URL"
        QRType.WIFI -> "WiFi"
        QRType.CONTACT -> "Contact"
        QRType.EMAIL -> "Email"
        QRType.PHONE -> "Phone"
        QRType.SMS -> "SMS"
        QRType.LOCATION -> "Location"
        QRType.EVENT -> "Event"
    }

    fun getIcon(type: QRType) = when (type) {
        QRType.TEXT -> "\uD83D\uDCC4"
        QRType.URL -> "\uD83C\uDF10"
        QRType.WIFI -> "\uD83D\uDCF6"
        QRType.CONTACT -> "\uD83D\uDC64"
        QRType.EMAIL -> "\u2709\uFE0F"
        QRType.PHONE -> "\uD83D\uDCDE"
        QRType.SMS -> "\uD83D\uDCE8"
        QRType.LOCATION -> "\uD83D\uDCCD"
        QRType.EVENT -> "\uD83D\uDCC5"
    }
}

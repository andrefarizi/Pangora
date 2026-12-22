package com.pangora.app.roles.user.scan

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.ByteArrayOutputStream
import com.pangora.app.R
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraYellowButton
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary400
import com.pangora.app.core.designsystem.theme.Primary500
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.ScannerBg
import com.pangora.app.core.designsystem.theme.ScannerSheetBg

enum class ScanState { SCANNING, DETECTED, NOT_FOUND }

/**
 * Implements Figma frames:
 * - 8.3 Scan – Memindai
 * - 8.4 Scan – Terdeteksi
 * - 8.13 Tidak Terdeteksi
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScanCameraScreen(
    onCloseClick: () -> Unit,
    onReviewIngredientsClick: () -> Unit,
    onFindRecipesClick: () -> Unit,
    onAddManualClick: () -> Unit,
    onPhotoCaptured: ((ByteArray, () -> Unit) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var state by remember { mutableStateOf(ScanState.DETECTED) }
    var flashOn by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraAvailable by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    val imageCapture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    LaunchedEffect(flashOn, boundCamera) {
        runCatching { boundCamera?.cameraControl?.enableTorch(flashOn) }
    }
    val infinite = rememberInfiniteTransition(label = "scanLine")
    val lineProgress by infinite.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "scanLinePos"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse),
        label = "dotPulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScannerBg)
            .statusBarsPadding()
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Md, vertical = PangoraSpace.Sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCloseClick) {
                PangoraIcon(PangoraIcons.X, contentDescription = "Tutup", tint = Neutral0, size = 24.dp)
            }
            Text(
                "Scan Bahan",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Neutral0
            )
            IconButton(onClick = { flashOn = !flashOn }) {
                PangoraIcon(
                    icon = PangoraIcons.Zap,
                    contentDescription = "Flash",
                    tint = if (flashOn) Accent500 else Neutral0.copy(alpha = 0.65f),
                    size = 22.dp
                )
            }
        }

        // Demo state switcher pills (allows inspecting 8.3, 8.4, 8.13)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Md),
            horizontalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier
                    .clip(PangoraRadius.ShapePill)
                    .background(ScannerSheetBg)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    ScanState.SCANNING to "Memindai",
                    ScanState.DETECTED to "Terdeteksi",
                    ScanState.NOT_FOUND to "Gagal"
                ).forEach { (st, label) ->
                    val selected = state == st
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) Neutral900 else Neutral0.copy(alpha = 0.75f),
                        modifier = Modifier
                            .clip(PangoraRadius.ShapePill)
                            .background(if (selected) Primary400 else Color.Transparent)
                            .clickable { state = st }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(PangoraSpace.Sm))

        // Camera Viewfinder (Live CameraX when permitted & available, Figma demo fallback otherwise)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Lg)
                .clip(PangoraRadius.ShapeXl)
                .background(Color(0xFFF3EFE6))
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            val providerFuture = ProcessCameraProvider.getInstance(ctx)
                            providerFuture.addListener({
                                runCatching {
                                    val provider = providerFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = surfaceProvider
                                    }
                                    provider.unbindAll()
                                    boundCamera = provider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        imageCapture
                                    )
                                    cameraAvailable = true
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                        }
                    }
                )
            }
            if (!hasCameraPermission || !cameraAvailable) {
                Image(
                    painter = painterResource(id = R.drawable.img_onboarding_kangkung),
                    contentDescription = "Pratinjau kamera bahan",
                    modifier = Modifier
                        .size(210.dp)
                        .align(Alignment.Center),
                    contentScale = ContentScale.Fit
                )
            }

            // Guidance pill
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 14.dp),
                shape = PangoraRadius.ShapePill,
                color = ScannerBg.copy(alpha = 0.78f)
            ) {
                Text(
                    text = "Arahkan kamera ke bahan makanan",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = Neutral0,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            // Green Corner Brackets + Scanning Beam
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val len = 34.dp.toPx()
                val stroke = 5.dp.toPx()
                val c = Primary500
                // Top-left
                drawLine(c, Offset(0f, 0f), Offset(len, 0f), stroke, StrokeCap.Round)
                drawLine(c, Offset(0f, 0f), Offset(0f, len), stroke, StrokeCap.Round)
                // Top-right
                drawLine(c, Offset(size.width, 0f), Offset(size.width - len, 0f), stroke, StrokeCap.Round)
                drawLine(c, Offset(size.width, 0f), Offset(size.width, len), stroke, StrokeCap.Round)
                // Bottom-left
                drawLine(c, Offset(0f, size.height), Offset(len, size.height), stroke, StrokeCap.Round)
                drawLine(c, Offset(0f, size.height), Offset(0f, size.height - len), stroke, StrokeCap.Round)
                // Bottom-right
                drawLine(c, Offset(size.width, size.height), Offset(size.width - len, size.height), stroke, StrokeCap.Round)
                drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - len), stroke, StrokeCap.Round)

                if (state == ScanState.SCANNING) {
                    val y = size.height * lineProgress
                    drawLine(Primary400, Offset(0f, y), Offset(size.width, y), 3.dp.toPx(), StrokeCap.Round)
                }
            }

            if (state == ScanState.DETECTED) {
                DetectedTag("Telur", Modifier.align(Alignment.TopEnd).padding(top = 72.dp, end = 20.dp))
                DetectedTag("Bayam", Modifier.align(Alignment.CenterStart).padding(start = 18.dp))
                DetectedTag("Tempe", Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp))
            }
        }

        Spacer(Modifier.height(PangoraSpace.Md))

        // Bottom Sheet matching 8.3 / 8.4 / 8.13
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = ScannerSheetBg
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(PangoraSpace.Lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                when (state) {
                    ScanState.SCANNING -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .alpha(pulse)
                                    .clip(CircleShape)
                                    .background(Primary400)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .alpha(1f - (pulse - 0.35f) * 0.6f)
                                    .clip(CircleShape)
                                    .background(Primary400)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .alpha(pulse)
                                    .clip(CircleShape)
                                    .background(Primary400)
                            )
                        }
                        Text(
                            "Memindai bahan di depanmu…",
                            style = MaterialTheme.typography.titleLarge,
                            color = Neutral0,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Tahan kamera sekitar 2 detik agar hasil deteksi akurat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Neutral0.copy(alpha = 0.75f),
                            textAlign = TextAlign.Center
                        )
                        PangoraYellowButton(
                            text = "Lihat Hasil Deteksi",
                            onClick = {
                                val uploader = onPhotoCaptured
                                if (hasCameraPermission && cameraAvailable && uploader != null) {
                                    imageCapture.takePicture(
                                        ContextCompat.getMainExecutor(context),
                                        object : ImageCapture.OnImageCapturedCallback() {
                                            override fun onCaptureSuccess(image: ImageProxy) {
                                                val bytes = imageProxyToCompressedJpeg(image)
                                                image.close()
                                                if (bytes != null) {
                                                    uploader(bytes) { state = ScanState.DETECTED }
                                                } else {
                                                    state = ScanState.DETECTED
                                                }
                                            }
                                            override fun onError(exception: ImageCaptureException) {
                                                state = ScanState.DETECTED
                                            }
                                        }
                                    )
                                } else {
                                    state = ScanState.DETECTED
                                }
                            }
                        )
                    }

                    ScanState.DETECTED -> {
                        Text(
                            "3 bahan terdeteksi",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Neutral0
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DarkIngredientChip("Telur", R.drawable.img_ilustrasi_telur)
                            DarkIngredientChip("Tempe", R.drawable.img_ilustrasi_tempe)
                            DarkIngredientChip("Bayam", R.drawable.img_ilustrasi_sayur)
                        }
                        PangoraYellowButton(
                            text = "Cari Resep (3)",
                            trailingIcon = PangoraIcons.ArrowRight,
                            onClick = onFindRecipesClick
                        )
                        Text(
                            text = "Periksa atau edit bahan ›",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Primary400,
                            modifier = Modifier.clickable(onClick = onReviewIngredientsClick)
                        )
                    }

                    ScanState.NOT_FOUND -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PangoraIcon(PangoraIcons.CircleAlert, contentDescription = null, tint = Accent500, size = 24.dp)
                            Text("Bahan belum terbaca", style = MaterialTheme.typography.titleLarge, color = Neutral0)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("• Foto terlalu gelap, nyalakan flash atau cari tempat terang", style = MaterialTheme.typography.bodySmall, color = Neutral0.copy(alpha = 0.8f))
                            Text("• Bahan tertumpuk atau masih di dalam kantong", style = MaterialTheme.typography.bodySmall, color = Neutral0.copy(alpha = 0.8f))
                            Text("• Kamera bergoyang, tahan HP 2 detik", style = MaterialTheme.typography.bodySmall, color = Neutral0.copy(alpha = 0.8f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                        ) {
                            PangoraOutlinedButton(
                                text = "Foto Ulang",
                                leadingIcon = PangoraIcons.RefreshCw,
                                borderColor = Primary400,
                                contentColor = Neutral0,
                                containerColor = Color.Transparent,
                                onClick = { state = ScanState.SCANNING },
                                modifier = Modifier.weight(1f)
                            )
                            PangoraYellowButton(
                                text = "Tambah Manual",
                                onClick = onAddManualClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetectedTag(label: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(PangoraRadius.ShapePill)
            .background(ScannerBg.copy(alpha = 0.9f))
            .border(1.dp, Primary400, PangoraRadius.ShapePill)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Neutral0)
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Primary500),
            contentAlignment = Alignment.Center
        ) {
            PangoraIcon(PangoraIcons.Plus, contentDescription = null, tint = Neutral0, size = 12.dp)
        }
    }
}

@Composable
private fun DarkIngredientChip(label: String, @DrawableRes imageRes: Int) {
    Row(
        modifier = Modifier
            .clip(PangoraRadius.ShapePill)
            .border(1.dp, Neutral0.copy(alpha = 0.4f), PangoraRadius.ShapePill)
            .padding(start = 8.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            contentScale = ContentScale.Fit
        )
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral0)
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Primary600),
            contentAlignment = Alignment.Center
        ) {
            PangoraIcon(PangoraIcons.Plus, contentDescription = null, tint = Neutral0, size = 12.dp)
        }
    }
}

private fun imageProxyToCompressedJpeg(image: ImageProxy): ByteArray? {
    return runCatching {
        val buffer = image.planes[0].buffer
        val raw = ByteArray(buffer.remaining())
        buffer.get(raw)
        val bitmap = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: return null
        val maxDim = 1024
        val scale = minOf(1f, maxDim.toFloat() / maxOf(bitmap.width, bitmap.height))
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
        } else bitmap
        ByteArrayOutputStream().use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 78, out)
            out.toByteArray()
        }
    }.getOrNull()
}

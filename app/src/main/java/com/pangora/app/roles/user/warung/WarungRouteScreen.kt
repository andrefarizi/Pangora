package com.pangora.app.roles.user.warung

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.SemanticInfo
import com.pangora.app.core.model.WarungItem

/**
 * Implements Figma frames:
 * - 6.3 Rute ke Warung (Jalan Kaki)
 * - 6.3b Rute ke Warung · Motor
 */
@Composable
fun WarungRouteScreen(
    originAddress: String,
    warung: WarungItem,
    onBackClick: () -> Unit,
    onStartNavigation: (String) -> Unit
) {
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = Jalan kaki, 1 = Motor
    val isMotor = modeIndex == 1
    val durationText = if (isMotor) "${warung.motorMinutes} menit" else "${warung.walkMinutes} menit"
    val modeLabel = if (isMotor) "naik motor" else "jalan kaki"

    Box(modifier = Modifier.fillMaxSize()) {
        StylizedBaseMap(modifier = Modifier.fillMaxSize())
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.65f, h * 0.54f)
                lineTo(w * 0.42f, h * 0.46f)
                lineTo(w * 0.40f, h * 0.32f)
            }
            drawPath(
                path = path,
                color = if (isMotor) SemanticInfo else Primary600,
                style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(SemanticInfo, radius = 16f, center = Offset(w * 0.65f, h * 0.54f))
            drawCircle(Primary600, radius = 18f, center = Offset(w * 0.40f, h * 0.32f))
        }

        // Top route card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
            ) {
                PangoraCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    onClick = onBackClick
                )
                Surface(
                    shape = PangoraRadius.ShapeLg,
                    color = Neutral0,
                    modifier = Modifier.weight(1f).shadow(4.dp, PangoraRadius.ShapeLg)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Dari: $originAddress", style = MaterialTheme.typography.labelSmall, color = Neutral500, maxLines = 1)
                        Text("Ke: ${warung.name}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900, maxLines = 1)
                    }
                }
            }
        }

        // Bottom directions sheet
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Neutral0
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                PangoraSegmentedControl(
                    options = listOf("Jalan kaki", "Motor"),
                    selectedIndex = modeIndex,
                    onOptionSelected = { modeIndex = it }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Primary50),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isMotor) Icons.Rounded.DirectionsBike else Icons.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = Primary600
                        )
                    }
                    Column {
                        Text(durationText, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = Primary700)
                        Text("${warung.distanceMeters} m · $modeLabel", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RouteStepLine("Keluar ke Jl. Melati arah barat", "120 m")
                    RouteStepLine("Belok kanan di dekat Taman Kota", "100 m")
                    RouteStepLine("${warung.name} ada di sebelah kiri", "30 m")
                }

                Spacer(Modifier.height(2.dp))
                PangoraPrimaryButton(
                    text = "Mulai Navigasi",
                    onClick = { onStartNavigation("Navigasi $modeLabel ke ${warung.name} dimulai") }
                )
            }
        }
    }
}

@Composable
private fun RouteStepLine(title: String, distance: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
    ) {
        Icon(Icons.Rounded.TurnRight, contentDescription = null, tint = Primary600, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.bodySmall, color = Neutral900, modifier = Modifier.weight(1f))
        Text(distance, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Neutral500)
    }
}

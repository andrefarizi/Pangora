package com.pangora.app.roles.user.warung

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.SemanticError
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
        // Real Figma base map
        Image(
            painter = painterResource(id = R.drawable.img_peta_dasar),
            contentDescription = "Peta rute ke ${warung.name}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Blue L-polyline route + origin dot + pink destination pin matching Figma 6.3
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val start = Offset(w * 0.64f, h * 0.44f)
            val corner = Offset(w * 0.34f, h * 0.44f)
            val end = Offset(w * 0.34f, h * 0.28f)
            val path = Path().apply {
                moveTo(start.x, start.y)
                lineTo(corner.x, corner.y)
                lineTo(end.x, end.y)
            }
            // White outline
            drawPath(
                path = path,
                color = Color.White,
                style = Stroke(width = 22f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Blue route line
            drawPath(
                path = path,
                color = SemanticInfo,
                style = Stroke(width = 13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Origin halo + blue dot
            drawCircle(SemanticInfo.copy(alpha = 0.22f), radius = 34f, center = start)
            drawCircle(Color.White, radius = 18f, center = start)
            drawCircle(SemanticInfo, radius = 12f, center = start)
            // Pink destination pin
            drawCircle(Color(0xFFE11D48).copy(alpha = 0.2f), radius = 36f, center = end)
            drawCircle(Color.White, radius = 22f, center = end)
            drawCircle(Color(0xFFE11D48), radius = 15f, center = end)
        }

        // Top origin / destination card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(PangoraSpace.Md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
        ) {
            PangoraCircleIconButton(
                icon = PangoraIcons.ArrowLeft,
                contentDescription = "Kembali",
                onClick = onBackClick
            )
            Surface(
                shape = PangoraRadius.ShapeLg,
                color = Neutral0,
                modifier = Modifier
                    .weight(1f)
                    .shadow(4.dp, PangoraRadius.ShapeLg)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(SemanticInfo)
                                .border(1.5.dp, Neutral0, CircleShape)
                        )
                        Text(
                            text = originAddress,
                            style = MaterialTheme.typography.labelSmall,
                            color = Neutral500,
                            maxLines = 1
                        )
                    }
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PangoraIcon(
                            icon = PangoraIcons.MapPin,
                            contentDescription = null,
                            tint = SemanticError,
                            size = 14.dp
                        )
                        Text(
                            text = warung.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Neutral900,
                            maxLines = 1
                        )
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = durationText,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Primary700
                        )
                        Text(
                            text = "${warung.distanceMeters} m · $modeLabel · ${if (isMotor) "lewat Jl. Melati" else "rute tercepat"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Neutral500
                        )
                    }
                }

                PangoraSegmentedControl(
                    options = listOf("Jalan kaki", "Motor"),
                    selectedIndex = modeIndex,
                    onOptionSelected = { modeIndex = it }
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RouteStepLine(
                        icon = if (isMotor) PangoraIcons.Bike else PangoraIcons.Footprints,
                        title = "Keluar ke Jl. Melati arah barat",
                        distance = "120 m"
                    )
                    RouteStepLine(
                        icon = PangoraIcons.CornerUpLeft,
                        title = "Belok kiri di dekat Taman Kota",
                        distance = "100 m"
                    )
                    RouteStepLine(
                        icon = PangoraIcons.CornerUpRight,
                        title = "${warung.name} ada di sebelah kanan",
                        distance = "30 m"
                    )
                }

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    PangoraOutlinedButton(
                        text = "Buka di Google Maps",
                        onClick = { onStartNavigation("Membuka ${warung.name} di Google Maps") },
                        modifier = Modifier.weight(1.3f)
                    )
                    PangoraPrimaryButton(
                        text = "Mulai",
                        onClick = { onStartNavigation("Navigasi $modeLabel ke ${warung.name} dimulai") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteStepLine(
    @DrawableRes icon: Int,
    title: String,
    distance: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xFFF3EFE4)),
            contentAlignment = Alignment.Center
        ) {
            PangoraIcon(icon, contentDescription = null, tint = Primary600, size = 17.dp)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = Neutral900,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = distance,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Neutral500
        )
    }
}

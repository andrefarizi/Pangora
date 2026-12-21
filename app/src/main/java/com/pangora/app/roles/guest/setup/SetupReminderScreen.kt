package com.pangora.app.roles.guest.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraStepIndicator
import com.pangora.app.core.designsystem.components.PangoraToggle
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.MealReminderEntry

/** Figma 3.4 Pengingat Makan */
@Composable
fun SetupReminderScreen(
    reminders: List<MealReminderEntry>,
    onToggleReminder: (String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(
            title = "Langkah 4 dari 4",
            onBackClick = onBackClick,
            trailing = {
                Text(
                    text = "Lewati",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Primary700,
                    modifier = Modifier.clickable(onClick = onNextClick)
                )
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            PangoraStepIndicator(totalSteps = 4, currentStep = 3)
            Spacer(Modifier.height(PangoraSpace.Xs))

            Text(
                text = "Mau diingatkan waktu makan?",
                style = MaterialTheme.typography.headlineMedium,
                color = Neutral900
            )
            Text(
                text = "Kami kirim notifikasi singkat berisi menu yang masih pas dengan sisa budgetmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500
            )
            Spacer(Modifier.height(PangoraSpace.Sm))

            reminders.forEach { entry ->
                val icon = when (entry.id) {
                    "rm1" -> Icons.Rounded.WbTwilight
                    "rm2" -> Icons.Rounded.WbSunny
                    "rm3" -> Icons.Rounded.NightsStay
                    else -> Icons.Rounded.EditNote
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = PangoraRadius.ShapeLg,
                    color = Neutral0
                ) {
                    Row(
                        modifier = Modifier.padding(PangoraSpace.Md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(PangoraRadius.ShapeMd)
                                .background(if (entry.enabled) Primary50 else Accent100.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = Primary600)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${entry.title} · ${entry.time}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Neutral900
                            )
                            Text(
                                entry.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Neutral500
                            )
                        }
                        PangoraToggle(
                            checked = entry.enabled,
                            onCheckedChange = { onToggleReminder(entry.id) }
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Lanjut", onClick = onNextClick)
        }
    }
}

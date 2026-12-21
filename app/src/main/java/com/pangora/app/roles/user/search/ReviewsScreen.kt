package com.pangora.app.roles.user.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.ReviewItem

/** Figma 5.6 Ulasan */
@Composable
fun ReviewsScreen(
    title: String,
    rating: Double,
    reviews: List<ReviewItem>,
    onBackClick: () -> Unit,
    onWriteReviewClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Ulasan", onBackClick = onBackClick)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            item {
                Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(PangoraSpace.Lg),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Lg)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(rating.toString().replace('.', ','), style = MaterialTheme.typography.displayLarge, color = Neutral900)
                            Row {
                                repeat(5) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Accent500, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text("126 ulasan", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(5 to 0.78f, 4 to 0.16f, 3 to 0.04f, 2 to 0.01f, 1 to 0.01f).forEach { (star, pct) ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("$star", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        modifier = Modifier.weight(1f).height(6.dp).clip(PangoraRadius.ShapePill),
                                        color = Accent500,
                                        trackColor = Neutral100,
                                        strokeCap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral500)
            }
            items(reviews, key = { it.id }) { rv ->
                Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(Primary100),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(rv.initials, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rv.userName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                                Text(rv.dateLabel, style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            }
                            Row {
                                repeat(rv.rating) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Accent500, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                        Text(rv.comment, style = MaterialTheme.typography.bodyMedium, color = Neutral900)
                        if (rv.tags.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                rv.tags.forEach { t -> PangoraBadge(t, BadgeTone.Green) }
                            }
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Tulis Ulasan", onClick = onWriteReviewClick)
        }
    }
}

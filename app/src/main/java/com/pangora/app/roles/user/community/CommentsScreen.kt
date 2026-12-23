package com.pangora.app.roles.user.community

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.rememberModalBottomSheetState
import com.pangora.app.core.designsystem.theme.Neutral200
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraConfirmDialog
import com.pangora.app.core.designsystem.components.PangoraDangerButton
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.model.CommentItem

/**
 * Implements Figma frames:
 * - 9.2 Komentar (Terbaru)
 * - 9.2b Komentar · Terpopuler
 * - 9.2s Sheet · Balas Komentar
 * - 9.6 Laporkan Komentar
 * - 9.7 Laporan Terkirim
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsScreen(
    recipeTitle: String,
    comments: List<CommentItem>?,
    isBusy: Boolean,
    onAddComment: (text: String, parentId: String?, onSuccess: () -> Unit) -> Unit,
    onReport: (comment: CommentItem, reason: String, onSuccess: () -> Unit) -> Unit,
    onToggleLike: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = Terbaru, 1 = Terpopuler
    var draft by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<CommentItem?>(null) }
    var reportTarget by remember { mutableStateOf<CommentItem?>(null) }
    var showReportSent by remember { mutableStateOf(false) }

    val displayList = comments.orEmpty().let { list -> if (tabIndex == 1) list.sortedByDescending { it.likes } else list }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        PangoraTopBar(title = "Komentar", onBackClick = onBackClick)
        Box(modifier = Modifier.padding(horizontal = PangoraSpace.Md)) {
            PangoraSegmentedControl(
                options = listOf("Terbaru", "Terpopuler"),
                selectedIndex = tabIndex,
                onOptionSelected = { tabIndex = it }
            )
        }
        Spacer(Modifier.height(PangoraSpace.Xs))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            item {
                Text(recipeTitle, style = MaterialTheme.typography.labelMedium, color = Neutral500)
            }
            if (displayList.isEmpty()) {
                item {
                    Text(
                        if (comments == null) "Memuat komentar…" else "Belum ada komentar. Jadilah yang pertama!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Neutral500
                    )
                }
            }
            items(displayList, key = { it.id }) { cm ->
                Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                        ) {
                            Box(
                                modifier = Modifier.size(34.dp).clip(CircleShape).background(Primary100),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(cm.initials, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cm.authorName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                                Text(cm.timeAgo, style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            }
                            Text(
                                text = "Laporkan",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SemanticError,
                                modifier = Modifier.clickable { reportTarget = cm }
                            )
                        }
                        Text(cm.text, style = MaterialTheme.typography.bodyMedium, color = Neutral900)
                        Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Md), verticalAlignment = Alignment.CenterVertically) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.clickable { onToggleLike(cm.id) }
                            ) {
                                PangoraIcon(
                                    icon = PangoraIcons.ThumbsUp,
                                    contentDescription = "Suka",
                                    tint = if (cm.isLiked) Primary600 else Neutral500,
                                    size = 16.dp
                                )
                                Text("${cm.likes}", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            }
                            Text(
                                text = "Balas",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Primary700,
                                modifier = Modifier.clickable { replyTarget = cm }
                            )
                        }
                        if (cm.replies.isNotEmpty()) {
                            cm.replies.forEach { rp ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(PangoraRadius.ShapeMd)
                                        .background(Primary50)
                                        .padding(10.dp)
                                ) {
                                    Text("${rp.authorName} · ${rp.timeAgo}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                                    Text(rp.text, style = MaterialTheme.typography.bodySmall, color = Neutral900)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky comment input bar
        Surface(color = Neutral0, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PangoraSpace.Md, vertical = PangoraSpace.Sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    PangoraTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = "Tulis komentar…"
                    )
                }
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) onAddComment(draft.trim(), null) { draft = "" }
                    },
                    enabled = !isBusy && draft.isNotBlank(),
                    modifier = Modifier.size(46.dp).clip(CircleShape).background(if (draft.isBlank() || isBusy) Neutral200 else Primary600)
                ) {
                    PangoraIcon(PangoraIcons.Send, contentDescription = "Kirim", tint = Neutral0, size = 20.dp)
                }
            }
        }
    }

    // 9.2s Sheet · Balas Komentar
    replyTarget?.let { target ->
        var replyText by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { replyTarget = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Neutral0, shape = PangoraRadius.ShapeXl) {
            Column(
                modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = PangoraSpace.Lg).padding(bottom = PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text("Balas komentar", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                Text("“${target.text}”", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                PangoraTextField(value = replyText, onValueChange = { replyText = it }, placeholder = "Tulis balasanmu...", singleLine = false, minLines = 3)
                PangoraPrimaryButton(
                    text = "Kirim Balasan",
                    enabled = replyText.isNotBlank() && !isBusy,
                    onClick = { onAddComment(replyText.trim(), target.id) { replyTarget = null } }
                )
            }
        }
    }

    // 9.6 Laporkan Komentar
    reportTarget?.let { target ->
        var selectedReason by remember { mutableStateOf("Spam atau promosi") }
        val reasons = listOf("Spam atau promosi", "Kata kasar atau menghina", "Informasi menyesatkan", "Lainnya")
        ModalBottomSheet(onDismissRequest = { reportTarget = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Neutral0, shape = PangoraRadius.ShapeXl) {
            Column(
                modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = PangoraSpace.Lg).padding(bottom = PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text("Laporkan komentar", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                Surface(shape = PangoraRadius.ShapeMd, color = Neutral50, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Sm)) {
                        Text("${target.authorName} · ${target.timeAgo}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                        Text(target.text, style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    }
                }
                Text("Kenapa kamu melaporkan ini?", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reasons.forEach { r ->
                        PangoraChip(r, selected = selectedReason == r, onClick = { selectedReason = r })
                    }
                }
                PangoraDangerButton(
                    text = "Kirim Laporan",
                    onClick = {
                        onReport(target, selectedReason) {
                            reportTarget = null
                            showReportSent = true
                        }
                    }
                )
            }
        }
    }

    // 9.7 Laporan Terkirim
    if (showReportSent) {
        PangoraConfirmDialog(
            title = "Laporan terkirim",
            message = "Terima kasih sudah menjaga komunitas Pangora tetap aman. Tim moderasi kami akan segera meninjau komentar ini.",
            confirmText = "Selesai",
            dismissText = "Tutup",
            onConfirm = { showReportSent = false },
            onDismiss = { showReportSent = false }
        )
    }
}

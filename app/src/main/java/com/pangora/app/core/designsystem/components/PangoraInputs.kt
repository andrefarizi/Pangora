package com.pangora.app.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary500
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.designsystem.theme.ShadowColorSmall

@Composable
fun PangoraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    helperText: String? = null,
    isError: Boolean = false,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    prefix: String? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Neutral900
            )
            Spacer(Modifier.height(6.dp))
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500
                )
            },
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (isError) SemanticError else Neutral500,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else null,
            prefix = if (prefix != null) {
                {
                    Text(
                        text = prefix,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                }
            } else null,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = if (passwordVisible) "Sembunyikan sandi" else "Lihat sandi",
                            tint = Neutral500,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else null,
            isError = isError,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Neutral900),
            shape = PangoraRadius.ShapeLg,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Neutral0,
                unfocusedContainerColor = Neutral0,
                focusedBorderColor = Primary500,
                unfocusedBorderColor = Neutral200,
                errorBorderColor = SemanticError,
                errorContainerColor = Neutral0,
                cursorColor = Primary600
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (!helperText.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) SemanticError else Neutral500
            )
        }
    }
}

@Composable
fun PangoraSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null,
    showFilterButton: Boolean = true,
    onFilterClick: (() -> Unit)? = null,
    onSearch: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .shadow(2.dp, PangoraRadius.ShapePill, ambientColor = ShadowColorSmall, spotColor = ShadowColorSmall)
            .clip(PangoraRadius.ShapePill)
            .background(Neutral0)
            .border(1.dp, Neutral200.copy(alpha = 0.7f), PangoraRadius.ShapePill)
            .then(if (onClick != null && readOnly) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(start = PangoraSpace.Md, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Cari",
            tint = Neutral500,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(PangoraSpace.Xs))
        Box(modifier = Modifier.weight(1f)) {
            if (readOnly) {
                Text(
                    text = query.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (query.isBlank()) Neutral500 else Neutral900,
                    maxLines = 1
                )
            } else {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Neutral900),
                    cursorBrush = SolidColor(Primary600),
                    keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() }),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Neutral500,
                                maxLines = 1
                            )
                        }
                        inner()
                    }
                )
            }
        }
        if (showFilterButton && onFilterClick != null) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Primary50)
                    .clickable(onClick = onFilterClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Filter",
                    tint = Primary700,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PangoraDropdownField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Neutral900
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(PangoraRadius.ShapeLg)
                .background(Neutral0)
                .border(1.dp, Neutral200, PangoraRadius.ShapeLg)
                .clickable(onClick = onClick)
                .padding(horizontal = PangoraSpace.Md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral900
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = Neutral500
            )
        }
    }
}

@Composable
fun PangoraOtpInput(
    code: String,
    onCodeChange: (String) -> Unit,
    length: Int = 4,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        value = code,
        onValueChange = { next ->
            if (next.length <= length && next.all { it.isDigit() }) {
                onCodeChange(next)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.fillMaxWidth(),
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm, Alignment.CenterHorizontally)
            ) {
                repeat(length) { index ->
                    val char = code.getOrNull(index)?.toString().orEmpty()
                    val isFocused = index == code.length || (index == length - 1 && code.length == length)
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(PangoraRadius.ShapeLg)
                            .background(Neutral0)
                            .border(
                                width = if (isFocused) 2.dp else 1.dp,
                                color = if (isFocused) Primary500 else Neutral200,
                                shape = PangoraRadius.ShapeLg
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                            color = Neutral900,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun PangoraStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    suffix: String = "porsi",
    minValue: Int = 1,
    maxValue: Int = 20,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Neutral0)
                .border(1.dp, Neutral200, CircleShape)
                .clickable(enabled = value > minValue) { onValueChange(value - 1) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Kurangi",
                tint = if (value > minValue) Neutral900 else Neutral200,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = if (suffix.isNotEmpty()) "$value $suffix" else "$value",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Neutral900
        )
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Primary50)
                .border(1.dp, Primary100, CircleShape)
                .clickable(enabled = value < maxValue) { onValueChange(value + 1) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Tambah",
                tint = if (value < maxValue) Primary700 else Neutral200,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

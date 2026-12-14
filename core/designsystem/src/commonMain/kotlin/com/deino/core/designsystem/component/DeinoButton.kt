package com.deino.core.designsystem.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.deino.core.designsystem.theme.DeinoRadius
import com.deino.core.designsystem.theme.DeinoSpacing
import com.deino.core.designsystem.theme.DeinoTheme

enum class DeinoButtonStyle {
    /** Hijau penuh, untuk aksi utama. */
    Primary,

    /** Emas, untuk aksi poin/XP. */
    Secondary,

    /** Putih bergaris tepi dengan label hijau, untuk aksi kedua. */
    Outline,

    /** Merah, untuk aksi yang menghapus data. */
    Danger,
}

/**
 * Tombol 3D khas Deino: ada "bayangan" bawah setebal [DeinoRadius.buttonDepth]
 * yang hilang saat ditekan, sehingga tombol terasa tertekan.
 */
@Composable
fun DeinoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: DeinoButtonStyle = DeinoButtonStyle.Primary,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val (face, onFace, shadow) = when (style) {
        DeinoButtonStyle.Primary -> Triple(colors.primary, colors.onPrimary, DeinoTheme.colors.primaryShadow)
        DeinoButtonStyle.Secondary -> Triple(colors.secondary, colors.onSecondary, DeinoTheme.colors.secondaryShadow)
        DeinoButtonStyle.Outline -> Triple(colors.surfaceContainer, colors.primary, DeinoTheme.colors.outlineShadow)
        DeinoButtonStyle.Danger -> Triple(colors.error, colors.onError, colors.error.copy(red = colors.error.red * 0.7f, green = colors.error.green * 0.7f, blue = colors.error.blue * 0.7f))
    }
    val border = if (style == DeinoButtonStyle.Outline) BorderStroke(1.dp, colors.outlineVariant) else null
    val faceColor = if (enabled) face else colors.surfaceContainerHigh
    val contentColor = if (enabled) onFace else colors.onSurfaceVariant
    val shadowColor = if (enabled) shadow else DeinoTheme.colors.outlineShadow

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth = DeinoRadius.buttonDepth
    val pressOffset by animateDpAsState(if (pressed && enabled) depth else 0.dp)
    val shape = MaterialTheme.shapes.large

    Box(
        modifier = modifier
            .padding(bottom = depth)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        // Lapisan bayangan, digeser ke bawah setebal depth.
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = depth)
                .clip(shape)
                .background(shadowColor),
        )
        // Muka tombol, turun menutup bayangan saat ditekan.
        Box(
            modifier = Modifier
                .offset(y = pressOffset)
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(shape)
                .background(faceColor)
                .then(if (border != null) Modifier.border(border, shape) else Modifier)
                .padding(horizontal = DeinoSpacing.xl, vertical = DeinoSpacing.md),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = contentColor)
        }
    }
}

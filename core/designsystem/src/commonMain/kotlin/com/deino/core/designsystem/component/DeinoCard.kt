package com.deino.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deino.core.designsystem.theme.DeinoTheme

/** Kartu putih bergaris tepi dengan bayangan bawah ala 3D (kartu di Figma Tilawah dan Target). */
@Composable
fun DeinoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = MaterialTheme.shapes.extraLarge
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    Box(modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.matchParentSize().padding(top = 4.dp),
            shape = shape,
            color = DeinoTheme.colors.outlineShadow,
        ) {}
        val body: @Composable () -> Unit = { Column(Modifier.padding(contentPadding), content = content) }
        val cardModifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
        val color = MaterialTheme.colorScheme.surfaceContainerLowest
        if (onClick != null) {
            Surface(onClick = onClick, modifier = cardModifier, shape = shape, color = color, border = border, content = body)
        } else {
            Surface(modifier = cardModifier, shape = shape, color = color, border = border, content = body)
        }
    }
}

package com.example.matterstorage.view.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun AppSurface(
    onClick: () -> Unit = {},
    color: Color = MaterialTheme.colorScheme.surface,
    modifier: Modifier = Modifier,
    content: @Composable (() -> Unit)
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = color,
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        content()
    }
}
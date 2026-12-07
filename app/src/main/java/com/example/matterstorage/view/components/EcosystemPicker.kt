package com.example.matterstorage.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.matterstorage.domain.dto.Ecosystem
import dagger.hilt.codegen.OriginatingElement


@Composable
fun EcosystemPicker(
    selected: List<Ecosystem>,
    onToggle: (Ecosystem) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Ecosystem.entries.forEach { ecosystem ->
            FilterChip(
                selected = ecosystem in selected,
                onClick = { onToggle(ecosystem) },
                label = { Text(ecosystem.displayName) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

@Composable
@Preview
fun EcosystemPickerPreview(){
    EcosystemPicker(
        selected = listOf(Ecosystem.APPLE_HOME, Ecosystem.SMARTTHINGS, Ecosystem.HOME_ASSISTANT),
        onToggle = {},
        modifier = Modifier
    )
}
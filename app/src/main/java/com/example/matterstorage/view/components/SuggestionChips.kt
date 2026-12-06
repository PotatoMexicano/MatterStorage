package com.example.matterstorage.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp

@Composable
fun SuggestionChips(
    value: String,
    suggestions: List<String>,
    onPick: (String) -> Unit
) {
    val focusManager = LocalFocusManager.current

    val filtered = suggestions.filter {
        it.contains(value, ignoreCase = true) && !it.equals(
            value,
            ignoreCase = true
        )
    }.take(5)

    if (filtered.isEmpty()) return

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        items(filtered) { suggestion ->
            SuggestionChip(
                onClick = {
                    onPick(suggestion)
                    focusManager.moveFocus(FocusDirection.Next  )
                },
                label = { Text(suggestion) },
                modifier = Modifier.focusProperties { canFocus = false }
            )
        }
    }
}
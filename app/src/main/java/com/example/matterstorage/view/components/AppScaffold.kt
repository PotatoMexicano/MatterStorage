package com.example.matterstorage.view.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.matterstorage.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,

    modifier: Modifier = Modifier,

    navigation: () -> Unit = {},
    navigationIcon: ImageVector? = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
    navigationDescription: String? = stringResource(R.string.common_backButton_description),

    action: () -> Unit = {},
    actionIcon: ImageVector? = null,
    actionDescription: String? = null,

    floatingActionButtonPosition: FabPosition = FabPosition.Center,
    floatingAction: () -> Unit = {},
    floatingActionIcon: ImageVector? = null,
    floatingActionDescription: String? = null,

    content: @Composable ((PaddingValues) -> Unit),
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    navigationIcon?.let {
                        IconButton(
                            onClick = navigation,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Icon(imageVector = it, contentDescription = navigationDescription)
                        }
                    }
                },
                actions = {
                    actionIcon?.let {
                        IconButton(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            onClick = action,
                        ) {
                            Row {
                                Icon(
                                    imageVector = it,
                                    contentDescription = actionDescription
                                )
                            }
                        }
                    }

                },
            )
        },
        floatingActionButtonPosition = floatingActionButtonPosition ?: FabPosition.Center,
        floatingActionButton = {
            floatingActionIcon?.let {
                FloatingActionButton(
                    onClick = floatingAction,
                    modifier = Modifier.padding(10.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Icon(
                        imageVector = it,
                        contentDescription = floatingActionDescription,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    ) { padding ->
        content(padding)
    }
}
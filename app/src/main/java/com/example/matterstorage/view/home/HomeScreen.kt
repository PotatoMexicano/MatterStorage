package com.example.matterstorage.view.home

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matterstorage.R
import com.example.matterstorage.domain.dto.DeviceItem
import com.example.matterstorage.domain.dto.subtitle
import com.example.matterstorage.ui.theme.MatterStorageTheme
import com.example.matterstorage.view.components.AppScaffold
import com.example.matterstorage.view.components.AppSurface
import com.example.matterstorage.view.components.DeviceIcon
import com.example.matterstorage.view.components.EmptyState

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    navigateToAddDevice: () -> Unit,
    navigateToSettings: () -> Unit,
    navigateToDeviceDetails: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,

        onQueryChange = viewModel::onQueryChange,
        onRoomSelected = viewModel::onRoomSelected,

        navigateToAddDevice = navigateToAddDevice,
        navigateToSettings = navigateToSettings,
        navigateToDeviceDetails = navigateToDeviceDetails
    )
}

@Composable
fun HomeContent(
    uiState: HomeUIState,

    onQueryChange: (String) -> Unit,
    onRoomSelected: (String?) -> Unit,

    navigateToAddDevice: () -> Unit,
    navigateToSettings: () -> Unit,
    navigateToDeviceDetails: (String) -> Unit
) {

    AppScaffold(
        title = stringResource(R.string.home_topBar_title),
        action = navigateToSettings,
        actionIcon = Icons.Default.Settings,
        actionDescription = "Navigate to Settings",
        navigationIcon = null,
        floatingAction = navigateToAddDevice,
        floatingActionDescription = stringResource(R.string.home_addButton_description),
        floatingActionIcon = if (uiState.devices.isNotEmpty()) Icons.Default.Add else null
    ) { padding ->
        Column(modifier = Modifier.padding(top = padding.calculateTopPadding())) {

            if (uiState.devices.isNotEmpty()) {

                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(50.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    singleLine = true,
                    value = uiState.query,
                    onValueChange = { onQueryChange(it) },
                    placeholder = { Text(stringResource(R.string.home_searchField_placeholder)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    })

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedRoom == null,
                            onClick = { onRoomSelected(null) },
                            label = { Text(stringResource(R.string.home_allChip_text)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            )
                        )
                    }
                    items(uiState.rooms) { room ->
                        FilterChip(
                            selected = room == uiState.selectedRoom,
                            onClick = { onRoomSelected(room) },
                            label = { Text(room) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            )
                        )
                    }
                }
            }

            when {
                uiState.isLoading -> Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                uiState.devices.isEmpty() -> EmptyState(
                    title = stringResource(R.string.home_emptyState_title),
                    message = stringResource(R.string.home_emptyState_message),
                    buttonText = stringResource(R.string.home_emptyState_addButton_text),
                    onButtonClick = navigateToAddDevice,
                    modifier = Modifier.weight(1f)
                )

                uiState.visibleDevices.isEmpty() -> EmptyState(
                    title = stringResource(R.string.home_noResults_title),
                    message = stringResource(R.string.home_noResults_message),
                    modifier = Modifier.weight(1f)
                )

                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = padding.calculateBottomPadding() + 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    uiState.groupedDevices.forEach { (room, devices) ->
                        item(key = "header-$room") {
                            Text(
                                text = room ?: stringResource(R.string.common_noRoom_text),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        items(devices, key = { it.id }) { device ->
                            DeviceCard(
                                name = device.name,
                                subtitle = device.subtitle(),
                                icon = painterResource(deviceIconsRes(device.iconKey)),
                                onClick = { navigateToDeviceDetails(device.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceCard(
    modifier: Modifier = Modifier,
    name: String,
    subtitle: String,
    onClick: () -> Unit,
    icon: Painter = painterResource(R.drawable.device_lightbulb)
) {

    AppSurface(onClick = onClick) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.width(14.dp))

            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.weight(1f))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun deviceIconsRes(key: String): Int = DeviceIcon.fromKey(key).res

@Preview(showSystemUi = true)
@Composable
private fun HomeEmptyPreview() {
    MatterStorageTheme {
        HomeContent(
            uiState = HomeUIState(isLoading = false),
            onQueryChange = {},
            onRoomSelected = {},
            navigateToAddDevice = {},
            navigateToSettings = {},
            navigateToDeviceDetails = {}
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun HomeNoResultsPreview() {
    MatterStorageTheme {
        HomeContent(
            uiState = HomeUIState(
                isLoading = false,
                query = "zzz",
                devices = listOf(
                    DeviceItem(
                        id = "1",
                        name = "Lâmpada da sala",
                        brand = "Philips Hue"
                    )
                )
            ),
            onQueryChange = {},
            onRoomSelected = {},
            navigateToAddDevice = {},
            navigateToSettings = {},
            navigateToDeviceDetails = {}
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun HomeResultsPreview() {
    MatterStorageTheme {
        HomeContent(
            uiState = HomeUIState(
                isLoading = false,
                devices = listOf(
                    DeviceItem(
                        id = "1",
                        name = "Lâmpada da sala",
                        brand = "Philips Hue"
                    )
                )
            ),
            onQueryChange = {},
            onRoomSelected = {},
            navigateToAddDevice = {},
            navigateToSettings = {},
            navigateToDeviceDetails = {}
        )
    }
}
package com.example.matterstorage.view.deviceDetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastJoinToString
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matterstorage.R
import com.example.matterstorage.domain.dto.DeviceItem
import com.example.matterstorage.domain.dto.subtitle
import com.example.matterstorage.view.components.AppScaffold
import com.example.matterstorage.view.components.AppSurface
import com.example.matterstorage.view.components.copyToClipboard
import com.example.matterstorage.view.home.deviceIconsRes

@Composable
fun DeviceDetailScreen(
    toBack: () -> Unit,
    navigateToShare: () -> Unit,
    navigateToEdit: () -> Unit,
    viewModel: DeviceDetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val clipLabel = stringResource(R.string.deviceDetail_copyButton_label)
    val device by viewModel.device.collectAsStateWithLifecycle()

    DeviceDetailContent(
        device = device,

        toBack = toBack,
        navigateToShare = navigateToShare,
        onDeleteConfirmed = {
            viewModel.onDeleteConfirmed()
            toBack()
        },
        onEditClick = navigateToEdit,
        onCopyClick = {
            copyToClipboard(context, clipLabel, device?.qrPayload)
        })
}

@Composable
private fun DeviceDetailContent(
    device: DeviceItem?,

    toBack: () -> Unit,
    navigateToShare: () -> Unit,

    onEditClick: () -> Unit = {},
    onCopyClick: () -> Unit = {},
    onDeleteConfirmed: () -> Unit = {},
) {
    var manualRevealed by remember { mutableStateOf(false) }
    val actionDescription = stringResource(R.string.deviceDetail_deleteButton_description)
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (device == null) {
        AppScaffold(
            title = "Não encontrado", navigation = toBack
        ) { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.deviceDetail_notFound_message))
            }
        }
        return
    }

    if (showDeleteDialog) {
        DeleteDeviceDialog(
            onConfirm = {
                showDeleteDialog = false
                onDeleteConfirmed()
            },
            onDismiss = {
                showDeleteDialog = false
            }
        )
    }

    AppScaffold(
        title = device.name,
        navigation = toBack,
        actionDescription = actionDescription,
        actionIcon = Icons.Default.Delete,
        action = { showDeleteDialog = true }
    ) { padding ->

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            AppSurface {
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
                            painter = painterResource(deviceIconsRes(device.iconKey)),
                            contentDescription = null
                        )
                    }

                    Spacer(Modifier.width(14.dp))

                    Column() {
                        Text(
                            device.name,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            device.subtitle(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            device.manualCode?.let { manualCode ->
                Spacer(Modifier.height(15.dp))

                AppSurface {
                    Column(modifier = Modifier.padding(16.dp)) {

                        Spacer(Modifier.height(5.dp))


                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column() {


                                Text(
                                    stringResource(R.string.deviceDetail_manualRow_label),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (manualRevealed) device.manualCode else "*".repeat(12),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    letterSpacing = 6.sp
                                )
                            }

                            Spacer(Modifier.weight(1f))

                            OutlinedButton(onClick = { manualRevealed = !manualRevealed }) {
                                Text(
                                    stringResource(
                                        if (manualRevealed) R.string.deviceDetail_hideButton_text
                                        else R.string.deviceDetail_revealButton_text
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            device.notes?.let { notes ->
                Spacer(Modifier.height(15.dp))

                AppSurface {
                    Column(
                        modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            stringResource(R.string.deviceDetail_notes_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(notes)
                    }
                }
            }

            if (device.ecosystems.isNotEmpty()) {
                Spacer(Modifier.height(15.dp))

                AppSurface {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.deviceDetail_ecosystems_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(device.ecosystems.fastJoinToString(", ") { it.displayName })
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                navigateToShare,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(stringResource(R.string.deviceDetail_showQrButton_text))
            }

            OutlinedButton(onCopyClick, modifier = Modifier.fillMaxWidth()) {
                Text(
                    stringResource(R.string.deviceDetail_copyButton_text),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedButton(onEditClick, modifier = Modifier.fillMaxWidth()) {
                Text(
                    stringResource(R.string.deviceDetail_editButton_text),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun DeleteDeviceDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.deviceDetail_deleteDialog_title)) },
        text = { Text(stringResource(R.string.deviceDetail_deleteDialog_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    stringResource(R.string.deviceDetail_deleteDialog_confirmText),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancelButton_text))
            }
        })
}

@Preview(showSystemUi = true)
@Composable
private fun DeviceDetailPreview() {
    DeviceDetailContent(
        device = DeviceItem(
            id = "1",
            name = "Lâmpada da sala",
            iconKey = "lightbulb",
            roomName = "Sala",
            brand = "Philips Hue",
            model = "A19 Color",
            qrPayload = "MT:TESTE-LAMPADA",
            manualCode = "3497011233",
            notes = "Etiqueta atrás da base",
            ecosystems = emptyList(),
        ), toBack = {}, navigateToShare = {}, onDeleteConfirmed = {})
}

@Preview(showSystemUi = true)
@Composable
private fun DeviceDetailEmptyPreview() {
    DeviceDetailContent(
        device = null,
        navigateToShare = {},
        toBack = {}
    )
}

@Preview(showSystemUi = true)
@Composable
private fun DeviceDetailAlertDialogreview() {
    DeleteDeviceDialog({}, {})
}
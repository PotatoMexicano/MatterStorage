package com.example.matterstorage.view.deviceShare

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matterstorage.R
import com.example.matterstorage.domain.dto.DeviceItem
import com.example.matterstorage.view.components.AppScaffold
import com.example.matterstorage.view.components.generateQrBitmap

@Composable
fun DeviceShareScreen(
    viewModel: DeviceShareViewModel = hiltViewModel(),
    toBack: () -> Unit,
) {
    val device by viewModel.device.collectAsStateWithLifecycle()

    device?.let { device ->
        DeviceShareContent(
            toBack = toBack,
            device = device
        )
    }
}

@Composable
private fun DeviceShareContent(
    device: DeviceItem,
    toBack: () -> Unit
) {
    val actionDescription = stringResource(R.string.deviceShare_closeButton_description)
    val qrBitmap = remember(device.qrPayload) {
        generateQrBitmap(device.qrPayload)
    }

    AppScaffold(
        title = device.name,
        navigation = toBack,
        navigationIcon = Icons.Default.Close,
        navigationDescription = actionDescription,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.weight(1f))

            Image(
                bitmap = qrBitmap.asImageBitmap(),
                contentDescription = stringResource(
                    R.string.deviceShare_qrImage_description,
                    device.name
                ),
                modifier = Modifier.size(280.dp)
            )

            device.manualCode?.let { manualCode ->

                Spacer(Modifier.height(20.dp))

                Text(
                    manualCode.trim(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.weight(1f))

            Text(
                stringResource(R.string.deviceShare_brightness_text),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun DeviceSharePreview() {
    DeviceShareContent(
        toBack = {},
        device = DeviceItem(
            id = "01",
            name = "Lâmpada da sala",
            manualCode = "1234-1234-123",
            brand = "Lemon",
            roomName = "Lemon",
            model = "Lemon",
            qrPayload = "MT:2038238"
        )
    )
}
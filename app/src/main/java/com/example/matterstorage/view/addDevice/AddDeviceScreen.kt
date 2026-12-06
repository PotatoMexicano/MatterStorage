package com.example.matterstorage.view.addDevice

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.matterstorage.R
import com.example.matterstorage.view.components.AppScaffold
import com.example.matterstorage.view.components.AppSurface
import com.example.matterstorage.view.components.startQrScan

@Composable
fun AddDeviceScreen(
    toBack: () -> Unit,
    onManualClick: () -> Unit,
    onScanned: (String) -> Unit
) {
    val context = LocalContext.current

    AddDeviceContent(
        toBack,
        onManualClick,
        onScanClick = { startQrScan(context, onScanned) }
    )
}

@Composable
private fun AddDeviceContent(
    toBack: () -> Unit,
    onManualClick: () -> Unit,
    onScanClick: () -> Unit
) {

    val options = listOf<AddDeviceOption>(
        AddDeviceOption(
            title = stringResource(R.string.addDevice_scanOption_text),
            subTitle = stringResource(R.string.addDevice_scanOption_hint),
            icon = R.drawable.qr_code,
            navigate = onScanClick
        ),
        AddDeviceOption(
            title = stringResource(R.string.addDevice_manualOption_text),
            subTitle = stringResource(R.string.addDevice_manualOption_hint),
            icon = R.drawable.notes,
            navigate = onManualClick
        ),
    )

    AppScaffold(
        title = stringResource(R.string.addDevice_topBar_title),
        navigation = toBack,
    ) { padding ->

        Column(Modifier.padding(padding)) {

            Spacer(Modifier.height(15.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier.padding(horizontal = 15.dp)
            ) {
                Text(
                    text = stringResource(R.string.addDevice_question_text),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(20.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {

                itemsIndexed(options) { index, option ->
                    AddDeviceCard(option, index == 0, option.navigate)
                }
            }
        }


    }
}

@Composable
private fun AddDeviceCard(
    addDeviceOption: AddDeviceOption,
    isDefaultOption: Boolean = false,
    navigate: () -> Unit
) {

    val accentColor = when (isDefaultOption) {
        true -> MaterialTheme.colorScheme.primary
        false -> MaterialTheme.colorScheme.surface
    }

    val titleColor = when (isDefaultOption) {
        true -> MaterialTheme.colorScheme.onPrimary
        false -> MaterialTheme.colorScheme.onSurface
    }

    val subtitleColor = when (isDefaultOption) {
        true -> MaterialTheme.colorScheme.primaryContainer
        false -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val icon: Painter = painterResource(addDeviceOption.icon)

    AppSurface(
        onClick = navigate,
        color = accentColor,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )
            {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.width(14.dp))

            Column {
                Text(
                    text = addDeviceOption.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor
                )

                Text(
                    text = addDeviceOption.subTitle ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor
                )
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun AddDevicePreview() {
    AddDeviceContent(
        {},
        {},
        {}
    )
}
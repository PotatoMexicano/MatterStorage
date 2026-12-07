package com.example.matterstorage.view.addDeviceDetails

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matterstorage.R
import com.example.matterstorage.domain.dto.Ecosystem
import com.example.matterstorage.domain.matter.QrError
import com.example.matterstorage.view.components.AppScaffold
import com.example.matterstorage.view.components.EcosystemPicker
import com.example.matterstorage.view.components.IconPicker
import com.example.matterstorage.view.components.SuggestionChips
import java.util.Locale

@Composable
fun AddDeviceDetailsScreen(
    viewModel: AddDeviceDetailsViewModel = hiltViewModel(),
    toBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()

    AddDeviceDetailsContent(
        uiState = uiState,

        suggestions,

        toBack = toBack,

        onSaveClick = { viewModel.onSaveClick(onSaved = toBack) },
        onDuplicateConfirmed = { viewModel.onDuplicateConfirmed(onSaved = toBack) },
        onDuplicateDismiss = viewModel::onDuplicateDimiss,

        onModelChange = viewModel::onModelChange,
        onNameChange = viewModel::onNameChange,
        onRoomChange = viewModel::onRoomChange,
        onBrandChange = viewModel::onBrandChange,
        onQRCodeChange = viewModel::onQRCodeChange,
        onManualCodeChange = viewModel::onManualCodeChange,
        onIconChange = viewModel::onIconChange,
        onEcosystemToggle = viewModel::onEcosystemToggled
    )
}

@Composable
fun AddDeviceDetailsContent(
    uiState: AddDeviceDetailsUIState,

    suggestions: FormSuggestions,

    onNameChange: (String) -> Unit = {},
    onRoomChange: (String) -> Unit = {},
    onBrandChange: (String) -> Unit = {},
    onModelChange: (String) -> Unit = {},
    onQRCodeChange: (String) -> Unit = {},
    onManualCodeChange: (String) -> Unit = {},
    onIconChange: (String) -> Unit = {},
    onEcosystemToggle: (Ecosystem) -> Unit = {},

    onSaveClick: () -> Unit = {},
    onDuplicateConfirmed: () -> Unit = {},
    onDuplicateDismiss: () -> Unit = {},
    toBack: () -> Unit = {}
) {

    uiState.duplicateName?.let { existingName ->
        AlertDialog(
            onDismissRequest = onDuplicateDismiss,
            title = { Text(stringResource(R.string.addDeviceDetails_duplicateDialog_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.addDeviceDetails_duplicateDialog_message,
                        existingName
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = onDuplicateConfirmed) {
                    Text(stringResource(R.string.addDeviceDetails_duplicateDialog_confirmText))
                }
            },
            dismissButton = {
                TextButton(onClick = onDuplicateDismiss) {
                    Text(stringResource(R.string.common_cancelButton_text))
                }
            }
        )
    }

    AppScaffold(
        title = stringResource(R.string.addDeviceDetails_topBar_title),
        modifier = Modifier.imePadding(),
        navigation = toBack
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            Text(
                text = stringResource(R.string.addDeviceDetails_iconPicker_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 8.dp)
            )
            IconPicker(
                selectedKey = uiState.iconKey,
                onSelect = onIconChange,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            FormField(
                label = stringResource(R.string.addDeviceDetails_nameField_label),
                value = uiState.name,
                onValueChange = onNameChange,
                isError = uiState.nameError,
                supportingText = if (uiState.nameError) stringResource(R.string.addDeviceDetails_nameField_error) else null
            )

            FormField(
                label = stringResource(R.string.addDeviceDetails_roomField_label),
                value = uiState.room,
                onValueChange = onRoomChange
            )
            SuggestionChips(
                value = uiState.room,
                suggestions = suggestions.rooms,
                onPick = onRoomChange
            )

            FormField(
                label = stringResource(R.string.addDeviceDetails_brandField_label),
                value = uiState.brand,
                onValueChange = onBrandChange
            )
            SuggestionChips(
                value = uiState.brand,
                suggestions = suggestions.brands,
                onPick = onBrandChange
            )

            FormField(
                label = stringResource(R.string.addDeviceDetails_modelField_label),
                value = uiState.model,
                onValueChange = onModelChange
            )
            SuggestionChips(
                value = uiState.model,
                suggestions = suggestions.models,
                onPick = onModelChange
            )

            FormField(
                label = stringResource(R.string.addDeviceDetails_qrField_label),
                value = uiState.qrCode.removePrefix("MT:"),
                onValueChange = onQRCodeChange,
                prefix = "MT:",
                isError = uiState.qrError != null,
                capitalization = KeyboardCapitalization.Characters,
                supportingText = qrSupportingText(uiState)
            )

            FormField(
                label = stringResource(R.string.addDeviceDetails_manualField_label),
                value = uiState.manualCode,
                onValueChange = onManualCodeChange,
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Number
            )

            Text(
                text = stringResource(R.string.addDeviceDetails_ecosystemPicker_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp)
            )
            EcosystemPicker(
                selected = uiState.ecosystems,
                onToggle = onEcosystemToggle
            )

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                OutlinedButton(
                    toBack, modifier = Modifier.weight(1f),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        stringResource(R.string.common_cancelButton_text),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.width(10.dp))

                Button(
                    onSaveClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(stringResource(R.string.addDeviceDetails_saveButton_text))
                }
            }

        }
    }
}

@Composable
fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    prefix: String? = null,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
) {
    val shape = RoundedCornerShape(12.dp)
    var focused by remember { mutableStateOf(false) }

    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        focused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it) } },
            singleLine = singleLine,
            isError = isError,
            shape = shape,
            leadingIcon = prefix?.let {
                {
                    Text(
                        text = it,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                imeAction = imeAction,
                keyboardType = keyboardType,
                capitalization = capitalization
            ),
            visualTransformation = visualTransformation,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                errorContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, shape)
                .onFocusChanged { focused = it.isFocused }
        )

        if (supportingText != null) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
private fun qrSupportingText(state: AddDeviceDetailsUIState): String? {
    state.qrError?.let { error ->
        return stringResource(
            when (error) {
                QrError.MISSING_PREFIX -> R.string.addDeviceDetails_qrField_errorNotMatter
                QrError.TOO_SHORT -> R.string.addDeviceDetails_qrField_errorIncomplete
                QrError.INVALID_CHARACTER -> R.string.addDeviceDetails_qrField_errorCharacters
                QrError.INVALID_LENGTH,
                QrError.VALUE_OVERFLOW -> R.string.addDeviceDetails_qrField_errorFormat
            }
        )
    }

    val valid = state.qrValid ?: return null

    return if (valid.warnings.isEmpty()) {
        stringResource(
            R.string.addDeviceDetails_qrField_validHint,
            valid.payload.vendorId.toHex4(),
            valid.payload.productId.toHex4()
        )
    } else {
        stringResource(R.string.addDeviceDetails_qrField_warningHint)
    }
}

private fun Int.toHex4(): String = String.format(Locale.ROOT, "0x%04X", this)

@Preview(showSystemUi = true)
@Composable
fun AddDeviceDetailsPreview() {
    AddDeviceDetailsContent(
        toBack = {},
        uiState = AddDeviceDetailsUIState(
            name = "Lâmpada da sala",
            qrCode = "MT:Y.K9042C00KA0648G00"
        ),
        suggestions = FormSuggestions(
            brands = listOf("Tuya", "Sonoff"),
            rooms = listOf("LivingRoom", "Bedroom", "Garage"),
            models = listOf("ZB-0012", "ZB-102", "M182")
        ),
        onModelChange = {},
        onSaveClick = {},
        onQRCodeChange = {},
        onManualCodeChange = {},
        onBrandChange = {},
        onNameChange = {},
        onRoomChange = {},
    )
}

@Preview(showSystemUi = true)
@Composable
fun AddDeviceDetailsErrorPreview() {
    AddDeviceDetailsContent(
        toBack = {},
        uiState = AddDeviceDetailsUIState(
            name = "Lâmpada da sala",
            qrCode = "MT:Y.K90",
            qrChecked = true
        ),
        suggestions = FormSuggestions(
            brands = listOf("Tuya", "Sonoff"),
            rooms = listOf("LivingRoom", "Bedroom", "Garage"),
            models = listOf("ZB-0012", "ZB-102", "M182")
        ),
        onModelChange = {},
        onSaveClick = {},
        onQRCodeChange = {},
        onManualCodeChange = {},
        onBrandChange = {},
        onNameChange = {},
        onRoomChange = {},
    )
}
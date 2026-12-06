package com.example.matterstorage.view.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matterstorage.R
import com.example.matterstorage.view.components.AppScaffold
import com.example.matterstorage.view.components.AppSurface

@Composable
fun SettingsScreen(
    toBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        uiState = uiState,
        toBack = toBack,
        onThemeChanged = viewModel::onThemeChange,
        onBiometricChanged = viewModel::onBiometricChange
    )
}

@Composable
private fun SettingsContent(
    uiState: SettingsUIState,
    toBack: () -> Unit,
    onThemeChanged: (ThemeOption) -> Unit,
    onBiometricChanged: (Boolean) -> Unit
) {

    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val languageName = remember(locale) {
        locale.getDisplayName(locale).replaceFirstChar { it.titlecase(locale) }
    }
    val versionName = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }

    AppScaffold(
        title = stringResource(R.string.settings_topBar_title),
        navigation = toBack
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            Spacer(Modifier.height(15.dp))
            Text(
                text = stringResource(R.string.settings_appearanceSection_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 5.dp)
            )
            AppSurface {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    Column() {
                        Text(
                            text = stringResource(R.string.settings_themeSelector_label),
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(5.dp))

                        val options = ThemeOption.entries
                        val selectedIndex = options.indexOf(uiState.theme)

                        SingleChoiceSegmentedButtonRow {
                            options.forEachIndexed { index, option ->
                                SegmentedButton(
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = options.size
                                    ),
                                    contentPadding = PaddingValues(
                                        horizontal = 20.dp
                                    ),
                                    onClick = { onThemeChanged(option) },
                                    selected = index == selectedIndex,
                                    label = {
                                        Text(
                                            when (option) {
                                                ThemeOption.DARK -> stringResource(R.string.settings_darkThemeOption_text)
                                                ThemeOption.LIGHT -> stringResource(R.string.settings_lightThemeOption_text)
                                                ThemeOption.SYSTEM -> stringResource(R.string.settings_systemThemeOption_text)
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(15.dp))

            Text(
                text = stringResource(R.string.settings_securitySection_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 5.dp)
            )
            AppSurface {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    Column() {
                        Text(
                            text = stringResource(R.string.settings_biometricSwitch_label),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.settings_biometricSwitch_hint),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    Switch(
                        checked = uiState.biometricEnabled,
                        onCheckedChange = { onBiometricChanged(it) })
                }
            }

            Spacer(Modifier.height(15.dp))
            Text(
                text = stringResource(R.string.settings_languageSection_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 5.dp)
            )
            AppSurface(onClick = { openLanguageSettings(context) }) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = stringResource(R.string.settings_languageRow_label),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    Text(languageName)
                }
            }

            Spacer(Modifier.weight(1f))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(stringResource(R.string.app_name), fontWeight = FontWeight.SemiBold)

                Text(stringResource(R.string.settings_version_text, versionName), fontSize = 12.sp)

                Text(
                    text = stringResource(
                        R.string.settings_copyright_text,
                        stringResource(R.string.app_name)
                    ), fontSize = 10.sp
                )

                Text(text = stringResource(R.string.settings_rightsReserved_text), fontSize = 10.sp)
            }


        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun SettingsPreview() {
    SettingsContent(
        uiState = SettingsUIState(theme = ThemeOption.DARK),
        toBack = {},
        onThemeChanged = {},
        onBiometricChanged = {}
    )
}
package com.example.composepractice.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview
@Composable
fun SettingsScreen(
    isDarkModeEnabled: Boolean,
    onDarkThemeChange: () -> Unit,
    isSettingsVisible: Boolean,
    onSettingsDissmissed: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isDarkModeEnabled = remember { mutableStateOf(isDarkModeEnabled) }
    AlertDialog(
        modifier = Modifier.wrapContentSize(),
        onDismissRequest = { onSettingsDissmissed.invoke() },
        title = {
            Text("Settings")
        },
        text = {
            HorizontalDivider()
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Spacer(modifier = Modifier.heightIn(16.dp))
                Text("Dark Mode Preferences")
                Spacer(modifier = Modifier.heightIn(8.dp))
                ThemeRadioButton(
                    isSelected = isDarkModeEnabled.value,
                    onClick = {
                        isDarkModeEnabled.value = !isDarkModeEnabled.value
                        onDarkThemeChange.invoke()
                    },
                    text = "Toggle Dark Mode",
                    onDarkThemeChange = onDarkThemeChange
                )

                ThemeRadioButton(
                    isSelected = !isDarkModeEnabled.value,
                    onClick = {
                        isDarkModeEnabled.value = false
                        onDarkThemeChange.invoke()
                    },
                    text = "Disable Dark Mode",
                    onDarkThemeChange
                )

            }

        },
        confirmButton = {
            TextButton(onClick = { onSettingsDissmissed.invoke() }) {
                Text(
                    "Confirm",
                    modifier = Modifier.widthIn(max = configuration.screenWidthDp.dp - 32.dp)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { onSettingsDissmissed.invoke() }) {
                Text(
                    "Cancel",
                    modifier = Modifier.widthIn(max = configuration.screenWidthDp.dp - 32.dp)
                )
            }
        })

}

@Composable
fun ColumnScope.ThemeRadioButton(
    isSelected: Boolean,
    onClick: () -> Unit,
    text: String,
    onDarkThemeChange: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = onClick
            )
    ) {
        RadioButton(selected = isSelected, onClick = null)
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}
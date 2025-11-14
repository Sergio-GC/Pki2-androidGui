package ch.zemog.ki2.gui.widget

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.zemog.ki2.R
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Ki2TimePicker(
    visible: Boolean,
    onVisibleChange: (Boolean) -> Unit,
    time: LocalTime?,
    onTimeChange: (LocalTime) -> Unit,
    onConfirm: () -> Unit,
    onClick: () -> Unit
) {
    // State for the time picker - use current time as default if null
    val defaultTime = time ?: LocalTime.now()
    val timePickerState = rememberTimePickerState(defaultTime.hour, defaultTime.minute, true)

    // Compact time display button
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.padding(0.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_clock),
            contentDescription = "Pick a time",
            tint = if (time == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.padding(4.dp))
        Text(
            text = time?.let { String.format("%02d:%02d", it.hour, it.minute) } ?: "--:--",
            style = MaterialTheme.typography.bodyLarge,
            color = if (time == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
        )
    }

    // Show dialog when visible
    if (visible) {
        AlertDialog(
            onDismissRequest = { onVisibleChange(false) },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_clock),
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(stringResource(R.string.select_time))
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TimeInput(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            timeSelectorUnselectedContainerColor = Color.Transparent,
                            timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurface,
                            timeSelectorSelectedContainerColor = Color.Transparent,
                            timeSelectorSelectedContentColor = MaterialTheme.colorScheme.onSurface,
                            containerColor = Color.Transparent,
                            selectorColor = MaterialTheme.colorScheme.primary,
                            periodSelectorBorderColor = MaterialTheme.colorScheme.outline,
                            periodSelectorSelectedContainerColor = MaterialTheme.colorScheme.primary,
                            periodSelectorSelectedContentColor = MaterialTheme.colorScheme.onSurface,
                            periodSelectorUnselectedContainerColor = Color.Transparent,
                            periodSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTimeChange(LocalTime.of(timePickerState.hour, timePickerState.minute))
                        onConfirm()
                        onVisibleChange(false)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onVisibleChange(false) }
                ) {
                    Text(stringResource(R.string.action_dismiss))
                }
            }
        )
    }
}
package ch.zemog.ki2.gui.widget

import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Ki2DatePicker(
    visible: Boolean,
    onVisibleChange: (Boolean) -> Unit,
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    onConfirm: () -> Unit
) {
    // Assign current date to the initial state --> The date picker will by default display the current day
    val currentDate = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = currentDate)

    if(!visible)
        return

    DatePickerDialog(
        onDismissRequest = { onVisibleChange(false) },
        confirmButton = {
            Button(
                onClick = {
                    onDateChange(Instant.ofEpochMilli(datePickerState.selectedDateMillis!!).atZone(
                        ZoneId.systemDefault()).toLocalDate())
                    onConfirm()
                    onVisibleChange(false)
                }
            ) { Text(text = "Confirm") }
        },

        dismissButton = {
            Button( onClick = { onVisibleChange(false) } ) {
                Text(text = "Dismiss")
            }
        },

    ) {
        DatePicker(state = datePickerState)
    }
}
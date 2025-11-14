package ch.zemog.ki2.gui.widget

import androidx.compose.foundation.background
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ExposedDropdownMenuBox
import androidx.compose.material.ExposedDropdownMenuDefaults
import androidx.compose.material.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun Ki2DropdownSelector(
    modifier: Modifier = Modifier,
    defaultLabel: String,
    values: Map<Int, String>,
    selectedId: Int?,
    onSelected: (Int) -> Unit,
    label: @Composable () -> Unit = {}
){
    val expanded = remember { mutableStateOf(false) }
    val text = values[selectedId] ?: defaultLabel

    ExposedDropdownMenuBox(
        modifier = modifier,
        expanded = expanded.value,
        onExpandedChange = { expanded.value = it }
    ) {
        Ki2OutlinedTextField(
            initialValue = text,
            readonly = true,
            label = label,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded.value) }
        )

        ExposedDropdownMenu(
            modifier = Modifier.background(color = MaterialTheme.colorScheme.surfaceVariant),
            expanded = expanded.value,
            onDismissRequest = { expanded.value = false }
        ) {
            values.forEach { (id, name) ->
                DropdownMenuItem (
                    modifier = Modifier.background(color = MaterialTheme.colorScheme.surfaceVariant),
                    onClick = {
                        onSelected(id)
                        expanded.value = false
                    }
                ) {
                    Text(name)
                }
            }
        }
    }
}
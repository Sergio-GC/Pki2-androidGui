package ch.zemog.ki2.gui.widget

import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ExposedDropdownMenuBox
import androidx.compose.material.ExposedDropdownMenuDefaults
import androidx.compose.material.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun Ki2DropdownSelector(
    defaultLabel: String,
    values: Map<Int, String>,
    selectedId: Int?,
    onSelected: (Int) -> Unit
){
    val expanded = remember { mutableStateOf(false) }
    val text = values[selectedId] ?: defaultLabel

    ExposedDropdownMenuBox(
        expanded = expanded.value,
        onExpandedChange = { expanded.value = it }
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { },
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded.value) }
        )

        ExposedDropdownMenu(
            expanded = expanded.value,
            onDismissRequest = { expanded.value = false }
        ) {
            values.forEach { (id, name) ->
                DropdownMenuItem (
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
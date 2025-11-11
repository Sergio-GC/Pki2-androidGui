package ch.zemog.ki2.gui.widget

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.core.graphics.toColorLong
import ch.zemog.ki2.R

@Composable
fun Ki2OutlinedTextField(
    modifier: Modifier = Modifier,
    initialValue: String = "",
    onValueChange: (String) -> Unit = {},
    placeholder: @Composable () -> Unit = {},
    label: @Composable () -> Unit = {},
    readonly: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = null
){
    OutlinedTextField(
        modifier = modifier,
        value = initialValue,
        onValueChange = onValueChange,
        readOnly = readonly,
        label = label,
        placeholder = placeholder,
        trailingIcon = trailingIcon,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colorResource(R.color.app_bar_color)
        )
    )
}
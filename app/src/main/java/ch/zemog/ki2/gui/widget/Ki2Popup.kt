package ch.zemog.ki2.gui.widget

import androidx.compose.foundation.background
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import ch.zemog.ki2.R

@Composable
fun Ki2Popup(
    visible: Boolean = false,
    title: String,
    message: String,
    onConfirm: () -> Unit = {},
    onDismiss: () -> Unit = {}
){
    if (!visible) return

    AlertDialog(
        modifier = Modifier.background(
            color = MaterialTheme.colorScheme.surface
        ),
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontSize = MaterialTheme.typography.titleLarge.fontSize
            )
        },
        text = {
            Text(
                text = message,
                fontSize = MaterialTheme.typography.bodyLarge.fontSize
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = stringResource(R.string.action_confirm),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    )
}
package ch.zemog.ki2.gui.widget

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun Ki2IconButton(
    modifier: Modifier = Modifier,
    buttonColor: Color = Color.Transparent,
    contentColor: Color = Color.White,
    icon: ImageVector = Icons.Rounded.Warning ,
    onClick: () -> Unit = {}
){
    IconButton(
        onClick = onClick,
        colors = IconButtonColors(
            containerColor = buttonColor,
            contentColor = contentColor,
            disabledContainerColor = Color.Gray,
            disabledContentColor = Color.Black
        )
    ) {
        Icon(
            imageVector = icon,
            tint = contentColor,
            contentDescription = null
        )
    }
}
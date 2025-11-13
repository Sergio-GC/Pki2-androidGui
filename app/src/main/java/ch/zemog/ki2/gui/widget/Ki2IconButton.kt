package ch.zemog.ki2.gui.widget

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import ch.zemog.ki2.R

@Composable
fun Ki2IconButton(
    modifier: Modifier = Modifier,
    buttonColor: Color = Color.Transparent,
    contentColor: Color = Color.White,
    icon: Painter = painterResource(R.drawable.ic_plus),
    onClick: () -> Unit = {}
){
    IconButton(
        modifier = modifier,
        onClick = onClick,
        colors = IconButtonColors(
            containerColor = buttonColor,
            contentColor = contentColor,
            disabledContainerColor = Color.Gray,
            disabledContentColor = Color.Black
        )
    ) {
        Icon(
            painter = icon,
            tint = contentColor,
            contentDescription = null
        )
    }
}
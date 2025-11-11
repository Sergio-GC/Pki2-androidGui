package ch.zemog.ki2.gui.screen.price

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.zemog.ki2.gui.screen.Screen
import ch.zemog.ki2.gui.widget.TopBar

@Composable
fun PricesListScreen(
    onBackNavClicked: () -> Unit = {},
    onMenuClicked: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopBar(
                title = stringResource(Screen.Prices.titleResId),
                onBackNavClicked = onBackNavClicked,
                onMenuClicked = onMenuClicked
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Prices List Screen - Coming Soon")
        }
    }
}

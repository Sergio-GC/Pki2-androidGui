package ch.zemog.ki2.gui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.zemog.ki2.R
import ch.zemog.ki2.gui.screen.Screen

data class DrawerMenuItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun AppDrawerContent(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onCloseDrawer: () -> Unit
) {
    val menuItems = listOf(
        DrawerMenuItem(
            title = stringResource(Screen.Home.titleResId),
            route = Screen.Home.route,
            icon = Icons.Default.Home
        ),
        DrawerMenuItem(
            title = stringResource(Screen.Kids.titleResId),
            route = Screen.Kids.route,
            icon = Icons.Default.Face
        ),
        DrawerMenuItem(
            title = stringResource(Screen.Prices.titleResId),
            route = Screen.Prices.route,
            icon = Icons.Default.Create
        )
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Scaffold(
            modifier = Modifier.fillMaxWidth(0.75f)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(innerPadding)
            ) {
                // Drawer header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorResource(R.color.app_bar_color))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Ki2",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Daycare Management",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                HorizontalDivider()

                Spacer(modifier = Modifier.height(8.dp))

                // Menu items
                menuItems.forEach { item ->
                    val selected = currentRoute == item.route

                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        },
                        selected = selected,
                        onClick = {
                            onNavigate(item.route)
                            onCloseDrawer()
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = colorResource(R.color.app_bar_color).copy(alpha = 0.2f),
                            selectedTextColor = colorResource(R.color.app_bar_color),
                            selectedIconColor = colorResource(R.color.app_bar_color)
                        )
                    )
                }
            }
        }
    }
}

package ch.zemog.ki2.gui.widget

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import ch.zemog.ki2.R
import ch.zemog.ki2.gui.screen.Screen

data class DrawerMenuItem(
    val title: String,
    val route: String,
    val icon: Painter
)

enum class Language(val code: String, val displayName: String, val flag: String) {
    ENGLISH("en", "English", "🇺🇸"),
    SPANISH("es", "Español", "🇪🇸"),
    FRENCH("fr", "Français", "🇨🇭")
}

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
            icon = painterResource(R.drawable.ic_home)
        ),
        DrawerMenuItem(
            title = stringResource(Screen.Kids.titleResId),
            route = Screen.Kids.route,
            icon = painterResource(R.drawable.ic_baby)
        ),
//        DrawerMenuItem(
//            title = stringResource(Screen.Prices.titleResId),
//            route = Screen.Prices.route,
//            icon = painterResource(R.drawable.ic_home)
//        ),
        DrawerMenuItem(
            title = stringResource(Screen.WDaysHistory.titleResId),
            route = Screen.WDaysHistory.route,
            icon = painterResource(R.drawable.ic_history)
        ),
        DrawerMenuItem(
            title = stringResource(Screen.CalculateWDays.titleResId),
            route = Screen.CalculateWDays.route,
            icon = painterResource(R.drawable.ic_calculator)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Scaffold(
            modifier = Modifier.fillMaxWidth(0.75f)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(innerPadding)
            ) {
                // Drawer header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = MaterialTheme.colorScheme.primary)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Ki2",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Daycare Management",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary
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
                                painter = item.icon,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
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

                Spacer(modifier = Modifier.weight(1f))

                // Language selector
                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .background(color = MaterialTheme.colorScheme.surfaceVariant)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.language_selector_title),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Language.entries.forEach { language ->
                            LanguageButton(
                                language = language,
                                isSelected = AppCompatDelegate.getApplicationLocales().get(0)?.language == language.code,
                                onClick = {
                                    val localeList = LocaleListCompat.forLanguageTags(language.code)
                                    AppCompatDelegate.setApplicationLocales(localeList)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageButton(
    language: Language,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .padding(4.dp)
                .size(50.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) {
                        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f) //colorResource(R.color.app_bar_color).copy(alpha = 0.15f)
                    } else {
                        Color.Transparent
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = language.flag,
                fontSize = 28.sp,
                textAlign = TextAlign.Center
            )
        }
        Text(
            modifier = Modifier.padding(top = 4.dp),
            text = language.displayName,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 10.sp,
            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

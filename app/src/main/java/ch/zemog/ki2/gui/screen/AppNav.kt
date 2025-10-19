package ch.zemog.ki2.gui.screen

import android.R.attr.type
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavArgument
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ch.zemog.ki2.gui.screen.wday.WDayListScreen
import ch.zemog.ki2.gui.screen.wday.WDaysEditScreen

@Composable
fun AppNav(
    modifier: Modifier = Modifier
){
    val nav = rememberNavController()

    NavHost(
        navController = nav,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(
            route = Screen.Home.route
        ) {
            WDayListScreen(onClick = { id ->
                nav.navigate("${Screen.EditWDay.route}/$id")
            })
        }
        composable(
            route = "${Screen.EditWDay.route}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType})
        ) { navBackStackEntry ->
            val id = navBackStackEntry.arguments!!.getInt("id")
            WDaysEditScreen(
                id = id
            )
        }
    }
}
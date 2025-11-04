package ch.zemog.ki2.gui.screen

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ch.zemog.ki2.gui.screen.wday.WDayListScreen
import ch.zemog.ki2.gui.screen.wday.WDaysEditScreen

@Composable
fun AppNav(){
    val nav = rememberNavController()

    NavHost(
        navController = nav,
        startDestination = Screen.Home.route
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
                id = id,
                onBackNavClicked = { nav.navigateUp() }
            )
        }
    }
}
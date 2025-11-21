package ch.zemog.ki2.gui.screen

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ch.zemog.ki2.gui.screen.kid.KidsListScreen
import ch.zemog.ki2.gui.screen.price.PricesListScreen
import ch.zemog.ki2.gui.screen.wday.WDayListScreen
import ch.zemog.ki2.gui.screen.wday.WDaysEditScreen
import ch.zemog.ki2.gui.widget.AppDrawerContent
import kotlinx.coroutines.launch
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import ch.zemog.ki2.gui.screen.kid.KidEditScreen
import ch.zemog.ki2.gui.screen.wday.WDayCalculationScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.zemog.ki2.gui.screen.wday.HistoryView
import ch.zemog.ki2.gui.screen.wday.InvoiceScreen
import ch.zemog.ki2.gui.viewmodel.SharedInvoiceViewModel

@Composable
fun AppNav(){
    val nav = rememberNavController()
    val sharedInvoiceViewModel: SharedInvoiceViewModel = viewModel()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navBackStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    // Use RTL layout direction to position drawer on the right
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            scrimColor = Color.Black.copy(alpha = 0.5f),
            drawerContent = {
                // Reset layout direction to LTR for drawer content
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    AppDrawerContent(
                        currentRoute = currentRoute.split("/").firstOrNull() ?: Screen.Home.route,
                        onNavigate = { route ->
                            nav.navigate(route) {
                                popUpTo(Screen.Home.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onCloseDrawer = {
                            scope.launch { drawerState.close() }
                        }
                    )
                }
            },
            gesturesEnabled = true
        ) {
            // Reset layout direction to LTR for main content
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        NavHost(
            navController = nav,
            startDestination = Screen.Home.route
        ) {
            composable(
                route = Screen.Home.route
            ) {
                WDayListScreen(
                    onClick = { id ->
                        nav.navigate("${Screen.EditWDay.route}/$id")
                    },
                    onMenuClicked = {
                        scope.launch { drawerState.open() }
                    }
                )
            }
            composable(
                route = "${Screen.EditWDay.route}/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType})
            ) { navBackStackEntry ->
                val id = navBackStackEntry.arguments!!.getInt("id")
                WDaysEditScreen(
                    id = id,
                    onBackNavClicked = {
                        nav.popBackStack()
                    },
                    onMenuClicked = {
                        scope.launch { drawerState.open() }
                    }
                )
            }
            composable(
                route = Screen.WDaysHistory.route
            ) {
                HistoryView(
                    onBackNavClicked = { nav.popBackStack() },
                    onMenuClicked = { scope.launch { drawerState.open() } },
                    onClick = { id ->
                        nav.navigate("${Screen.EditWDay.route}/$id")
                    }
                )
            }
            composable(
                route = Screen.Kids.route
            ) {
                KidsListScreen(
                    onBackNavClicked = {
                        nav.popBackStack()
                    },
                    onMenuClicked = {
                        scope.launch { drawerState.open() }
                    },
                    onClick = { id ->
                        nav.navigate("${Screen.EditKid.route}/$id")
                    }
                )
            }
            composable(
                route = Screen.Prices.route
            ) {
                PricesListScreen(
                    onBackNavClicked = {
                        nav.popBackStack()
                    },
                    onMenuClicked = {
                        scope.launch { drawerState.open() }
                    }
                )
            }

            composable(
                route = Screen.CalculateWDays.route
            ) {
                WDayCalculationScreen(
                    onBackNavClicked = {
                        nav.popBackStack()
                    },
                    onMenuClicked = {
                        scope.launch { drawerState.open() }
                    },
                    onSuccess = { summaryList ->
                        // Store the invoice in the shared ViewModel
                        sharedInvoiceViewModel.setSummaryList(summaryList)
                        // Navigate to the Invoice screen
                        nav.navigate(Screen.Invoice.route)
                    }
                )
            }

            composable(
                route = Screen.Invoice.route
            ) {
                // Retrieve the invoice
                val invoice = sharedInvoiceViewModel.summaryList

                 InvoiceScreen(
                     invoice = invoice,
                     onBackNavClicked = { nav.popBackStack() },
                     onMenuClicked = { scope.launch { drawerState.open() } }
                 )
            }

            composable(
                route = "${Screen.EditKid.route}/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType})
            ) { navBackStackEntry ->
                val id = navBackStackEntry.arguments!!.getInt("id")
                KidEditScreen(
                    id = id,
                    onBackNavClicked = {
                        nav.popBackStack()
                    },
                    onMenuClicked = {
                        scope.launch { drawerState.open() }
                    }
                )
            }
        }
            }
        }
    }
}
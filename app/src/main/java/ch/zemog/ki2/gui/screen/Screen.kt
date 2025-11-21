package ch.zemog.ki2.gui.screen

import androidx.annotation.StringRes
import ch.zemog.ki2.R

sealed class Screen(@StringRes val titleResId: Int, val route: String) {
    object Home: Screen(titleResId = R.string.screen_home, route = "home")
    object EditWDay: Screen(titleResId = R.string.screen_wday, route = "editwday")
    object Kids: Screen(titleResId = R.string.screen_kids, route = "kids")
    object EditKid: Screen(titleResId = R.string.screen_kid, route = "editkid")
    object Prices: Screen(titleResId = R.string.screen_prices, route = "prices")
    object CalculateWDays: Screen(titleResId = R.string.screen_calculate, route = "calculateWDays")
    object Invoice: Screen(titleResId = R.string.screen_invoice, route = "invoice")
    object WDaysHistory: Screen(titleResId = R.string.screen_history, route = "wdhistory")
}
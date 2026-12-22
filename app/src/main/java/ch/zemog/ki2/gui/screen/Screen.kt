package ch.zemog.ki2.gui.screen

import androidx.annotation.StringRes
import ch.zemog.ki2.R
import ch.zemog.ki2.data.models.InvoiceFormData

sealed class Screen(@StringRes val titleResId: Int, val route: String) {
    object Home: Screen(titleResId = R.string.screen_home, route = "home")
    object EditWDay: Screen(titleResId = R.string.screen_wday, route = "editwday")
    object Kids: Screen(titleResId = R.string.screen_kids, route = "kids")
    object EditKid: Screen(titleResId = R.string.screen_kid, route = "editkid")
    object Prices: Screen(titleResId = R.string.screen_prices, route = "prices")
    object CalculateWDays: Screen(titleResId = R.string.screen_calculate, route = "calculateWDays")
    object Invoice: Screen(titleResId = R.string.screen_invoice, route = "invoice") {
        const val ARG_KID_ID = "kidId"
        const val ARG_FROM = "from"
        const val ARG_TO = "to"
        const val ARG_SIBLINGS = "siblings"

        // Route pattern registered in the NavHost
        val routePattern = "$route/{$ARG_KID_ID}/{$ARG_FROM}/{$ARG_TO}/{$ARG_SIBLINGS}"

        // Concrete route to navigate to; dates are sent as ISO strings (2026-01-31)
        fun createRoute(form: InvoiceFormData) =
            "$route/${form.kidId}/${form.periodFrom}/${form.periodTo}/${form.withSiblings}"
    }
    object WDaysHistory: Screen(titleResId = R.string.screen_history, route = "wdhistory")
}
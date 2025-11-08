package ch.zemog.ki2.gui.ui_state.prices

import ch.zemog.ki2.data.models.Price

data class PricesListUIState(
    val loading: Boolean = false,
    val error: String? = null,
    val prices: List<Price> = emptyList()
)

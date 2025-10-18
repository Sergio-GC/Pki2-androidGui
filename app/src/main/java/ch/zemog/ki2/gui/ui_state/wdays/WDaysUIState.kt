package ch.zemog.ki2.gui.ui_state.wdays

import ch.zemog.ki2.data.models.WDay

data class WDaysUIState(
    val loading: Boolean = false,
    val error: String? = null,
    val wDays: List<WDay> = emptyList()
)

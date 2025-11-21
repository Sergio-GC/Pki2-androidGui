package ch.zemog.ki2.gui.ui_state.wdays

import ch.zemog.ki2.data.models.WDay
import java.time.LocalDate

data class WDaysHistoryUIState(
    val loading: Boolean = false,
    val error: String? = null,
    val wDays: List<WDay> = emptyList(),
    val date: LocalDate = LocalDate.now()
)

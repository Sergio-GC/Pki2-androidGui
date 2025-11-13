package ch.zemog.ki2.gui.ui_state.wdays

import ch.zemog.ki2.data.models.Kid
import java.time.LocalDate

data class WDaysCalculationUIState(
    val loading: Boolean = false,
    val error: String? = null,
    val kidList: List<Kid> = emptyList(),
    val periodStart: LocalDate = LocalDate.now(),
    val periodEnd: LocalDate = LocalDate.now(),
    val includeSiblings: Boolean = false,
    val kidId: Int = 0
)

package ch.zemog.ki2.gui.ui_state.wdays

import ch.zemog.ki2.data.models.Kid
import java.time.LocalDate

data class WDaysCalculationUIState(
    val loading: Boolean = false,
    val error: String? = null,
    val kidList: List<Kid> = emptyList(),
    val periodStart: LocalDate = LocalDate.now().minusDays(5L).minusDays(LocalDate.now().minusDays(5L).dayOfMonth.toLong() -1L),
    val periodEnd: LocalDate = LocalDate.now().minusDays(5L).plusMonths(1L).minusDays(LocalDate.now().minusDays(5L).dayOfMonth.toLong()),
    val includeSiblings: Boolean = false,
    val kidId: Int = 0
)

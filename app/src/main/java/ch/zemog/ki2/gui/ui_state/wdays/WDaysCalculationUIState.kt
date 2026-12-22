package ch.zemog.ki2.gui.ui_state.wdays

import ch.zemog.ki2.data.models.Kid
import java.time.LocalDate
import java.time.YearMonth

data class WDaysCalculationUIState(
    // Reference date for the calculations.
    // We don't use now() because usually the invoice is generated after the month ends
    private val referenceDate: LocalDate = LocalDate.now().minusDays(5L),

    val loading: Boolean = false,
    val error: String? = null,
    val kidList: List<Kid> = emptyList(),
    val periodStart: LocalDate = YearMonth.from(referenceDate).atDay(1),
    val periodEnd: LocalDate = YearMonth.from(referenceDate).atEndOfMonth(),
    val includeSiblings: Boolean = false,
    val kidId: Int = 0
)

package ch.zemog.ki2.gui.ui_state.wdays

import ch.zemog.ki2.data.models.InvoiceSummary

data class InvoiceUIState(
    val loading: Boolean = true,
    val error: String? = null,
    val invoice: List<InvoiceSummary> = emptyList()
)

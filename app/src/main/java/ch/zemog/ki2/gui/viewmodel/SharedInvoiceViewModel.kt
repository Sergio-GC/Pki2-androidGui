package ch.zemog.ki2.gui.viewmodel

import androidx.lifecycle.ViewModel
import ch.zemog.ki2.data.models.InvoiceSummary

class SharedInvoiceViewModel : ViewModel() {
    var summaryList: List<InvoiceSummary> = emptyList()
        private set

    fun setSummaryList(summaryList: List<InvoiceSummary>) {
        this@SharedInvoiceViewModel.summaryList = summaryList
    }
}

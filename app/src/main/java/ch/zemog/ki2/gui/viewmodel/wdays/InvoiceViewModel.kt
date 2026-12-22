package ch.zemog.ki2.gui.viewmodel.wdays

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.zemog.ki2.data.models.InvoiceFormData
import ch.zemog.ki2.data.remote.repository.wdays.WDaysRepository
import ch.zemog.ki2.gui.ui_state.wdays.InvoiceUIState
import kotlinx.coroutines.launch

/**
 * Loads an invoice from the form inputs passed in the navigation route.
 *
 * The screen gets the inputs, not the result, so it can rebuild itself after
 * Android kills the app in the background: the route arguments are restored,
 * and the invoice is simply fetched again.
 */
class InvoiceViewModel(
    private val repo: WDaysRepository
) : ViewModel() {

    var uiState by mutableStateOf(InvoiceUIState())
        private set

    // The request currently shown, so recompositions and configuration changes
    // (e.g. rotating the phone) don't fetch the same invoice again.
    private var currentRequest: InvoiceFormData? = null

    fun load(request: InvoiceFormData) {
        if (request == currentRequest) return
        currentRequest = request

        uiState = InvoiceUIState(loading = true)

        viewModelScope.launch {
            repo.getInvoiceSummary(formData = request).fold(
                onSuccess = { uiState = uiState.copy(loading = false, error = null, invoice = it) },
                onFailure = { uiState = uiState.copy(loading = false, error = it.message) }
            )
        }
    }
}

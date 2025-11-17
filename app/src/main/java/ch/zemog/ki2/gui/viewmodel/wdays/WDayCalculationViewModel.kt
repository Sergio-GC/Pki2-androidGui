package ch.zemog.ki2.gui.viewmodel.wdays

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.zemog.ki2.data.models.InvoiceFormData
import ch.zemog.ki2.data.models.InvoiceSummary
import ch.zemog.ki2.data.remote.repository.wdays.WDaysRepository
import ch.zemog.ki2.gui.ui_state.wdays.WDaysCalculationUIState
import kotlinx.coroutines.launch
import java.time.LocalDate

class WDayCalculationViewModel(
    private val repo: WDaysRepository
) : ViewModel() {
    var uiState by mutableStateOf(WDaysCalculationUIState())
        private set

    init {
        loadKids()
    }

    fun loadKids(){
        uiState = uiState.copy(loading = true, error = null)

        viewModelScope.launch {
            repo.getListOfKids().fold(
                onSuccess = { uiState = uiState.copy(loading = false, error = null, kidList = it) },
                onFailure = { uiState = uiState.copy(loading = false, error = it.message) }
            )
        }
    }

    fun updatePeriod(date: LocalDate, isStart: Boolean){
        if (isStart)
            uiState = uiState.copy(periodStart = date)
        else
            uiState = uiState.copy(periodEnd = date)
    }

    fun updateKidId(id: Int){
        uiState = uiState.copy(kidId = id)
    }

    fun updateIncludeSiblings(include: Boolean){
        uiState = uiState.copy(includeSiblings = include)
    }

    fun calculate(onSuccess: (List<InvoiceSummary>) -> Unit){
        viewModelScope.launch {
            if (uiState.kidId == 0) {
                uiState = uiState.copy(error = "Kid is required")
                return@launch
            }

            if (uiState.periodStart > uiState.periodEnd){
                uiState = uiState.copy(error = "Start date must be before end date")
                return@launch
            }

            val invoiceRequest = InvoiceFormData(
                kidId = uiState.kidId,
                withSiblings = uiState.includeSiblings.toString(),
                periodFrom = uiState.periodStart,
                periodTo = uiState.periodEnd
            )

            repo.getInvoiceSummary(formData = invoiceRequest).fold(
                onSuccess = { invoiceList ->
                    if (invoiceList.isEmpty()) {
                        uiState = uiState.copy(loading = false, error = "No working days found for the selected period")
                    } else {
                        onSuccess(invoiceList)
                    }
                },
                onFailure = {
                    uiState = uiState.copy(loading = false, error = it.message)
                }
            )
        }

    }
}
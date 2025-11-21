package ch.zemog.ki2.gui.viewmodel.wdays

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ch.zemog.ki2.data.remote.repository.wdays.WDaysRepository
import ch.zemog.ki2.gui.ui_state.wdays.WDaysUIState
import androidx.lifecycle.viewModelScope
import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.gui.ui_state.wdays.WDaysHistoryUIState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class WDaysViewModel(
    private val repo: WDaysRepository
): ViewModel() {

    val dispatcher = Dispatchers.IO

    var uiState by mutableStateOf(WDaysUIState())
        private set

    var historyUiState by mutableStateOf(WDaysHistoryUIState())
        private set

    init {
        refresh()
        loadWDaysByDate(LocalDate.now())
    }

    fun loadWDaysByDate(date: LocalDate){
        historyUiState = historyUiState.copy(loading = true, error = null, date = date)

        // Load...
        viewModelScope.launch {
            repo.getWDaysByDate(date = date).fold(
                onSuccess = { historyUiState = historyUiState.copy(loading = false, error = null, wDays = it) },
                onFailure = { historyUiState = historyUiState.copy(loading = false, error = it.message) }
            )
        }
    }

    fun refresh() = viewModelScope.launch(dispatcher) {
        // Set loading state
        uiState = uiState.copy(
            loading = true,
            error = null
        )

        val response = repo.getNextFewDaysWDays()
        uiState = response.fold(
            onSuccess = { uiState.copy(loading = false, error = null, wDays = it) },
            onFailure = { uiState.copy(loading = false, error = it.message, wDays = emptyList()) }
        )
    }

    fun deleteWDay(id: Int){
        viewModelScope.launch {
            repo.deleteWDayById(id).fold(
                onSuccess = {
                    // Refresh to ensure UI matches server state
                    // (in case backend deleted multiple records)
                    refresh()
                    loadWDaysByDate(historyUiState.date)
                },
                onFailure = {
                    uiState = uiState.copy(error = it.message)
                    historyUiState = historyUiState.copy(error = it.message)
                }
            )
        }
    }

    fun updateTime(wday: WDay, isArrival: Boolean){
        viewModelScope.launch {
            repo.updateTime(wday, isArrival).fold(
                onSuccess = {
                    refresh()
                    loadWDaysByDate(historyUiState.date)
                },
                onFailure = {
                    uiState = uiState.copy(error = it.message)
                    historyUiState = historyUiState.copy(error = it.message)
                }
            )
        }
    }
}

class WDaysViewModelFactory<T: ViewModel>(
    private val create: () -> T
): ViewModelProvider.Factory {
    override fun <T2: ViewModel> create(modelClass: Class<T2>): T2 = create() as T2
}
package ch.zemog.ki2.gui.viewmodel.wdays

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.zemog.ki2.data.remote.repository.wdays.WDaysRepository
import ch.zemog.ki2.gui.ui_state.wdays.WDaysHistoryUIState
import kotlinx.coroutines.launch
import java.time.LocalDate

class WDaysHistoryViewModel(
    private val repo: WDaysRepository
): ViewModel() {
    var state: WDaysHistoryUIState by mutableStateOf(WDaysHistoryUIState())
        private set

    init {
        loadWDaysByDate(LocalDate.now())
    }

    fun loadWDaysByDate(date: LocalDate){
        state = state.copy(loading = true, error = null)

        // Load...
        viewModelScope.launch {
            repo.getWDaysByDate(date = date).fold(
                onSuccess = { state = state.copy(loading = false, error = null, wDays = it) },
                onFailure = { state = state.copy(loading = false, error = it.message) }
            )
        }
    }
}
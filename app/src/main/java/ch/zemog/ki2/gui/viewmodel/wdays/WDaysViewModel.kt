package ch.zemog.ki2.gui.viewmodel.wdays

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ch.zemog.ki2.data.remote.repository.wdays.WDaysRepository
import ch.zemog.ki2.gui.ui_state.wdays.WDaysUIState
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WDaysViewModel(
    private val repo: WDaysRepository
): ViewModel() {

    val dispatcher = Dispatchers.IO

    var uiState by mutableStateOf(WDaysUIState())
        private set

    init { refresh() }

    fun refresh() = viewModelScope.launch(dispatcher) {
        // Patience elements
        uiState.copy(
            loading = true,
            error = null
        )

        val response = repo.getNextFewDaysWDays()
        uiState = response.fold(
            onSuccess = { uiState.copy(loading = false, error = null, wDays = it) },
            onFailure = { uiState.copy(loading = false, error = it.message, wDays = emptyList()) }
        )
    }
}

class WDaysViewModelFactory<T: ViewModel>(
    private val create: () -> T
): ViewModelProvider.Factory {
    override fun <T2: ViewModel> create(modelClass: Class<T2>): T2 = create() as T2
}
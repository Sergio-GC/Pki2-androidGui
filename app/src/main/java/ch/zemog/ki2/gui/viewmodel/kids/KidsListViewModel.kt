package ch.zemog.ki2.gui.viewmodel.kids

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.zemog.ki2.data.remote.repository.kids.KidsRepository
import ch.zemog.ki2.gui.ui_state.kids.KidsListUIState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class KidsListViewModel(
    private val repo: KidsRepository
): ViewModel() {
    val dispatcher = Dispatchers.IO

    var uiState by mutableStateOf(KidsListUIState())
        private set

    init { refresh() }

    fun refresh(){
        uiState = uiState.copy(loading = true, error = null)

        viewModelScope.launch(dispatcher){
            repo.GetKids().fold(
                onSuccess = { uiState = uiState.copy(loading = false, error = null, kids = it.filter { kid -> !kid.isDeleted }.sortedBy { kid ->  kid.name }) },
                onFailure = { uiState = uiState.copy(loading = false, error = it.message) }
            )
        }
    }

    fun delete(id: Int){
        viewModelScope.launch {
            repo.DeleteKidById(id).fold(
                onSuccess = { uiState = uiState.copy(loading = false, error = null, kids = uiState.kids.filter { kid -> kid.id != id }) },
                onFailure = { uiState = uiState.copy(loading = false, error = it.message) }
            )
        }
    }
}
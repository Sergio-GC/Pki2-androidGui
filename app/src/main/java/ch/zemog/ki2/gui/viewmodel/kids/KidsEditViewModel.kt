package ch.zemog.ki2.gui.viewmodel.kids

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.zemog.ki2.data.models.Kid
import ch.zemog.ki2.data.models.SiblingRelationship
import ch.zemog.ki2.data.remote.repository.kids.KidsRepository
import ch.zemog.ki2.gui.ui_state.kids.KidsEditUIState
import kotlinx.coroutines.launch
import java.time.LocalDate

class KidsEditViewModel(
    private val repo: KidsRepository
): ViewModel() {
    var uiState by mutableStateOf(KidsEditUIState(kidId = 0))
        private set

    fun load(id: Int){
        uiState = uiState.copy(kidId = id)

        if(id == 0){
            uiState = uiState.copy(kid = Kid(
                id = 0,
                name = "",
                birthDate = null,
                lastName = null
            ))
            return;
        }

        uiState = uiState.copy(loading = true, error = null)

        viewModelScope.launch {
            repo.GetKidById(id).fold(
                onSuccess = { uiState = uiState.copy(loading = false, error = null, kid = it) },
                onFailure = { uiState = uiState.copy(loading = false, error = it.message) }
            )
        }
    }

    fun updateName(name: String) {
        uiState = uiState.copy(
            name = name
        )
    }

    fun updateLastname(lastname: String){
        uiState = uiState.copy(
            lastName = lastname
        )
    }

    fun addNewSiblingEmpty(){
        uiState = uiState.copy(
            kid = uiState.kid?.copy(
                siblings = uiState.kid?.siblings!!.plus(SiblingRelationship(fromKidId = uiState.kidId, toKidId = -1, fromKid = null, toKid = null))
            )
        )
    }

    fun updateBirthDate(date: LocalDate){
        uiState = uiState.copy(birthDate = date)
    }

    fun loadPossibleSiblings(){
        viewModelScope.launch {
            repo.GetKids().fold(
                onSuccess = { uiState = uiState.copy(availableKids = it.filter { kid ->  kid.id != uiState.kidId && !kid.isDeleted }) },
                onFailure = { uiState = uiState.copy(loading = false, error = it.message) }
            )
        }
    }

    fun updateSiblingRelationship(index: Int, selectedKidId: Int){
        val updatedSiblings = uiState.kid?.siblings?.toMutableList() ?: return
        if(index < updatedSiblings.size){
            // Get the previously selected kid to add it back to available list
            val previousKid = updatedSiblings[index].toKid

            // Find the newly selected kid
            val selectedKid = uiState.availableKids.find { it.id == selectedKidId }

            // Update the sibling relationship
            updatedSiblings[index] = updatedSiblings[index].copy(
                toKidId = selectedKidId,
                toKid = selectedKid
            )

            // Update available kids: add back previous kid, remove new kid
            var updatedAvailableKids = uiState.availableKids.filter { kid -> kid.id != selectedKidId }
            if(previousKid != null && previousKid.id != -1){
                updatedAvailableKids = updatedAvailableKids.plus(previousKid)
            }

            uiState = uiState.copy(
                kid = uiState.kid?.copy(siblings = updatedSiblings),
                availableKids = updatedAvailableKids
            )
        }
    }

    fun save(onSuccess: () -> Unit = {}){
        val newKid = Kid(
            id = uiState.kidId,
            name = uiState.name,
            lastName = uiState.lastName,
            birthDate = uiState.birthDate
        )
        // Filter out unselected siblings (toKidId = -1)
        val siblingsIds = uiState.kid?.siblings?.mapNotNull {
            if(it.toKidId != -1) it.toKidId else null
        } ?: emptyList()

        if(newKid.id == 0){
            // Creating a new kid
            viewModelScope.launch {
                repo.CreateKid(newKid).fold(
                    onSuccess = { uiState = uiState.copy(loading = false, error = null) },
                    onFailure = { uiState = uiState.copy(loading = false, error = it.message) }
                )

                if(uiState.error == null && siblingsIds.isNotEmpty()){
                    var allKids: List<Kid> = emptyList()
                    repo.GetKids().fold(
                        onSuccess = { allKids = it },
                        onFailure = { uiState = uiState.copy(loading = false, error = it.message) }
                    )

                    if(allKids.isNotEmpty()){
                        val createdKid = allKids.maxBy { it.id }
                        // Add the newly created kid's ID to the siblings list
                        val updatedSiblingsIds = siblingsIds.plus(createdKid.id)

                        repo.UpdateSiblings(updatedSiblingsIds).fold(
                            onSuccess = { uiState = uiState.copy(loading = false, error = null) },
                            onFailure = { uiState = uiState.copy(loading = false, error = it.message) }
                        )
                    }
                }

                // Call success callback if no error
                if(uiState.error == null){
                    onSuccess()
                }
            }
        } else {
            // Updating an existing kid
            viewModelScope.launch {
                // Add the current kid's ID to the siblings list
                val updatedSiblingsIds = if(siblingsIds.isNotEmpty()) {
                    siblingsIds.plus(newKid.id)
                } else {
                    emptyList()
                }

                val queries: List<Result<Unit>> = listOf(
                    repo.UpdateKid(newKid),
                    repo.UpdateSiblings(updatedSiblingsIds)
                )

                val ok = queries.all { it.isSuccess }
                var errorMessage = ""

                if(!ok){
                    queries.forEach { q ->
                        errorMessage += q.exceptionOrNull()?.message + "\n"
                    }
                }

                uiState = uiState.copy(
                    loading = false,
                    error = errorMessage
                )

                // Call success callback if no error
                if(ok){
                    onSuccess()
                }
            }
        }
    }

    fun deleteSiblingRelationship(index: Int){
        val updatedSiblings = uiState.kid?.siblings?.toMutableList() ?: return

        if(index < updatedSiblings.size){
            // Get the kid that was selected in this relationship to add back to available list
            val removedKid = updatedSiblings[index].toKid

            updatedSiblings.removeAt(index)

            // Update available kids: add back the removed kid if it was selected
            val updatedAvailableKids = if(removedKid != null && removedKid.id != -1){
                uiState.availableKids.plus(removedKid)
            } else {
                uiState.availableKids
            }

            uiState = uiState.copy(
                kid = uiState.kid?.copy(siblings = updatedSiblings),
                availableKids = updatedAvailableKids
            )
        }
    }
}
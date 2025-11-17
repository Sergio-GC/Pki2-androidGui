package ch.zemog.ki2.gui.viewmodel.wdays

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.zemog.ki2.data.models.Kid
import ch.zemog.ki2.data.models.Price
import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.data.models.WDayRequest
import ch.zemog.ki2.data.remote.repository.wdays.WDaysRepository
import ch.zemog.ki2.gui.ui_state.wdays.TimeSlot
import ch.zemog.ki2.gui.ui_state.wdays.WDayEditUIState
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class WDayEditViewModel(
    private val repo: WDaysRepository
): ViewModel() {
    companion object {
        // Remember the last selected date across new WDay creations
        private var lastSelectedDate: LocalDate? = null
    }

    var uiState by mutableStateOf(WDayEditUIState(id = 0, priceId = 1))
        private set

    fun load(id: Int) = viewModelScope.launch {
        uiState = uiState.copy(id = id, loading = true, error = null)

        // If id is 0 --> create else --> edit
        if(id == 0){
            // Use last selected date if available, otherwise use today
            val initialDate = lastSelectedDate ?: LocalDate.now()
            uiState = uiState.copy(
                loading = false,
                priceId = 1,
                date = initialDate.toString()
            )
        } else {
            val response: Result<WDay> = repo.getWDayById(id)

            response.fold(
                onSuccess = { wday ->
                    // Make sure there is always one timeslot
                    val slots = uiState.slots.toMutableStateList()
                    if(slots.isEmpty()){
                        slots.add(TimeSlot())
                    }

                    // update first slot
                    val firstSlot = slots.first().copy(
                        arrival = wday.arrival.toString(),
                        departure = wday.departure.toString()
                    )
                    slots[0] = firstSlot

                    uiState = uiState.copy(
                        id = wday.id,
                        date = wday.date.toString(),
                        kidId = wday.kid.id,
                        priceId = wday.price.id,
                        loading = false,
                        error = null,
                        wday = wday,
                        slots = slots
                    )
                },
                onFailure = { uiState = uiState.copy(loading = false, error = it.message) }
            )
        }
    }

    fun addSlot() = uiState.slots.add(TimeSlot())
    fun removeSlot(index: Int) = if(index in uiState.slots.indices) { uiState.slots.removeAt(index) } else {  }

    fun updateDate(date: LocalDate){
        lastSelectedDate = date // Remember for next time
        uiState = uiState.copy(date = date.toString())
    }
    fun updateKidId(id: Int){
        uiState = uiState.copy(kidId = id)
    }

    fun updatePriceId(id: Int){
        uiState = uiState.copy(priceId = id)
    }

    fun updateTime(slotIndex: Int, localTime: LocalTime, isArrival: Boolean){
        if (slotIndex !in uiState.slots.indices) return

        val slot = uiState.slots[slotIndex]
        uiState.slots[slotIndex] = if (isArrival) {
            slot.copy(arrival = localTime.toString())
        } else {
            slot.copy(departure = localTime.toString())
        }
    }

    fun updateIncludeSiblings(include: Boolean){
        uiState = uiState.copy(includeSiblings = include)
    }

    fun loadKids(){
        viewModelScope.launch {
            repo.getListOfKids().fold(
                onSuccess = { uiState = uiState.copy(availableKids = it) },
                onFailure = { uiState = uiState.copy(error = it.message) }
            )
        }
    }

    fun loadPrices(){
        viewModelScope.launch {
            repo.getListOfPrices().fold(
                onSuccess = { prices ->
                    // Auto-select price if creating new WDay and there's only one option (or if current priceId is invalid)
                    val newPriceId = if (uiState.id == 0 && prices.isNotEmpty()) {
                        // If only one price exists, or current priceId is not in the list, select the first one
                        if (prices.size == 1 || prices.none { it.id == uiState.priceId }) {
                            prices.first().id
                        } else {
                            uiState.priceId
                        }
                    } else {
                        uiState.priceId
                    }

                    uiState = uiState.copy(availablePrices = prices, priceId = newPriceId)
                },
                onFailure = { uiState = uiState.copy(error = it.message) }
            )
        }
    }

    fun save(onSuccess: () -> Unit){
        viewModelScope.launch {
            if(uiState.date == null){
                uiState = uiState.copy(loading = false, error = "Date is required")
                return@launch
            }
            if(uiState.priceId == 0 || uiState.priceId == null){
                uiState = uiState.copy(loading = false, error = "Price is required")
                return@launch
            }
            if(uiState.kidId == 0 || uiState.kidId == null){
                uiState = uiState.copy(loading = false, error = "Kid is required")
                return@launch
            }

            // Create the list of kids to create the wdays
            var kidsList: List<Kid> = listOf(uiState.availableKids.find { kid -> kid.id == uiState.kidId }!!)
            if (uiState.includeSiblings)
                kidsList.first().siblings.map { kid -> kidsList = kidsList.plus(kid.toKid as Kid) }

            var results: List<Result<Unit>> = emptyList()
            if(uiState.id == 0){
                uiState.slots.map { wd ->
                    results = kidsList.map { kid ->
                        val price = uiState.availablePrices.find { price ->  price.id == uiState.priceId }

                        val wday = WDay(
                            id = 0,
                            date = LocalDate.parse(uiState.date!!),
                            arrival = LocalTime.parse(wd.arrival),
                            departure = LocalTime.parse(wd.departure),
                            kid = kid,
                            price = price!!
                        )

                        repo.createWDay(
                            wday
                        )
                    }
                }

                val ok = results.all { it.isSuccess }
                var stringMessage: String? = null
                if(!ok){
                    results.forEach {
                        stringMessage += it.exceptionOrNull()?.message + "\n"
                    }
                }

                uiState = uiState.copy(
                    loading = false,
                    error = stringMessage
                )
            } else {
                val ts = uiState.slots.first()
                val kid = uiState.availableKids.find { kid ->  kid.id == uiState.kidId }
                val price = uiState.availablePrices.find { price ->  price.id == uiState.priceId }

                val wday = WDay(
                    id = uiState.id,
                    date = LocalDate.parse(uiState.date!!),
                    arrival = LocalTime.parse(ts.arrival),
                    departure = LocalTime.parse(ts.departure),
                    kid = kid!!,
                    price = price!!
                )

                repo.updateWDay(wday).fold(
                    onSuccess = { uiState = uiState.copy( loading = false, error = null ) },
                    onFailure = { uiState = uiState.copy( loading = false, error = it.message ) }
                )
            }

            if(uiState.error == null || uiState.error == "")
                onSuccess()
        }
    }
}


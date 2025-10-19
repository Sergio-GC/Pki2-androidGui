package ch.zemog.ki2.gui.viewmodel.wdays

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.zemog.ki2.data.models.Kid
import ch.zemog.ki2.data.models.Price
import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.data.remote.repository.wdays.WDaysRepository
import ch.zemog.ki2.gui.ui_state.wdays.TimeSlot
import ch.zemog.ki2.gui.ui_state.wdays.WDayEditUIState
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter

class WDayEditViewModel(
    private val repo: WDaysRepository
): ViewModel() {
    var uiState by mutableStateOf(WDayEditUIState(id = 0))
        private set

    fun load(id: Int) = viewModelScope.launch {
        uiState.copy(id = id, loading = true, error = null)

        // If id is 0 --> create else --> edit
        if(id == 0){
            uiState.copy(loading = false)
        } else {
            val response = repo.getWDayById(id)

            response.fold(
                onSuccess = { uiState.copy(loading = false, error = null, wday = it) },
                onFailure = { uiState.copy(loading = false, error = it.message) }
            )
        }
    }

    fun addSlot() = uiState.slots.add(TimeSlot())
    fun removeSlot(index: Int) = if(index in uiState.slots.indices) { uiState.slots.removeAt(index) } else {  }

    fun editWDayProperty(propertyName: String, value: String){
        uiState.copy(wday = editWDayData(uiState.wday!!, propertyName, value))
    }

    fun save(onSuccess: () -> Unit){
        viewModelScope.launch {
            uiState.copy(loading = true, error = null)

            if(uiState.date == null){
                uiState.copy(loading = false, error = "Date is required")
                return@launch
            }
            if(uiState.priceId == 0 || uiState.priceId == null){
                uiState.copy(loading = false, error = "Price is required")
                return@launch
            }
            if(uiState.kidId == 0 || uiState.kidId == null){
                uiState.copy(loading = false, error = "Kid is required")
                return@launch
            }


            if(uiState.id == 0){
                val results = uiState.slots.map { wd ->
                    val kid = Kid(id = uiState.kidId!!, name = "", lastName = "", birthDate = null)
                    val price = Price(id = uiState.priceId!!, label = "", value = 0f)

                    repo.createWDay(
                        WDay(
                            id = 0,
                            date = LocalDate.parse(uiState.date!!),
                            arrival = LocalTime.parse(wd.arrival),
                            departure = LocalTime.parse(wd.departure),
                            kid = kid,
                            price = price
                        )
                    )
                }

                val ok = results.all { it.isSuccess }
                uiState.copy(
                    loading = false,
                    error = if(ok) null else "Some error occurred during the creation :/"
                )
            } else {
                val ts = uiState.slots.first()
                val wday = WDay(
                    id = uiState.id,
                    date = LocalDate.parse(uiState.date!!),
                    arrival = LocalTime.parse(ts.arrival),
                    departure = LocalTime.parse(ts.departure),
                    kid = Kid(id = uiState.kidId!!, name = "", lastName = "", birthDate = null),
                    price = Price(id = uiState.priceId!!, label = "", value = 0f)
                )

                repo.updateWDay(wday).fold(
                    onSuccess = { uiState.copy( loading = false, error = null ) },
                    onFailure = { uiState.copy( loading = false, error = it.message ) }
                )
            }

            if(uiState.error == null)
                onSuccess
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T: Any> editWDayData(obj: T, propertyName: String, value: String): T {
        val copyFunction = obj::class.members.first { it.name == "copy" } as KFunction<T>
        val parameter = copyFunction.parameters.firstOrNull { it.name == propertyName }
            ?: error("No parameter named $propertyName found")

        val args = mutableMapOf<KParameter, Any?>()
        args[copyFunction.parameters.first()] = obj
        args[parameter] = value

        return copyFunction.callBy(args)
    }
}


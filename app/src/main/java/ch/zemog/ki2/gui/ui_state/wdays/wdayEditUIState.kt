package ch.zemog.ki2.gui.ui_state.wdays

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import ch.zemog.ki2.data.models.Kid
import ch.zemog.ki2.data.models.Price
import ch.zemog.ki2.data.models.WDay

data class TimeSlot(
    var arrival: String = "",
    var departure: String = ""
)

data class WDayEditUIState(
    val id: Int,
    val wday: WDay? = null,
    val kidId: Int? = null,
    val priceId: Int? = null,
    val date: String? = null,
    val slots: SnapshotStateList<TimeSlot> = mutableStateListOf(TimeSlot()),
    val loading: Boolean = false,
    val error: String? = null,
    val includeSiblings: Boolean = false,
    val availableKids: List<Kid> = emptyList(),
    val availablePrices: List<Price> = emptyList()
)

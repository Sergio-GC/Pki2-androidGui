package ch.zemog.ki2.gui.ui_state.kids

import ch.zemog.ki2.data.models.Kid
import ch.zemog.ki2.data.models.SiblingRelationship
import java.time.LocalDate

data class KidsEditUIState(
    val loading: Boolean = false,
    val error: String? = null,
    val kid: Kid? = null,
    val kidId: Int = 0,
    val name: String = "",
    val lastName: String? = null,
    val birthDate: LocalDate? = null,
    val isDeleted: Boolean = false,
    val siblings: List<SiblingRelationship> = emptyList(),
    val availableKids: List<Kid> = emptyList()
)

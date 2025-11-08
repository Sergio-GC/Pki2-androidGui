package ch.zemog.ki2.gui.ui_state.kids

import ch.zemog.ki2.data.models.Kid

data class KidsListUIState(
    val loading: Boolean = false,
    val error: String? = null,
    val kids: List<Kid> = emptyList()
)
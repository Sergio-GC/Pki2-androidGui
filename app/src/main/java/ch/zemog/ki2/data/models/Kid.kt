package ch.zemog.ki2.data.models

import java.time.LocalDate

data class KidResponse(val kids: List<Kid>)

data class Kid(
    val id: Int,
    val name: String,
    val lastName: String?,
    val birthDate: LocalDate?,
    val isDeleted: Boolean = false,
    val siblings: List<SiblingRelationship> = emptyList()
)
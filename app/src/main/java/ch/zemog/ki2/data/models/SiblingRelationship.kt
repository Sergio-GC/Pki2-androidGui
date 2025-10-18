package ch.zemog.ki2.data.models

data class SiblingRelationship(
    val fromKidId: Int,
    val toKidId: Int,
    val fromKid: Kid?,
    val toKid: Kid?
)

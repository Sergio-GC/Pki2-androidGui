package ch.zemog.ki2.data.models

data class PriceResponse(val prices: List<Price>)

data class Price(
    val id: Int,
    val label: String,
    val value: Float,
    val isDeleted: Boolean = false
)
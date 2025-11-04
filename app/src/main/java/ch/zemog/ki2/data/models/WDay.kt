package ch.zemog.ki2.data.models

import java.time.LocalDate
import java.time.LocalTime

data class WDayResponse(val wDays: List<WDay>)

data class WDay(
    val id: Int,
    val date: LocalDate,
    val arrival: LocalTime?,
    val departure: LocalTime?,

    val kid: Kid,
    val price: Price
)

data class WDayRequest(
    val wd: WDay
)
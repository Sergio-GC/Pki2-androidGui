package ch.zemog.ki2.data.models

import java.time.LocalDate

data class InvoiceSummary(
    val date: LocalDate,
    val kidName: String,
    val label: String,
    val hours: Float,
    val amount: Float,
    val totalHours: Float,
    val totalAmount: Float
)
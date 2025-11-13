package ch.zemog.ki2.data.models

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

data class InvoiceFormData(
    @SerializedName("KidSelectinoId")
    val kidId: Int,
    @SerializedName("WithSiblings")
    val withSiblings: String,
    @SerializedName("PeriodFrom")
    val periodFrom: LocalDate,
    @SerializedName("PeriodTo")
    val periodTo: LocalDate
)
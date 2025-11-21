package ch.zemog.ki2.data.remote.repository.wdays

import ch.zemog.ki2.data.models.InvoiceFormData
import ch.zemog.ki2.data.models.InvoiceSummary
import ch.zemog.ki2.data.models.Kid
import ch.zemog.ki2.data.models.Price
import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.data.remote.api.WDaysInterface
import java.time.LocalDate

interface WDaysRepository{
    suspend fun getNextFewDaysWDays(): Result<List<WDay>>
    suspend fun getWDayById(id: Int): Result<WDay>

    suspend fun createWDay(wday: WDay): Result<Unit>

    suspend fun updateWDay(wday: WDay): Result<Unit>

    suspend fun getListOfKids(): Result<List<Kid>>

    suspend fun getListOfPrices(): Result<List<Price>>

    suspend fun deleteWDayById(id: Int): Result<Unit>

    suspend fun updateTime(wday: WDay, isArrival: Boolean): Result<Unit>

    suspend fun getInvoiceSummary(formData: InvoiceFormData): Result<List<InvoiceSummary>>

    suspend fun getWDaysByDate(date: LocalDate): Result<List<WDay>>
}

class WDaysRepositoryImpl(
    private val api: WDaysInterface
): WDaysRepository {
    override suspend fun getNextFewDaysWDays(): Result<List<WDay>> {
        return runCatching { api.getNextFewDaysWDays() }
    }

    override suspend fun getWDayById(id: Int): Result<WDay> {
        return runCatching { api.getWDayById(id) }
    }

    override suspend fun createWDay(wday: WDay): Result<Unit> {
        return runCatching { api.createWDay(wday) }
    }

    override suspend fun updateWDay(wday: WDay): Result<Unit>{
        return runCatching { api.updateWDay(wday) }
    }

    override suspend fun getListOfKids(): Result<List<Kid>> {
        return runCatching { api.getListOfKids() }
    }

    override suspend fun getListOfPrices(): Result<List<Price>> {
        return runCatching { api.getListOfPrices() }
    }

    override suspend fun deleteWDayById(id: Int): Result<Unit> {
        return runCatching { api.deleteWDayById(id) }
    }

    override suspend fun updateTime(wday: WDay, isArrival: Boolean): Result<Unit> {
        return runCatching { api.updateTime(wday, isArrival) }
    }

    override suspend fun getInvoiceSummary(formData: InvoiceFormData): Result<List<InvoiceSummary>> {
        return runCatching { api.getInvoiceSummary(formData) }
    }

    override suspend fun getWDaysByDate(date: LocalDate): Result<List<WDay>>{
        return runCatching { api.getWDaysByDate(date.toString()) }
    }
}
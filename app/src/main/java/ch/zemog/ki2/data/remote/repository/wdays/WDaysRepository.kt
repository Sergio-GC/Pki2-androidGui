package ch.zemog.ki2.data.remote.repository.wdays

import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.data.remote.api.WDaysInterface

interface WDaysRepository{
    suspend fun getNextFewDaysWDays(): Result<List<WDay>>
    suspend fun getWDayById(id: Int): Result<WDay>

    suspend fun createWDay(wday: WDay): Result<Void>

    suspend fun updateWDay(wday: WDay): Result<Void>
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

    override suspend fun createWDay(wday: WDay): Result<Void> {
        return runCatching { api.createWDay(wday) }
    }

    override suspend fun updateWDay(wday: WDay): Result<Void>{
        return runCatching { api.updateWDay(wday) }
    }
}
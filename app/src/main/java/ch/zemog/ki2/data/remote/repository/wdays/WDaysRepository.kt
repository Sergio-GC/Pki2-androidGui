package ch.zemog.ki2.data.remote.repository.wdays

import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.data.remote.api.WDaysInterface

interface WDaysRepository{
    suspend fun getNextFewDaysWDays(): Result<List<WDay>>
}

class WDaysRepositoryImpl(
    private val api: WDaysInterface
): WDaysRepository {
    override suspend fun getNextFewDaysWDays(): Result<List<WDay>> =
        runCatching { api.getNextFewDaysWDays() }
}
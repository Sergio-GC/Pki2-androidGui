package ch.zemog.ki2.di

import ch.zemog.ki2.data.remote.api.WDaysInterface
import ch.zemog.ki2.data.remote.api.WDaysService
import ch.zemog.ki2.data.remote.repository.wdays.WDaysRepository
import ch.zemog.ki2.data.remote.repository.wdays.WDaysRepositoryImpl
import kotlin.getValue

object Graph {
    val wdayApi: WDaysInterface by lazy { WDaysService }
    val wdayRepo: WDaysRepository by lazy { WDaysRepositoryImpl(wdayApi) }
}
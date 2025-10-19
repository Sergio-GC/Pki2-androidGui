package ch.zemog.ki2.data.remote.api

import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.data.models.WDayResponse
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.POST
import java.time.LocalDate
import java.time.LocalTime

interface WDaysInterface {
    @GET("wdays/wdays")
    suspend fun getNextFewDaysWDays(): List<WDay>

    @GET("wdays/wday/{id}")
    suspend fun getWDayById(id: Int): WDay

    @POST("wdays/")
    suspend fun createWDay(wday: WDay): Void

    @POST("wdays/update")
    suspend fun updateWDay(wday: WDay): Void
}

private val gson = GsonBuilder()
    .registerTypeAdapter(LocalDate::class.java, JsonDeserializer { j, _, _ -> LocalDate.parse(j.asString) })
    .registerTypeAdapter(LocalTime::class.java, JsonDeserializer { j, _, _ -> LocalTime.parse(j.asString) })
    .create()

private val retrofit = Retrofit.Builder()
    .baseUrl("https://kidsapi.zemog.ch/api/")
    .addConverterFactory(GsonConverterFactory.create(gson))
    .build()

val WDaysService: WDaysInterface = retrofit.create(WDaysInterface::class.java)
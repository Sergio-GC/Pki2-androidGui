package ch.zemog.ki2.data.remote.api

import ch.zemog.ki2.BuildConfig
import ch.zemog.ki2.data.models.InvoiceFormData
import ch.zemog.ki2.data.models.InvoiceSummary
import ch.zemog.ki2.data.models.Kid
import ch.zemog.ki2.data.models.Price
import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.data.models.WDayRequest
import ch.zemog.ki2.data.models.WDayResponse
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.JsonSerializer
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

interface WDaysInterface {
    @GET("wdays/wdays")
    suspend fun getNextFewDaysWDays(): List<WDay>

    @GET("wdays/wday/{id}")
    suspend fun getWDayById(@Path("id") id: Int): WDay

    @GET("wdays/wdaysByDate")
    suspend fun getWDaysByDate(@Query("date") date: String): List<WDay>

    @DELETE("wdays/delete/{id}")
    suspend fun deleteWDayById(@Path("id") id: Int): Unit

    @POST("Wdays")
    @Headers("Content-Type: application/json")
    suspend fun createWDay(@Body wday: WDay): Unit

    @POST("wdays/updateTime")
    @Headers("Content-Type: application/json")
    suspend fun updateTime(
        @Body wday: WDay,
        @Query("IsArrival") isArrival: Boolean
    ): Unit

    @PUT("wdays")
    @Headers("Content-Type: application/json")
    suspend fun updateWDay(@Body wday: WDay): Unit

    @GET("kids")
    suspend fun getListOfKids(): List<Kid>

    @GET("Price/prices")
    suspend fun getListOfPrices(): List<Price>

    @POST("Wdays/invoiceSummary")
    @Headers("Content-Type: application/json")
    suspend fun getInvoiceSummary(@Body formData: InvoiceFormData): List<InvoiceSummary>
}

private class LocalDateAdapter: TypeAdapter<LocalDate>(){
    override fun write(out: JsonWriter, value: LocalDate?){
        if(value == null)
            out.nullValue()
        else
            out.value(value.toString())
    }

    override fun read(`in`: JsonReader): LocalDate? {
        return if(`in`.peek() == JsonToken.NULL){
            `in`.nextNull()
            null
        } else {
            LocalDate.parse(`in`.nextString())
        }
    }
}

private class LocalTimeAdapter : TypeAdapter<LocalTime>() {
    private val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    override fun write(out: JsonWriter, value: LocalTime?) {
        if (value == null) {
            out.nullValue()
        } else {
            out.value(value.format(formatter)) // ISO format: HH:mm:ss
        }
    }

    override fun read(`in`: JsonReader): LocalTime? {
        return if (`in`.peek() == com.google.gson.stream.JsonToken.NULL) {
            `in`.nextNull()
            null
        } else {
            LocalTime.parse(`in`.nextString())
        }
    }
}

private val gson = GsonBuilder()
    .registerTypeAdapter(LocalDate::class.java, LocalDateAdapter())
    .registerTypeAdapter(LocalTime::class.java, LocalTimeAdapter())
    .create()

// Logs full requests and responses, for debug builds only: bodies contain
// kids' personal data, which must not end up in a release build's logcat.
// The API key header is masked so it never appears in the logs either.
private val loggingInterceptor = HttpLoggingInterceptor().apply {
    level = HttpLoggingInterceptor.Level.BODY
    redactHeader("X-API-Key")
}

private val okHttpClient = OkHttpClient.Builder()
    .addInterceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("X-API-Key", BuildConfig.API_KEY)
            .build()
        chain.proceed(request)
    }
    // Added last so it logs the request as actually sent
    .apply { if (BuildConfig.DEBUG) addInterceptor(loggingInterceptor) }
    .build()

private val retrofit = Retrofit.Builder()
    .baseUrl("https://kidsapi.zemog.ch/api/")
    .client(okHttpClient)
    .addConverterFactory(GsonConverterFactory.create(gson))
    .build()

val WDaysService: WDaysInterface = retrofit.create(WDaysInterface::class.java)
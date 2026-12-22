package ch.zemog.ki2.data.remote.api

import ch.zemog.ki2.BuildConfig
import ch.zemog.ki2.data.models.Kid
import com.google.gson.GsonBuilder
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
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

interface KidsInterface {
    @GET("kids")
    suspend fun GetKids(): List<Kid>

    @GET("Kids/kid/{id}")
    suspend fun GetKidById(@Path("id") id: Int): Kid

    @DELETE("Kids/delete/{id}")
    suspend fun DeleteKidById(
        @Path("id") id: Int,
        @Query("siblings") siblings: Boolean = false
    )

    @POST("Kids")
    @Headers("Content-Type: application/json")
    suspend fun CreateKid(@Body kid: Kid)

    @PUT("Kids")
    @Headers("Content-Type: application/json")
    suspend fun UpdateKid(@Body kid: Kid)

    @PUT("Kids/updateSiblings")
    @Headers("Content-Type: application/json")
    suspend fun UpdateSiblings(@Body ids: List<Int>)
}

private class KidsLocalDateAdapter: TypeAdapter<LocalDate>(){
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

private val gson = GsonBuilder()
    .registerTypeAdapter(LocalDate::class.java, KidsLocalDateAdapter())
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

val KidsService: KidsInterface = retrofit.create(KidsInterface::class.java)
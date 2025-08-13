package edu.fadhlan.uasandro.data.remote

import edu.fadhlan.uasandro.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Url

// Catatan: Endpoint PDDikti resmi bervariasi dan biasanya butuh kredensial.
// Di sini kita siapkan client yang membaca baseUrl dan apiKey dari BuildConfig.
// Anda bisa set dari gradle.properties: PDDIKTI_BASE_URL, PDDIKTI_API_KEY.

data class StudentResponse(
    val nama: String?,
    val nim: String?,
    val perguruanTinggi: String?
)

interface PddiktiService {
    // TODO: Sesuaikan path sesuai dokumentasi resmi PDDikti
    @GET("v1/student/{nim}")
    suspend fun getStudentByNim(@Path("nim") nim: String): StudentResponse
}

object PddiktiApiClient {

    val service: PddiktiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val requestBuilder = original.newBuilder()
            // Jika API membutuhkan API key sebagai header
            if (BuildConfig.PDDIKTI_API_KEY.isNotEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer ${BuildConfig.PDDIKTI_API_KEY}")
            }
            chain.proceed(requestBuilder.build())
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(BuildConfig.PDDIKTI_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PddiktiService::class.java)
    }
}



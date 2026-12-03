package com.example.brainbox.network

import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

interface BrainBoxApi {

    // 1. Registro de nuevos jugadores (POST /api/users/register)
    @POST("users/register")
    suspend fun registerUser(
        @Body request: RegisterRequest
    ): Response<ResponseBody>

    // 2. Inicio de sesión (POST /api/users/login)
    @POST("users/login")
    suspend fun loginUser(
        @Body request: LoginRequest
    ): Response<ResponseBody>

    // 3. Guardar partida finalizada (POST /api/sessions)
    @POST("sessions")
    suspend fun createSession(
        @Body request: SessionRequest
    ): Response<ResponseBody>

    // 4. Registrar el detalle de cada pregunta (POST /api/preguntas-partidas)
    @POST("preguntas-partidas")
    suspend fun createQuestionDetail(
        @Body request: QuestionDetailRequest
    ): Response<ResponseBody>

    // 5. Actualizar estadísticas globales de la pregunta (PUT /api/questions/{id})
    @PUT("questions/{id}")
    suspend fun updateQuestionStats(
        @Path("id") questionId: Int,
        @Body request: QuestionStatsUpdate
    ): Response<ResponseBody>
}

object RetrofitClient {

    // URL base primaria configurada con la IP 10.0.3.96
    var baseUrl: String = "https://10.0.3.96:7106/api/"

    private val unsafeOkHttpClient: OkHttpClient by lazy {
        try {
            val trustAllCerts = arrayOf<TrustManager>(
                object : X509TrustManager {
                    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                    override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
                }
            )

            val sslContext = SSLContext.getInstance("SSL")
            sslContext.init(null, trustAllCerts, SecureRandom())

            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            OkHttpClient.Builder()
                .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .addInterceptor(loggingInterceptor)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build()
        } catch (e: Exception) {
            OkHttpClient.Builder().build()
        }
    }

    val api: BrainBoxApi by lazy {
        val formatBaseUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        Retrofit.Builder()
            .baseUrl(formatBaseUrl)
            .client(unsafeOkHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BrainBoxApi::class.java)
    }
}

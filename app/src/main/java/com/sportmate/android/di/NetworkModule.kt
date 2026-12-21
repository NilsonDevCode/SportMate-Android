package com.sportmate.android.di

import android.content.Context
import com.sportmate.android.R
import com.sportmate.android.data.remote.AccountApiService
import com.sportmate.android.data.remote.AuthApiService
import com.sportmate.android.data.remote.EventApiService
import com.sportmate.android.data.remote.GeographyApiService
import com.sportmate.android.data.remote.NotificationApiService
import com.sportmate.android.data.remote.OneShotRequestInterceptor
import com.sportmate.android.data.remote.RegistrationApiService
import com.sportmate.android.data.remote.SportApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private const val JSON_MEDIA_TYPE = "application/json"
private const val HTTPS = "https"
private const val CONNECT_TIMEOUT_SECONDS = 15L
private const val READ_TIMEOUT_SECONDS = 45L
private const val WRITE_TIMEOUT_SECONDS = 20L
private const val CALL_TIMEOUT_SECONDS = 65L

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .followRedirects(false)
        .followSslRedirects(false)
        .addInterceptor(OneShotRequestInterceptor())
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(
        @ApplicationContext context: Context,
        client: OkHttpClient,
        json: Json,
    ): Retrofit {
        val url = context.getString(R.string.sportmate_api_base_url).toHttpUrl()
        require(url.scheme == HTTPS)
        return Retrofit.Builder()
            .baseUrl(url)
            .client(client)
            .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE.toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApiService = retrofit.create(AuthApiService::class.java)

    @Provides
    @Singleton
    fun provideGeographyApi(retrofit: Retrofit): GeographyApiService = retrofit.create(GeographyApiService::class.java)
    @Provides
    @Singleton
    fun provideSportApi(retrofit: Retrofit): SportApiService = retrofit.create(SportApiService::class.java)

    @Provides
    @Singleton
    fun provideEventApi(retrofit: Retrofit): EventApiService = retrofit.create(EventApiService::class.java)
    @Provides
    @Singleton
    fun provideRegistrationApiService(retrofit: Retrofit): RegistrationApiService =
        retrofit.create(RegistrationApiService::class.java)

    @Provides
    @Singleton
    fun provideAccountApi(retrofit: Retrofit): AccountApiService = retrofit.create(AccountApiService::class.java)

    @Provides
    @Singleton
    fun provideNotificationApi(retrofit: Retrofit): NotificationApiService =
        retrofit.create(NotificationApiService::class.java)
}

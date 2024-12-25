package com.sentuh.dsv2.di

import android.content.Context
import com.sentuh.dsv2.data.local.data_store.DSignageDataStoreImpl
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
import com.sentuh.dsv2.domain.repository.DSignageRepository
import com.sentuh.dsv2.domain.use_case.AuthenticationUseCase
import com.sentuh.dsv2.domain.use_case.validate.ValidateHostUrl
import com.sentuh.dsv2.domain.use_case.validate.ValidateInputIdContent
import com.sentuh.dsv2.domain.use_case.validate.ValidateInputIdDevice
import com.sentuh.dsv2.domain.use_case.validate.ValidatePassword
import com.sentuh.dsv2.domain.use_case.validate.ValidateRegistration
import com.sentuh.dsv2.domain.use_case.validate.ValidateUsernameOrEmail
import com.sentuh.dsv2.domain.use_case.validate.ValidateWebSocketUrl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DSignageDataStore {
        return DSignageDataStoreImpl(context)
    }

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                })
            }

            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        android.util.Log.d("Logger Ktor =>", message)
                    }
                }

                level = LogLevel.ALL
            }

            install(WebSockets) {
                contentConverter = KotlinxWebsocketSerializationConverter(Json)
            }
        }
    }

    @Provides
    @Singleton
    fun provideAuthUseCase(
        dsSignageRepository: DSignageRepository,
        validateUsernameOrEmail: ValidateUsernameOrEmail,
        validatePassword: ValidatePassword,
        validateRegistration: ValidateRegistration,
        validateHostUrl: ValidateHostUrl,
        validateWebSocketUrl: ValidateWebSocketUrl,
        validateInputIdDevice: ValidateInputIdDevice,
        validateInputIdContent: ValidateInputIdContent,
    ): AuthenticationUseCase {
        return AuthenticationUseCase(
            repository = dsSignageRepository,
            validateUsername = validateUsernameOrEmail,
            validatePassword = validatePassword,
            validateRegistration = validateRegistration,
            validateHostUrl = validateHostUrl,
            validateWebSocketUrl = validateWebSocketUrl,
            validateInputIdDevice = validateInputIdDevice,
            validateInputIdContent = validateInputIdContent,
        )
    }
}
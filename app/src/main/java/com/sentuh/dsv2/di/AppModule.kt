package com.sentuh.dsv2.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.ketch.Ketch
import com.ketch.NotificationConfig
import com.sentuh.dsv2.R
import com.sentuh.dsv2.data.local.data_store.DSignageDataStoreImpl
import com.sentuh.dsv2.data.local.db.DSignageDb
import com.sentuh.dsv2.data.remote.api.ApiClient
import com.sentuh.dsv2.data.remote.pusher.AndroidPusherConnectSource
import com.sentuh.dsv2.data.remote.ws.WebSocketDataSource
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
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
import io.ktor.client.plugins.resources.Resources
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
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
            install(Resources)
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                })
            }

            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        Log.d("Logger Ktor =>", message)
//                        message.split("\n").forEach {
//                            Log.d("Logger Ktor =>", it)
//                        }
                    }
                }

                level = LogLevel.ALL
            }

            install(WebSockets) {
                contentConverter = KotlinxWebsocketSerializationConverter(
                    Json {
                        prettyPrint = true
                        isLenient = true
                        ignoreUnknownKeys = true
                        encodeDefaults = true
                    }
                )
            }
        }
    }

    @Provides
    @Singleton
    fun provideApiClient(httpClient: HttpClient): ApiClient {
        return ApiClient(httpClient)
    }

    @Provides
    @Singleton
    fun provideWebSocketDataSource(httpClient: HttpClient): WebSocketDataSource {
        return WebSocketDataSource(httpClient)
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DSignageDb {
        return Room.databaseBuilder(
            context,
            DSignageDb::class.java,
            DSignageDb.DB_NAME
        )
            .fallbackToDestructiveMigration(false)
//            .addMigrations(DSignageDb.MIGRATION_1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideAndroidPusher(): AndroidPusherConnectSource {
        return AndroidPusherConnectSource()
    }

    @Provides
    @Singleton
    fun provideIoDispatcher(): CoroutineDispatcher {
        return Dispatchers.IO.limitedParallelism(20)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient() = OkHttpClient()

    @Provides
    @Singleton
    fun provideKetchDownloader(@ApplicationContext context: Context) = Ketch.builder().setNotificationConfig(
        config = NotificationConfig(
            enabled = true,
            smallIcon = R.drawable.ic_play // It is required to pass the smallIcon for notification.
        )
    ).build(context)
}

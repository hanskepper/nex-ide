package com.nexide.di

import com.nexide.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
            })
        }
        engine {
            config {
                connectTimeout(Constants.NETWORK_TIMEOUT_SECONDS.toInt(), java.util.concurrent.TimeUnit.SECONDS)
                readTimeout(Constants.NETWORK_TIMEOUT_SECONDS.toInt(), java.util.concurrent.TimeUnit.SECONDS)
                writeTimeout(Constants.NETWORK_TIMEOUT_SECONDS.toInt(), java.util.concurrent.TimeUnit.SECONDS)
            }
        }
    }
}

package org.megamind.rdc_etat_civil_app.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.io.IOException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import org.megamind.rdc_etat_civil_app.di.factory.HttpClientEngineFactory
import org.megamind.rdc_etat_civil_app.domain.repository.DataStoreRepository


val ktorModule = module {

    single<HttpClient> {

        val dataStoreRepository: DataStoreRepository = get()
        HttpClient(get()) {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true

                })
            }
            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.ALL
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 120_000
                connectTimeoutMillis = 15_000
                socketTimeoutMillis = 120_000
            }
            install(HttpRequestRetry) {
                maxRetries = 2
                exponentialDelay()
                retryIf { _, response -> !response.status.isSuccess() && response.status.value >= 500 }
                retryOnExceptionIf { _, cause ->
                    cause is IOException
                }
            }

            // Plugin personnalisé pour injecter le token dynamiquement
            install(createClientPlugin("AuthPlugin") {
                onRequest { request, _ ->
                    val token = dataStoreRepository.Token.firstOrNull()
                    token?.let {
                        request.header(HttpHeaders.Authorization, "Bearer $it")
                    }
                }
            })
            defaultRequest {
                //  url("http://192.168.1.3:8080/api/v1/")
                url("http://localhost:8070/api/v1/")
                header(HttpHeaders.ContentType, ContentType.Application.Json)



            }
        }
    }


    // crée une nouvelle instance de HttpClientEngine à chaque fois qu'elle est demandée.
    factory<HttpClientEngine> {
        HttpClientEngineFactory().getHttpEngine()
    }
}


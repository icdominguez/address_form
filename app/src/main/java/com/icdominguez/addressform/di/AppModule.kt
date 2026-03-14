package com.icdominguez.addressform.di

import android.util.Log
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.icdominguez.addressform.BuildConfig
import com.icdominguez.addressform.data.apiservice.CountryStateCityApiServiceImpl
import com.icdominguez.addressform.data.apiservice.GeoapifyApiServiceImpl
import com.icdominguez.addressform.data.repository.CountryStateCityRepositoryImpl
import com.icdominguez.addressform.data.repository.GeoapifyRepositoryImpl
import com.icdominguez.addressform.domain.apiservice.CountryStateCityApiService
import com.icdominguez.addressform.domain.apiservice.GeoapifyApiService
import com.icdominguez.addressform.domain.repository.CountryStateCityRepository
import com.icdominguez.addressform.domain.repository.GeoapifyRepository
import com.icdominguez.addressform.presentation.AddressFormViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val AppModule = module {
    single {
        ChuckerInterceptor.Builder(androidContext())
            .maxContentLength(250_000L)
            .redactHeaders("X-CSCAPI-KEY")
            .build()
    }

    single<HttpClient>(named("cscClient")) {
        HttpClient(OkHttp) {
            engine {
                preconfigured = OkHttpClient.Builder()
                    .addInterceptor(get<ChuckerInterceptor>())
                    .build()
            }
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        Log.d("Ktor", message)
                    }
                }
                level = LogLevel.ALL
            }
            defaultRequest {
                url(BuildConfig.CSC_BASE_URL)
                header("X-CSCAPI-KEY", BuildConfig.CSC_API_KEY)
            }
        }
    }

    single<HttpClient>(named("geopifyClient")) {
        HttpClient(OkHttp) {
            engine {
                preconfigured = OkHttpClient.Builder()
                    .addInterceptor(get<ChuckerInterceptor>())
                    .build()
            }
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        Log.d("Ktor", message)
                    }
                }
                level = LogLevel.ALL
            }
            defaultRequest {
                url(BuildConfig.GEOAPIFY_BASE_URL)
            }
        }
    }

    single<CountryStateCityApiService> { CountryStateCityApiServiceImpl(get(named("cscClient"))) }
    single<GeoapifyApiService> { GeoapifyApiServiceImpl(get(named("geopifyClient"))) }

    single<CountryStateCityRepository> { CountryStateCityRepositoryImpl(get()) }
    single<GeoapifyRepository> { GeoapifyRepositoryImpl(get()) }

    viewModelOf(::AddressFormViewModel)
}
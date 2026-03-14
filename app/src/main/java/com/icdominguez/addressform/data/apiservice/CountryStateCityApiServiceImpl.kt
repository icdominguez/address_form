package com.icdominguez.addressform.data.apiservice

import com.icdominguez.addressform.data.model.csc.CityDTO
import com.icdominguez.addressform.data.model.csc.CountryDTO
import com.icdominguez.addressform.data.model.csc.StateDTO
import com.icdominguez.addressform.domain.apiservice.CountryStateCityApiService
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class CountryStateCityApiServiceImpl(private val client: HttpClient): CountryStateCityApiService {
    override suspend fun getCountries(): List<CountryDTO> {
        return client.get("countries").body()
    }

    override suspend fun getStates(countryCode: String): List<StateDTO> {
        return client.get("countries/${countryCode}/states").body()
    }

    override suspend fun getCities(
        countryCode: String,
        stateCode: String,
    ): List<CityDTO> {
        return client.get("countries/${countryCode}/states/${stateCode}/cities").body()
    }
}
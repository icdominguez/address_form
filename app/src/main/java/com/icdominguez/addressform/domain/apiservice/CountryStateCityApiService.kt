package com.icdominguez.addressform.domain.apiservice

import com.icdominguez.addressform.data.model.csc.CityDTO
import com.icdominguez.addressform.data.model.csc.CountryDTO
import com.icdominguez.addressform.data.model.csc.StateDTO

interface CountryStateCityApiService {
    suspend fun getCountries(): List<CountryDTO>
    suspend fun getStates(countryCode: String): List<StateDTO>
    suspend fun getCities(countryCode: String, stateCode: String): List<CityDTO>
}
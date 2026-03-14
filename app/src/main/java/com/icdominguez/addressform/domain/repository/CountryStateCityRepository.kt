package com.icdominguez.addressform.domain.repository

import com.icdominguez.addressform.domain.model.City
import com.icdominguez.addressform.domain.model.Country
import com.icdominguez.addressform.domain.model.State

interface CountryStateCityRepository {
    suspend fun getCountries(): Result<List<Country>>
    suspend fun getStates(countryCode: String): Result<List<State>>
    suspend fun getCities(countryCode: String, stateCode: String): Result<List<City>>
}
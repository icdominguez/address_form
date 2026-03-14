package com.icdominguez.addressform.data.repository

import com.icdominguez.addressform.domain.apiservice.CountryStateCityApiService
import com.icdominguez.addressform.domain.model.City
import com.icdominguez.addressform.domain.model.Country
import com.icdominguez.addressform.domain.model.State
import com.icdominguez.addressform.domain.repository.CountryStateCityRepository

class CountryStateCityRepositoryImpl(
    private val countryStateCityApiService: CountryStateCityApiService
) : CountryStateCityRepository {
    override suspend fun getCountries(): Result<List<Country>> = runCatching {
        countryStateCityApiService.getCountries().map { countryDto ->
            Country(
                name = countryDto.name ?: "",
                code = countryDto.iso2 ?: "",
                emoji = countryDto.emoji ?: "",
            )
        }
    }

    override suspend fun getStates(countryCode: String): Result<List<State>> = runCatching {
        countryStateCityApiService.getStates(
            countryCode = countryCode
        ).map { stateDTO ->
            State(
                name = stateDTO.name ?: "",
                code = stateDTO.iso2 ?: "",
            )
        }
    }

    override suspend fun getCities(
        countryCode: String,
        stateCode: String
    ): Result<List<City>> = runCatching {
        countryStateCityApiService.getCities(
            countryCode = countryCode,
            stateCode = stateCode
        ).map { cityDTO ->
            City(
                name = cityDTO.name ?: ""
            )
        }
    }
}
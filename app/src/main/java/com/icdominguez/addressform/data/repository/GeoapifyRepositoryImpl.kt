package com.icdominguez.addressform.data.repository

import com.icdominguez.addressform.domain.apiservice.GeoapifyApiService
import com.icdominguez.addressform.domain.model.Address
import com.icdominguez.addressform.domain.repository.GeoapifyRepository

class GeoapifyRepositoryImpl(
    private val geoapifyApiService: GeoapifyApiService
) : GeoapifyRepository {
    override suspend fun getPlace(text: String): Result<String> = runCatching {
        geoapifyApiService.search(text = text).results[0].placeId
    }

    override suspend fun getSuggestedAddresses(
        placeId: String,
        query: String
    ): Result<List<Address>> = runCatching {
        geoapifyApiService.autocomplete(
            text = query,
            placeId = placeId
        ).results.map { addressDTO ->
            Address(
                full = addressDTO.formatted ?: ""
            )
        }
    }
}
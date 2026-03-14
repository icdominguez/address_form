package com.icdominguez.addressform.domain.repository

import com.icdominguez.addressform.domain.model.Address

interface GeoapifyRepository {
    suspend fun getPlace(text: String): Result<String>
    suspend fun getSuggestedAddresses(placeId: String, query: String): Result<List<Address>>
}
package com.icdominguez.addressform.domain.apiservice

import com.icdominguez.addressform.data.model.geoapify.GeoapifyAutocompleteResponse
import com.icdominguez.addressform.data.model.geoapify.GeoapifySearchResponse

interface GeoapifyApiService {
    suspend fun search(text: String): GeoapifySearchResponse
    suspend fun autocomplete(text: String, placeId: String): GeoapifyAutocompleteResponse
}
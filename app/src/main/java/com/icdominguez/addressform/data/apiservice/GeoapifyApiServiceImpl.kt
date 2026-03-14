package com.icdominguez.addressform.data.apiservice

import com.icdominguez.addressform.BuildConfig
import com.icdominguez.addressform.data.model.geoapify.GeoapifyAutocompleteResponse
import com.icdominguez.addressform.data.model.geoapify.GeoapifySearchResponse
import com.icdominguez.addressform.domain.apiservice.GeoapifyApiService
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import java.util.Locale

class GeoapifyApiServiceImpl(private val client: HttpClient) : GeoapifyApiService {
    override suspend fun search(text: String): GeoapifySearchResponse {
        val lang = Locale.getDefault().language
        return client.get("search?text=${text}&lang=${lang}&format=json&apiKey=${BuildConfig.GEOAPIFY_API_KEY}").body()
    }

    override suspend fun autocomplete(
        text: String,
        placeId: String
    ): GeoapifyAutocompleteResponse {
        val lang = Locale.getDefault().language
        return client.get("autocomplete?text=${text}&filter=${placeId}&lang=${lang}&limit=10&format=json&apiKey=${BuildConfig.GEOAPIFY_API_KEY}").body()
    }
}
package com.icdominguez.addressform.data.model.geoapify

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeoapifySearchResponse(
    val results: List<PlaceDTO>
)

@Serializable
data class PlaceDTO(
    @SerialName("place_id")
    val placeId: String = ""
)
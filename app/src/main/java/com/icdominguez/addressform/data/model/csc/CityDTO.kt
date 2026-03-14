package com.icdominguez.addressform.data.model.csc

import kotlinx.serialization.Serializable

@Serializable
data class CityDTO (
    val id: String? = null,
    val name: String? = null,
    val latitude: String? = null,
    val longitude: String? = null
)
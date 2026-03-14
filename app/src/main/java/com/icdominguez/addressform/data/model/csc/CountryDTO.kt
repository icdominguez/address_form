package com.icdominguez.addressform.data.model.csc

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CountryDTO(
    val id: String? = null,
    val name: String? = null,
    val iso2: String? = null,
    val iso3: String? = null,
    @SerialName("phonecode")
    val phoneCode: String? = null,
    val capital: String? = null,
    val currency: String? = null,
    val native: String? = null,
    val emoji: String? = null,
)
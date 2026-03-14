package com.icdominguez.addressform.data.model.geoapify

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeoapifyAutocompleteResponse (
    val results: List<AddressDTO>
)

@Serializable
data class AddressDTO(
    @SerialName("postcode")
    val postCode: String? = null,
    @SerialName("address_line1")
    val address: String? = null,
    val formatted: String? = null,
)
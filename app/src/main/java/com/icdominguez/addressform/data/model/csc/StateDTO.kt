package com.icdominguez.addressform.data.model.csc

import kotlinx.serialization.Serializable

@Serializable
data class StateDTO(
    val id: String? = null,
    val name: String? = null,
    val iso2: String? = null,
)

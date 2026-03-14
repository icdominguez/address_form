package com.icdominguez.addressform.presentation

interface AddressFormUiEvent {
    data class OnNetworkError(val errorMessage: String): AddressFormUiEvent
    data class OnCreateCompanyClicked(val address: String): AddressFormUiEvent
}
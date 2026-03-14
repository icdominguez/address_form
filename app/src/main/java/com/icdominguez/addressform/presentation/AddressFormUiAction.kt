package com.icdominguez.addressform.presentation

sealed interface AddressFormUiAction {
    // region Countries
    data class OnCountryTextChanged(val countryText: String): AddressFormUiAction
    data class OnCountrySelected(val countryName: String): AddressFormUiAction
    data object OnClearCountryQueryClicked: AddressFormUiAction
    // end region
    // region State
    data class OnStateTextChanged(val stateQuery: String): AddressFormUiAction
    data class OnStateSelected(val state: String): AddressFormUiAction
    data object OnClearStateQueryClicked: AddressFormUiAction
    // end region
    // region City
    data class OnCityTextChanged(val cityQuery: String): AddressFormUiAction
    data class OnCitySelected(val city: String): AddressFormUiAction
    data object OnClearCityQueryClicked: AddressFormUiAction
    // end region
    // region Address
    data class OnAddressTextChanged(val addressQuery: String): AddressFormUiAction
    data class OnAddressSelected(val address: String): AddressFormUiAction
    data object OnClearAddressQueryClicked: AddressFormUiAction
    // end region
    data object OnCreateCompanyClicked: AddressFormUiAction
}
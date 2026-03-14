package com.icdominguez.addressform.presentation

import com.icdominguez.addressform.domain.model.Address
import com.icdominguez.addressform.domain.model.City
import com.icdominguez.addressform.domain.model.Country
import com.icdominguez.addressform.domain.model.State

data class AddressFormState(
    val isCountriesLoading: Boolean = false,
    val countries: List<Country> = emptyList(),
    val isStatesLoading: Boolean = false,
    val states: List<State> = emptyList(),
    val isCitiesLoading: Boolean = false,
    val cities: List<City> = emptyList(),
    val isAddressesLoading: Boolean = false,
    val addresses: List<Address> = emptyList(),
    val filteredCountries: List<Country> = emptyList(),
    val filteredStates: List<State> = emptyList(),
    val filteredCities: List<City> = emptyList(),
    val selectedCountry: Country? = null,
    val selectedState: State? = null,
    val selectedCity: City? = null,
    val selectedAddress: Address? = null,
    val countryQuery: String = "",
    val stateQuery: String = "",
    val cityQuery: String = "",
    val addressQuery: String = "",
    val showCountries: Boolean = false,
    val showStates: Boolean = false,
    val showCities: Boolean = false,
    val showAddressSuggestions: Boolean = false,
    val focusTarget: AddressField? = null,
)
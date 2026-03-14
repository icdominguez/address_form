package com.icdominguez.addressform.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.icdominguez.addressform.domain.model.City
import com.icdominguez.addressform.domain.model.Country
import com.icdominguez.addressform.domain.model.State
import com.icdominguez.addressform.domain.repository.CountryStateCityRepository
import com.icdominguez.addressform.domain.repository.GeoapifyRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddressFormViewModel(
    private val countryStateCityRepository: CountryStateCityRepository,
    private val geoapifyRepository: GeoapifyRepository,
): ViewModel() {
    private val _state = MutableStateFlow(AddressFormState())
    val state = _state.asStateFlow()

    private val _event = Channel<AddressFormUiEvent>()
    val event = _event.receiveAsFlow()

    init {
        getCountries()
    }

    fun onAction(action: AddressFormUiAction) {
        when(action) {
            // region Countries
            is AddressFormUiAction.OnCountryTextChanged -> onCountryTextChanged(action.countryText)
            is AddressFormUiAction.OnCountrySelected -> onCountrySelected(action.countryName)
            is AddressFormUiAction.OnClearCountryQueryClicked -> onClearCountryQueryClicked()
            // end region
            // region States
            is AddressFormUiAction.OnStateTextChanged -> onStateTextChanged(action.stateQuery)
            is AddressFormUiAction.OnStateSelected -> onStateSelected(action.state)
            is AddressFormUiAction.OnClearStateQueryClicked -> onClearStateQueryClicked()
            // end region
            // region Cities
            is AddressFormUiAction.OnCityTextChanged -> onCityTextChanged(action.cityQuery)
            is AddressFormUiAction.OnCitySelected -> onCitySelected(action.city)
            is AddressFormUiAction.OnClearCityQueryClicked -> onClearCityQueryClicked()
            // end region
            // region Addresses
            is AddressFormUiAction.OnAddressTextChanged -> onAddressTextChanged(action.addressQuery)
            is AddressFormUiAction.OnAddressSelected -> onAddressSelected(action.address)
            is AddressFormUiAction.OnClearAddressQueryClicked -> onClearAddressQueryClicked()
            // end region
            is AddressFormUiAction.OnCreateCompanyClicked -> {
                viewModelScope.launch {
                    _event.send(AddressFormUiEvent.OnCreateCompanyClicked(address = state.value.selectedAddress?.full ?: ""))
                }
            }
        }
    }

    private fun getCountries() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isCountriesLoading = true
                )
            }

            countryStateCityRepository.getCountries()
                .onSuccess { countries ->
                    _state.update {
                        it.copy(
                            countries = countries,
                            filteredCountries = countries,
                            isCountriesLoading = false,
                            focusTarget = AddressField.COUNTRY,
                        )
                    }
                }
                .onFailure { exception ->
                    Log.i("icd", "Error getting countries: ${exception.message}")
                }
        }
    }
    private fun getStates(country: Country?) {
        viewModelScope.launch {
            countryStateCityRepository.getStates(
                countryCode = country?.code ?: ""
            ).onSuccess { states ->
                _state.update {
                    it.copy(
                        countryQuery = country?.name ?: "",
                        selectedCountry = country,
                        states = states,
                        isStatesLoading = false,
                        focusTarget = AddressField.STATE,
                    )
                }
            }.onFailure { exception ->
                Log.i("icd", "Error getting states: ${exception.message}")
            }
        }
    }
    private fun getCities(state: State?) {
        viewModelScope.launch {
            countryStateCityRepository.getCities(
                countryCode = _state.value.selectedCountry?.code ?: "",
                stateCode = state?.code ?: ""
            ).onSuccess { cities ->
                _state.update {
                    it.copy(
                        cities = cities,
                        stateQuery = state?.name ?: _state.value.stateQuery,
                        selectedState = state,
                        isCitiesLoading = false,
                        focusTarget = AddressField.CITY,
                    )
                }
            }.onFailure { exception ->
                Log.i("icd", "Error getting states: ${exception.message}")
            }
        }
    }
    private fun getPlace(selectedCity: City?) {
        viewModelScope.launch {
            geoapifyRepository.getPlace(
                text = selectedCity?.name ?: ""
            ).onSuccess { placeId ->
                _state.update {
                    it.copy(
                        cityQuery = selectedCity?.name ?: _state.value.cityQuery,
                        selectedCity = selectedCity?.copy(
                            placeId = placeId
                        ),
                        isAddressesLoading = false,
                        focusTarget = AddressField.ADDRESS,
                    )
                }
            }.onFailure { exception ->
                Log.i("icd", "There was an error getting the place id: $exception")
            }
        }
    }
    private fun getSuggestedAddresses(addressQuery: String) {
        viewModelScope.launch {
            geoapifyRepository.getSuggestedAddresses(
                placeId = _state.value.selectedCity?.placeId ?: "",
                query = addressQuery
            ).onSuccess { addresses ->
                _state.update {
                    it.copy(
                        addresses = addresses,
                        showAddressSuggestions = true,
                    )
                }
            }.onFailure { exception ->
                Log.i("icd", "There was an error getting addresses ${exception.message}")
            }
        }
    }

    private fun onCountryTextChanged(countryQuery: String) {
        _state.update {
            it.copy(
                countryQuery = countryQuery,
                showCountries = countryQuery.length >= 3,
                filteredCountries = _state.value.countries.filter {
                    it.name.lowercase().contains(countryQuery.lowercase())
                },
            )
        }
    }
    private fun onCountrySelected(countryName: String) {
        _state.update {
            it.copy(
                isStatesLoading = true,
                showCountries = false,
                focusTarget = null,
            )
        }
        val selectedCountry = state.value.countries.find { it.name.equals(countryName, ignoreCase = true) }
        getStates(selectedCountry)
    }
    private fun onClearCountryQueryClicked() {
        _state.update {
            it.copy(
                countryQuery = "",
                showCountries = false,
                selectedCountry = null,
                selectedState = null,
                stateQuery = "",
                selectedCity = null,
                cityQuery = "",
                selectedAddress = null,
                addressQuery = "",
                focusTarget = AddressField.COUNTRY,
            )
        }
    }

    private fun onStateTextChanged(stateQuery: String) {
        _state.update {
            it.copy(
                stateQuery = stateQuery,
                showStates = stateQuery.length >= 3,
                filteredStates = _state.value.states.filter {
                    it.name.lowercase().contains(stateQuery.lowercase())
                }
            )
        }
    }
    private fun onStateSelected(stateName: String) {
            _state.update {
                it.copy(
                    isCitiesLoading = true,
                    showStates = false,
                    focusTarget = null,
                )
            }

            val selectedState = state.value.states.find { it.name.equals(stateName, ignoreCase = true) }
            getCities(selectedState)
    }
    private fun onClearStateQueryClicked() {
        _state.update {
            it.copy(
                stateQuery = "",
                showStates = false,
                selectedState = null,
                selectedCity = null,
                cityQuery = "",
                selectedAddress = null,
                addressQuery = "",
                focusTarget = AddressField.STATE,
            )
        }
    }

    private fun onCityTextChanged(cityQuery: String) {
        _state.update {
            it.copy(
                cityQuery = cityQuery,
                showCities = cityQuery.length >= 3,
                filteredCities = _state.value.cities.filter { it.name.lowercase().contains(cityQuery.lowercase()) }
            )
        }
    }
    private fun onCitySelected(cityName: String) {
        _state.update {
            it.copy(
                isAddressesLoading = true,
                showCities = false,
                focusTarget = null,
            )
        }
        val selectedCity = state.value.cities.find { it.name.equals(cityName, ignoreCase = true) }
        getPlace(selectedCity)
    }
    private fun onClearCityQueryClicked() {
        _state.update {
            it.copy(
                cityQuery = "",
                showCities = false,
                selectedAddress = null,
                addressQuery = "",
                focusTarget = AddressField.CITY,
            )
        }
    }

    private fun onAddressTextChanged(addressQuery: String) {
        _state.update {
            it.copy(
                addressQuery = addressQuery,
            )
        }

        getSuggestedAddresses(addressQuery)
    }
    private fun onAddressSelected(fullAddress: String) {
        val selectedAddress =
            _state.value.addresses.find { it.full.equals(fullAddress, ignoreCase = true) }

        _state.update {
            it.copy(
                addressQuery = selectedAddress?.full ?: _state.value.addressQuery,
                selectedAddress = selectedAddress,
                showAddressSuggestions = false
            )
        }
    }
    private fun onClearAddressQueryClicked() {
        _state.update {
            it.copy(
                addressQuery = "",
                showAddressSuggestions = false,
                focusTarget = AddressField.ADDRESS,
            )
        }
    }
}
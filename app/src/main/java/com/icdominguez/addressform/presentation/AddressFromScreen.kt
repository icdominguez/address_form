package com.icdominguez.addressform.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.icdominguez.addressform.presentation.composables.CustomDropDownMenu
import com.icdominguez.addressform.presentation.theme.Typography
import com.icdominguez.addressform.presentation.utils.ObserveAsEvents
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun AddressFromScreen(
    modifier: Modifier = Modifier,
    addressFormViewModel: AddressFormViewModel = koinViewModel()
) {
    val state = addressFormViewModel.state.collectAsStateWithLifecycle().value
    val onAction = addressFormViewModel::onAction
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val focusRequesters = remember {
        AddressField.entries.associateWith { FocusRequester() }
    }

    LaunchedEffect(state.focusTarget) {
        state.focusTarget?.let { addressField ->
            focusRequesters.getValue(addressField).requestFocus()
        }
    }

    ObserveAsEvents(
        flow = addressFormViewModel.event
    ) { event ->
        when(event) {
            is AddressFormUiEvent.OnNetworkError -> {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = event.errorMessage
                    )
                }
            }
            is AddressFormUiEvent.OnCreateCompanyClicked -> {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = event.address
                    )
                }
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                modifier = Modifier
                    .padding(8.dp),
                hostState = snackbarHostState,
                snackbar = { data ->
                    Snackbar(
                        containerColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        action = {},
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = data.visuals.message,
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(all = 16.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
        ) {

            Text(
                text = "ADDRESS",
                style = Typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(text = "Company address")

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // region Countries
                CustomDropDownMenu(
                    query = state.countryQuery,
                    label = "Country",
                    isDropDownListVisible = state.showCountries,
                    items = state.filteredCountries.map { it.name },
                    isEnabled = !state.isCountriesLoading,
                    isLoading = state.isCountriesLoading,
                    focusRequester = focusRequesters.getValue(AddressField.COUNTRY),
                    onQueryChange = { onAction(AddressFormUiAction.OnCountryTextChanged(it)) },
                    onClearQueryClicked = { onAction(AddressFormUiAction.OnClearCountryQueryClicked) },
                    onDropDownItemClicked = { onAction(AddressFormUiAction.OnCountrySelected(it)) },
                )

                // region States
                CustomDropDownMenu(
                    query = state.stateQuery,
                    label = "State",
                    isDropDownListVisible = state.showStates,
                    items = state.filteredStates.map { it.name },
                    isLoading = state.isStatesLoading,
                    isEnabled = state.selectedCountry != null,
                    focusRequester = focusRequesters.getValue(AddressField.STATE),
                    onQueryChange = { onAction(AddressFormUiAction.OnStateTextChanged(it)) },
                    onClearQueryClicked = { onAction(AddressFormUiAction.OnClearStateQueryClicked) },
                    onDropDownItemClicked = { onAction(AddressFormUiAction.OnStateSelected(it)) }
                )

                // region Cities
                CustomDropDownMenu(
                    query = state.cityQuery,
                    label = "City",
                    isDropDownListVisible = state.showCities,
                    items = state.filteredCities.map { it.name },
                    isLoading = state.isCitiesLoading,
                    isEnabled = state.selectedCountry != null && state.selectedState != null,
                    focusRequester = focusRequesters.getValue(AddressField.CITY),
                    onQueryChange = { onAction(AddressFormUiAction.OnCityTextChanged(it)) },
                    onClearQueryClicked = { onAction(AddressFormUiAction.OnClearCityQueryClicked) },
                    onDropDownItemClicked = { onAction(AddressFormUiAction.OnCitySelected(it)) }
                )

                // region Address
                CustomDropDownMenu(
                    query = state.addressQuery,
                    label = "Address",
                    isDropDownListVisible = state.showAddressSuggestions,
                    items = state.addresses.map { it.full },
                    isLoading = state.isAddressesLoading,
                    isEnabled = state.selectedCountry != null && state.selectedState != null && state.selectedCity != null,
                    focusRequester = focusRequesters.getValue(AddressField.ADDRESS),
                    maxLines = 3,
                    onQueryChange = { onAction(AddressFormUiAction.OnAddressTextChanged(it)) },
                    onClearQueryClicked = { onAction(AddressFormUiAction.OnClearAddressQueryClicked) },
                    onDropDownItemClicked = { onAction(AddressFormUiAction.OnAddressSelected(it)) }
                )

            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = ShapeDefaults.Large
                    ),
                onClick = {
                    onAction(AddressFormUiAction.OnCreateCompanyClicked)
                },
                enabled = state.selectedCountry != null && state.selectedState != null && state.selectedCity != null && state.selectedAddress != null
            ) {
                Text(
                    text = "Crear empresa",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddressFromScreenPreview() {
    AddressFromScreen()
}
package com.example.shoppiapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.shoppiapp.domain.validation.AddressValidationResult
import com.example.shoppiapp.ui.screens.christmasTextFieldColors
import com.example.shoppiapp.ui.theme.AccentRed
import com.example.shoppiapp.ui.theme.ChristmasGreen
import com.example.shoppiapp.ui.theme.DarkCocoa

@Composable
fun AddressFormFields(
    street: String,
    onStreetChange: (String) -> Unit,
    exteriorNumber: String,
    onExteriorNumberChange: (String) -> Unit,
    interiorNumber: String,
    onInteriorNumberChange: (String) -> Unit,
    neighborhood: String,
    onNeighborhoodChange: (String) -> Unit,
    city: String,
    onCityChange: (String) -> Unit,
    validation: AddressValidationResult,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Dirección de entrega",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ChristmasGreen
        )

        OutlinedTextField(
            value = street,
            onValueChange = onStreetChange,
            label = { Text("Calle") },
            singleLine = true,
            isError = validation.streetError != null,
            supportingText = {
                if (validation.streetError != null) {
                    Text(text = validation.streetError, color = AccentRed)
                }
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            colors = christmasTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = exteriorNumber,
                onValueChange = onExteriorNumberChange,
                label = { Text("Núm. exterior") },
                singleLine = true,
                isError = validation.exteriorNumberError != null,
                supportingText = {
                    if (validation.exteriorNumberError != null) {
                        Text(text = validation.exteriorNumberError, color = AccentRed)
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                colors = christmasTextFieldColors(),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = interiorNumber,
                onValueChange = onInteriorNumberChange,
                label = { Text("Núm. interior (opcional)") },
                singleLine = true,
                isError = validation.interiorNumberError != null,
                supportingText = validation.interiorNumberError?.let { error ->
                    { Text(text = error, color = AccentRed) }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                colors = christmasTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = neighborhood,
            onValueChange = onNeighborhoodChange,
            label = { Text("Colonia") },
            singleLine = true,
            isError = validation.neighborhoodError != null,
            supportingText = {
                if (validation.neighborhoodError != null) {
                    Text(text = validation.neighborhoodError, color = AccentRed)
                }
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            colors = christmasTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = city,
            onValueChange = onCityChange,
            label = { Text("Ciudad") },
            singleLine = true,
            isError = validation.cityError != null,
            supportingText = {
                if (validation.cityError != null) {
                    Text(text = validation.cityError, color = AccentRed)
                }
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            colors = christmasTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

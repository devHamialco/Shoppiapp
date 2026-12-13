package com.example.shoppiapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.shoppiapp.domain.formatting.OrderDateFormatter
import com.example.shoppiapp.domain.model.Address
import com.example.shoppiapp.domain.model.User
import com.example.shoppiapp.domain.validation.ProfileValidationResult
import com.example.shoppiapp.ui.components.AddressFormFields
import com.example.shoppiapp.ui.components.AddressMapCard
import com.example.shoppiapp.ui.components.CandyCaneStripe
import com.example.shoppiapp.ui.components.ResponsiveButtonText
import com.example.shoppiapp.ui.theme.AccentRed
import com.example.shoppiapp.ui.theme.ChristmasGreen
import com.example.shoppiapp.ui.theme.DarkCocoa
import com.example.shoppiapp.ui.theme.DeepRed
import com.example.shoppiapp.ui.theme.HolidayYellow
import com.example.shoppiapp.ui.theme.SnowWhite
import com.example.shoppiapp.ui.theme.WarmGold

@Composable
fun ProfileScreen(
    user: User,
    validation: ProfileValidationResult,
    generalError: String?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveProfile: (firstName: String, lastName: String, phone: String, newPassword: String, confirmPassword: String, address: Address) -> Unit,
    onFieldEdited: () -> Unit
) {
    var firstName by rememberSaveable(user.id) { mutableStateOf(user.firstName) }
    var lastName by rememberSaveable(user.id) { mutableStateOf(user.lastName) }
    var phone by rememberSaveable(user.id) { mutableStateOf(user.phone) }
    var street by rememberSaveable(user.id) { mutableStateOf(user.address.street) }
    var exteriorNumber by rememberSaveable(user.id) { mutableStateOf(user.address.exteriorNumber) }
    var interiorNumber by rememberSaveable(user.id) { mutableStateOf(user.address.interiorNumber) }
    var neighborhood by rememberSaveable(user.id) { mutableStateOf(user.address.neighborhood) }
    var city by rememberSaveable(user.id) { mutableStateOf(user.address.city) }
    var newPassword by rememberSaveable(user.id) { mutableStateOf("") }
    var confirmPassword by rememberSaveable(user.id) { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    var previewAddress by remember(user.id, user.address) { mutableStateOf(user.address) }

    Scaffold(
        containerColor = SnowWhite,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                SubScreenTopBar(
                    title = "Mis datos",
                    onBack = onBack
                )
                CandyCaneStripe(height = 6.dp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SnowWhite)
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = HolidayYellow),
                border = BorderStroke(1.5.dp, WarmGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Último inicio de sesión",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkCocoa
                    )
                    Text(
                        text = user.lastLoginAtMillis?.let { OrderDateFormatter.formatDateTime(it) }
                            ?: "Sesión actual",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepRed
                    )
                }
            }

            AddressMapCard(address = previewAddress)

            if (generalError != null) {
                ErrorBanner(message = generalError)
            }

            OutlinedTextField(
                value = firstName,
                onValueChange = { input ->
                    firstName = input.filterNot { it.isDigit() }
                    onFieldEdited()
                },
                label = { Text("Nombre(s)") },
                singleLine = true,
                isError = validation.firstNameError != null,
                supportingText = validation.firstNameError?.let { error ->
                    { Text(text = error, color = AccentRed) }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                colors = christmasTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = lastName,
                onValueChange = { input ->
                    lastName = input.filterNot { it.isDigit() }
                    onFieldEdited()
                },
                label = { Text("Apellido(s)") },
                singleLine = true,
                isError = validation.lastNameError != null,
                supportingText = validation.lastNameError?.let { error ->
                    { Text(text = error, color = AccentRed) }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                colors = christmasTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    phone = input.filter { it.isDigit() }.take(10)
                    onFieldEdited()
                },
                label = { Text("Número de contacto") },
                singleLine = true,
                isError = validation.phoneError != null,
                supportingText = validation.phoneError?.let { error ->
                    { Text(text = error, color = AccentRed) }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                colors = christmasTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            AddressFormFields(
                street = street,
                onStreetChange = {
                    street = it
                    onFieldEdited()
                },
                exteriorNumber = exteriorNumber,
                onExteriorNumberChange = {
                    exteriorNumber = it
                    onFieldEdited()
                },
                interiorNumber = interiorNumber,
                onInteriorNumberChange = {
                    interiorNumber = it
                    onFieldEdited()
                },
                neighborhood = neighborhood,
                onNeighborhoodChange = {
                    neighborhood = it
                    onFieldEdited()
                },
                city = city,
                onCityChange = {
                    city = it
                    onFieldEdited()
                },
                validation = validation.addressValidation
            )

            OutlinedButton(
                onClick = {
                    previewAddress = Address(
                        street = street.trim(),
                        exteriorNumber = exteriorNumber.trim(),
                        interiorNumber = interiorNumber.trim(),
                        neighborhood = neighborhood.trim(),
                        city = city.trim()
                    )
                },
                border = BorderStroke(1.5.dp, WarmGold),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = HolidayYellow,
                    contentColor = DarkCocoa
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                ResponsiveButtonText(
                    text = "Ver esta dirección en el mapa",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Text(
                text = "Cambiar contraseña (opcional)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ChristmasGreen
            )

            OutlinedTextField(
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    onFieldEdited()
                },
                label = { Text("Nueva contraseña") },
                singleLine = true,
                isError = validation.newPasswordError != null,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    PasswordVisibilityToggle(
                        visible = showPassword,
                        onToggle = { showPassword = !showPassword }
                    )
                },
                supportingText = validation.newPasswordError?.let { error ->
                    { Text(text = error, color = AccentRed) }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                colors = christmasTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    onFieldEdited()
                },
                label = { Text("Confirmar nueva contraseña") },
                singleLine = true,
                isError = validation.confirmPasswordError != null,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    PasswordVisibilityToggle(
                        visible = showPassword,
                        onToggle = { showPassword = !showPassword }
                    )
                },
                supportingText = validation.confirmPasswordError?.let { error ->
                    { Text(text = error, color = AccentRed) }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                colors = christmasTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val editedAddress = Address(
                        street = street,
                        exteriorNumber = exteriorNumber,
                        interiorNumber = interiorNumber,
                        neighborhood = neighborhood,
                        city = city
                    )
                    previewAddress = editedAddress
                    onSaveProfile(firstName, lastName, phone, newPassword, confirmPassword, editedAddress)
                    if (validation.isValid) {
                        newPassword = ""
                        confirmPassword = ""
                    }
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChristmasGreen,
                    contentColor = SnowWhite,
                    disabledContainerColor = HolidayYellow,
                    disabledContentColor = DarkCocoa
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                ResponsiveButtonText(
                    text = if (isBusy) "Guardando..." else "Guardar cambios",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

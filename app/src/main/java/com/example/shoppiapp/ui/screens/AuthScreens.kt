package com.example.shoppiapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.shoppiapp.R
import com.example.shoppiapp.domain.model.Address
import com.example.shoppiapp.domain.model.User
import com.example.shoppiapp.domain.validation.RegistrationValidationResult
import com.example.shoppiapp.ui.components.AddressFormFields
import com.example.shoppiapp.ui.components.AppIcons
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
fun RegisterScreen(
    validation: RegistrationValidationResult,
    generalError: String?,
    hasExistingAccounts: Boolean,
    isBusy: Boolean,
    onRegister: (firstName: String, lastName: String, phone: String, password: String, confirmPassword: String, address: Address) -> Unit,
    onBackToLogin: () -> Unit,
    onFieldEdited: () -> Unit
) {
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var street by rememberSaveable { mutableStateOf("") }
    var exteriorNumber by rememberSaveable { mutableStateOf("") }
    var interiorNumber by rememberSaveable { mutableStateOf("") }
    var neighborhood by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SnowWhite)
            .safeDrawingPadding()
            .imePadding()
    ) {
        CandyCaneStripe(height = 10.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ChristmasGreen, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Shoppiapp",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(56.dp)
                )
                Text(
                    text = "Crea tu cuenta para empezar a comprar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HolidayYellow
                )
            }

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
                label = { Text("Teléfono celular") },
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

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    onFieldEdited()
                },
                label = { Text("Contraseña") },
                singleLine = true,
                isError = validation.passwordError != null,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    PasswordVisibilityToggle(
                        visible = showPassword,
                        onToggle = { showPassword = !showPassword }
                    )
                },
                supportingText = validation.passwordError?.let { error ->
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
                label = { Text("Confirmar contraseña") },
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

            Button(
                onClick = {
                    onRegister(
                        firstName,
                        lastName,
                        phone,
                        password,
                        confirmPassword,
                        Address(
                            street = street,
                            exteriorNumber = exteriorNumber,
                            interiorNumber = interiorNumber,
                            neighborhood = neighborhood,
                            city = city
                        )
                    )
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
                    text = if (isBusy) "Creando cuenta..." else "Crear cuenta",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (hasExistingAccounts) {
                OutlinedButton(
                    onClick = onBackToLogin,
                    border = BorderStroke(1.5.dp, DeepRed),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SnowWhite,
                        contentColor = DeepRed
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    ResponsiveButtonText(
                        text = "Volver a iniciar sesión",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }

        CandyCaneStripe(height = 8.dp)
    }
}

@Composable
fun LoginScreen(
    registeredUsers: List<User>,
    selectedUser: User?,
    bannerMessage: String?,
    errorMessage: String?,
    isBusy: Boolean,
    onSelectAccount: (Long) -> Unit,
    onLogin: (password: String) -> Unit,
    onCreateAccount: () -> Unit
) {
    var password by rememberSaveable(selectedUser?.id) { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var showAccountPicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SnowWhite)
            .safeDrawingPadding()
            .imePadding()
    ) {
        CandyCaneStripe(height = 10.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ChristmasGreen, RoundedCornerShape(16.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Shoppiapp",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(64.dp)
                )
                Text(
                    text = if (selectedUser != null) {
                        "Hola de nuevo, ${selectedUser.firstName}"
                    } else {
                        "Inicia sesión para continuar"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = HolidayYellow
                )
                if (selectedUser != null) {
                    Text(
                        text = "${selectedUser.fullName} · ••••••${selectedUser.phone.takeLast(4)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SnowWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (bannerMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = HolidayYellow),
                    border = BorderStroke(1.dp, WarmGold),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = bannerMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkCocoa,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (errorMessage != null) {
                ErrorBanner(message = errorMessage)
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                singleLine = true,
                isError = errorMessage != null,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    PasswordVisibilityToggle(
                        visible = showPassword,
                        onToggle = { showPassword = !showPassword }
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                colors = christmasTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = { onLogin(password) },
                enabled = !isBusy && selectedUser != null,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepRed,
                    contentColor = SnowWhite,
                    disabledContainerColor = HolidayYellow,
                    disabledContentColor = DarkCocoa
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                ResponsiveButtonText(
                    text = if (isBusy) "Verificando..." else "Iniciar sesión",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (registeredUsers.size > 1) {
                OutlinedButton(
                    onClick = { showAccountPicker = !showAccountPicker },
                    border = BorderStroke(1.5.dp, WarmGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = HolidayYellow,
                        contentColor = DarkCocoa
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.SwapHoriz,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ResponsiveButtonText(
                        text = if (showAccountPicker) "Ocultar cuentas" else "Cambiar de cuenta (${registeredUsers.size})",
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                if (showAccountPicker) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        registeredUsers.forEach { user ->
                            val isSelected = user.id == selectedUser?.id
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) HolidayYellow else SnowWhite
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) ChristmasGreen else WarmGold
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectAccount(user.id)
                                        showAccountPicker = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = user.fullName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkCocoa
                                        )
                                        Text(
                                            text = "Tel: ••••••${user.phone.takeLast(4)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DarkCocoa
                                        )
                                    }
                                    if (isSelected) {
                                        Text(
                                            text = "Activa",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ChristmasGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            OutlinedButton(
                onClick = onCreateAccount,
                border = BorderStroke(1.5.dp, ChristmasGreen),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SnowWhite,
                    contentColor = ChristmasGreen
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = AppIcons.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                ResponsiveButtonText(
                    text = "Crear cuenta nueva",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        CandyCaneStripe(height = 8.dp)
    }
}

@Composable
internal fun PasswordVisibilityToggle(
    visible: Boolean,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier.size(48.dp)
    ) {
        Icon(
            imageVector = if (visible) AppIcons.VisibilityOff else AppIcons.Visibility,
            contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña",
            tint = DeepRed
        )
    }
}

@Composable
internal fun ErrorBanner(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AccentRed),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = SnowWhite,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
internal fun christmasTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = DarkCocoa,
    unfocusedTextColor = DarkCocoa,
    focusedContainerColor = SnowWhite,
    unfocusedContainerColor = SnowWhite,
    errorContainerColor = SnowWhite,
    cursorColor = DeepRed,
    focusedBorderColor = ChristmasGreen,
    unfocusedBorderColor = WarmGold,
    errorBorderColor = AccentRed,
    focusedLabelColor = ChristmasGreen,
    unfocusedLabelColor = DarkCocoa,
    errorLabelColor = AccentRed
)

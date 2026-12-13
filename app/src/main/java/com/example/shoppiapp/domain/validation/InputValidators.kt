package com.example.shoppiapp.domain.validation

import com.example.shoppiapp.domain.model.Address

data class AddressValidationResult(
    val streetError: String? = null,
    val exteriorNumberError: String? = null,
    val interiorNumberError: String? = null,
    val neighborhoodError: String? = null,
    val cityError: String? = null
) {
    val isValid: Boolean
        get() = streetError == null &&
            exteriorNumberError == null &&
            interiorNumberError == null &&
            neighborhoodError == null &&
            cityError == null
}

data class RegistrationValidationResult(
    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val addressValidation: AddressValidationResult = AddressValidationResult()
) {
    val isValid: Boolean
        get() = firstNameError == null &&
            lastNameError == null &&
            phoneError == null &&
            passwordError == null &&
            confirmPasswordError == null &&
            addressValidation.isValid
}

data class ProfileValidationResult(
    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val phoneError: String? = null,
    val newPasswordError: String? = null,
    val confirmPasswordError: String? = null,
    val addressValidation: AddressValidationResult = AddressValidationResult()
) {
    val isValid: Boolean
        get() = firstNameError == null &&
            lastNameError == null &&
            phoneError == null &&
            newPasswordError == null &&
            confirmPasswordError == null &&
            addressValidation.isValid
}

object InputValidators {
    private val allowedNameCharsRegex = Regex("^[\\p{L} '\\-]+$")
    private val phoneRegex = Regex("^\\d{10}$")
    private val allowedPlaceRegex = Regex("^[\\p{L}\\p{N} .\\-'°ºª]+$")
    private val allowedNumberRegex = Regex("^[\\p{L}\\p{N}\\-/ ]+$")

    fun validateFirstName(raw: String): String? =
        validatePersonNamePart(raw, fieldLabel = "nombre", emptyMessage = "Ingresa tu nombre.")

    fun validateLastName(raw: String): String? =
        validatePersonNamePart(raw, fieldLabel = "apellido", emptyMessage = "Ingresa tus apellidos.")

    private fun validatePersonNamePart(
        raw: String,
        fieldLabel: String,
        emptyMessage: String
    ): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyMessage
        if (trimmed.any { it.isDigit() }) {
            return "El $fieldLabel no puede contener números."
        }
        if (!allowedNameCharsRegex.matches(trimmed)) {
            return "Usa solo letras, espacios, guion o apóstrofo."
        }
        val letterCount = trimmed.count { it.isLetter() }
        if (letterCount < 2) {
            return "Ingresa al menos 2 letras."
        }
        if (letterCount > 40) {
            return "Máximo 40 letras."
        }
        return null
    }

    fun validatePhone(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return "Ingresa tu teléfono celular."
        }
        if (!trimmed.all { it.isDigit() }) {
            return "El teléfono solo debe contener dígitos."
        }
        if (!phoneRegex.matches(trimmed)) {
            return "El teléfono debe tener exactamente 10 dígitos."
        }
        return null
    }

    fun validatePassword(raw: String): String? {
        if (raw.isEmpty()) {
            return "Ingresa una contraseña."
        }
        if (raw.length < 8) {
            return "La contraseña debe tener al menos 8 caracteres."
        }
        return null
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        if (confirmPassword.isEmpty()) {
            return "Confirma tu contraseña."
        }
        if (password != confirmPassword) {
            return "Las contraseñas no coinciden."
        }
        return null
    }

    fun validateStreet(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "Ingresa el nombre de la calle."
        if (trimmed.length < 2) return "La calle debe tener al menos 2 caracteres."
        if (trimmed.length > 100) return "La calle no puede superar 100 caracteres."
        if (!allowedPlaceRegex.matches(trimmed)) return "La calle contiene caracteres no permitidos."
        return null
    }

    fun validateExteriorNumber(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "Ingresa el número exterior."
        if (trimmed.length > 20) return "Máximo 20 caracteres."
        if (!allowedNumberRegex.matches(trimmed)) return "Usa letras, números, guion o diagonal."
        return null
    }

    fun validateInteriorNumber(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.length > 20) return "Máximo 20 caracteres."
        if (!allowedNumberRegex.matches(trimmed)) return "Usa letras, números, guion o diagonal."
        return null
    }

    fun validateNeighborhood(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "Ingresa la colonia."
        if (trimmed.length < 2) return "La colonia debe tener al menos 2 caracteres."
        if (trimmed.length > 80) return "La colonia no puede superar 80 caracteres."
        if (!allowedPlaceRegex.matches(trimmed)) return "La colonia contiene caracteres no permitidos."
        return null
    }

    fun validateCity(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "Ingresa la ciudad."
        if (trimmed.length < 2) return "La ciudad debe tener al menos 2 caracteres."
        if (trimmed.length > 80) return "La ciudad no puede superar 80 caracteres."
        if (!allowedPlaceRegex.matches(trimmed)) return "La ciudad contiene caracteres no permitidos."
        return null
    }

    fun validateAddress(address: Address): AddressValidationResult {
        return AddressValidationResult(
            streetError = validateStreet(address.street),
            exteriorNumberError = validateExteriorNumber(address.exteriorNumber),
            interiorNumberError = validateInteriorNumber(address.interiorNumber),
            neighborhoodError = validateNeighborhood(address.neighborhood),
            cityError = validateCity(address.city)
        )
    }

    fun validateRegistration(
        firstName: String,
        lastName: String,
        phone: String,
        password: String,
        confirmPassword: String,
        address: Address
    ): RegistrationValidationResult {
        return RegistrationValidationResult(
            firstNameError = validateFirstName(firstName),
            lastNameError = validateLastName(lastName),
            phoneError = validatePhone(phone),
            passwordError = validatePassword(password),
            confirmPasswordError = validateConfirmPassword(password, confirmPassword),
            addressValidation = validateAddress(address)
        )
    }

    fun validateProfileUpdate(
        firstName: String,
        lastName: String,
        phone: String,
        newPassword: String,
        confirmPassword: String,
        address: Address
    ): ProfileValidationResult {
        val wantsPasswordChange = newPassword.isNotEmpty() || confirmPassword.isNotEmpty()
        return ProfileValidationResult(
            firstNameError = validateFirstName(firstName),
            lastNameError = validateLastName(lastName),
            phoneError = validatePhone(phone),
            newPasswordError = if (wantsPasswordChange) validatePassword(newPassword) else null,
            confirmPasswordError = if (wantsPasswordChange) validateConfirmPassword(newPassword, confirmPassword) else null,
            addressValidation = validateAddress(address)
        )
    }
}

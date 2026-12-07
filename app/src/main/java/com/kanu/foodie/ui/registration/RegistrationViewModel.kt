package com.kanu.foodie.ui.registration

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kanu.foodie.data.local.entity.UserEntity
import com.kanu.foodie.data.repository.AuthRepository
import com.kanu.foodie.data.repository.AuthResult
import com.kanu.foodie.data.repository.FoodieRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class RegistrationFormState(
    val userId: String = "",
    val userIdError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val name: String = "",
    val nameError: String? = null,
    val address: String = "",
    val country: String = "Ethiopia",
    val countryError: String? = null,
    val zipCode: String = "",
    val zipCodeError: String? = null,
    val email: String = "",
    val emailError: String? = null,
    val sex: String = "Male", // Male / Female
    val sexError: String? = null,
    val isEnglishChecked: Boolean = true,
    val isNonEnglishChecked: Boolean = false,
    val languageError: String? = null,
    val about: String = "",
    val isSuccess: Boolean = false,
    val isSubmitting: Boolean = false,
    val generalError: String? = null
)

class RegistrationViewModel(
    private val repository: FoodieRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    var formState by mutableStateOf(RegistrationFormState())
        private set

    val countriesList = listOf(
        "United States",
        "Ethiopia",
        "Canada",
        "United Kingdom",
        "India",
        "Germany",
        "France",
        "Japan",
        "Australia",
        "Other"
    )

    fun onUserIdChanged(value: String) {
        formState = formState.copy(userId = value, userIdError = validateUserId(value))
    }

    fun onPasswordChanged(value: String) {
        formState = formState.copy(password = value, passwordError = validatePassword(value))
    }

    fun onNameChanged(value: String) {
        formState = formState.copy(name = value, nameError = validateName(value))
    }

    fun onAddressChanged(value: String) {
        formState = formState.copy(address = value)
    }

    fun onCountrySelected(value: String) {
        formState = formState.copy(country = value, countryError = null)
    }

    fun onZipCodeChanged(value: String) {
        formState = formState.copy(zipCode = value, zipCodeError = validateZipCode(value))
    }

    fun onEmailChanged(value: String) {
        formState = formState.copy(email = value, emailError = validateEmail(value))
    }

    fun onSexSelected(value: String) {
        formState = formState.copy(sex = value, sexError = null)
    }

    fun onEnglishCheckedChange(checked: Boolean) {
        val updated = formState.copy(isEnglishChecked = checked)
        formState = updated.copy(languageError = validateLanguage(updated.isEnglishChecked, updated.isNonEnglishChecked))
    }

    fun onNonEnglishCheckedChange(checked: Boolean) {
        val updated = formState.copy(isNonEnglishChecked = checked)
        formState = updated.copy(languageError = validateLanguage(updated.isEnglishChecked, updated.isNonEnglishChecked))
    }

    fun onAboutChanged(value: String) {
        formState = formState.copy(about = value)
    }

    private fun validateUserId(userId: String): String? {
        return when {
            userId.isBlank() -> "User ID is required"
            userId.length !in 5..12 -> "User ID must be 5 to 12 characters"
            else -> null
        }
    }

    private fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> "Password is required"
            password.length !in 7..12 -> "Password must be 7 to 12 characters"
            else -> null
        }
    }

    private fun validateName(name: String): String? {
        val regex = Regex("^[a-zA-Z ]+$")
        return when {
            name.isBlank() -> "Name is required"
            !regex.matches(name) -> "Name must contain alphabetic characters only"
            else -> null
        }
    }

    private fun validateZipCode(zipCode: String): String? {
        val regex = Regex("^[0-9]+$")
        return when {
            zipCode.isBlank() -> "ZIP Code is required"
            !regex.matches(zipCode) -> "ZIP Code must be numeric only"
            else -> null
        }
    }

    private fun validateEmail(email: String): String? {
        val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")
        return when {
            email.isBlank() -> "Email is required"
            !emailRegex.matches(email) -> "Enter a valid email address"
            else -> null
        }
    }

    private fun validateLanguage(english: Boolean, nonEnglish: Boolean): String? {
        return if (!english && !nonEnglish) {
            "Select at least one language"
        } else null
    }

    fun submitRegistration(onSuccess: () -> Unit) {
        val userIdErr = validateUserId(formState.userId)
        val passwordErr = if (authRepository.currentUserId == null) {
            validatePassword(formState.password)
        } else {
            null
        }
        val nameErr = validateName(formState.name)
        val zipErr = validateZipCode(formState.zipCode)
        val emailErr = validateEmail(formState.email)
        val langErr = validateLanguage(formState.isEnglishChecked, formState.isNonEnglishChecked)
        val countryErr = if (formState.country.isBlank()) "Select a valid country" else null

        if (userIdErr != null || passwordErr != null || nameErr != null ||
            zipErr != null || emailErr != null || langErr != null || countryErr != null
        ) {
            formState = formState.copy(
                userIdError = userIdErr,
                passwordError = passwordErr,
                nameError = nameErr,
                zipCodeError = zipErr,
                emailError = emailErr,
                languageError = langErr,
                countryError = countryErr,
                generalError = "Please fix all validation errors before proceeding."
            )
            return
        }
        if (formState.isSubmitting) return

        val submittedForm = formState
        val languages = buildList {
            if (submittedForm.isEnglishChecked) add("English")
            if (submittedForm.isNonEnglishChecked) add("Non-English")
        }
        formState = formState.copy(isSubmitting = true, generalError = null)

        viewModelScope.launch {
            try {
                // Profile editing reuses the current Firebase identity; new users create one first.
                val uid = authRepository.currentUserId ?: when (
                    val result = authRepository.createAccount(
                        submittedForm.email,
                        submittedForm.password
                    )
                ) {
                    is AuthResult.Success -> result.uid
                    is AuthResult.Failure -> {
                        formState = formState.copy(
                            isSubmitting = false,
                            generalError = result.message
                        )
                        return@launch
                    }
                }

                val existingProfile = repository.getUserByAuthUid(uid)
                repository.saveUser(
                    UserEntity(
                        id = existingProfile?.id ?: 0,
                        userId = submittedForm.userId,
                        authUid = uid,
                        name = submittedForm.name,
                        address = submittedForm.address.ifBlank {
                            "8000 S Kirkland Ave, Chicago IL"
                        },
                        country = submittedForm.country,
                        zipCode = submittedForm.zipCode,
                        email = submittedForm.email,
                        sex = submittedForm.sex,
                        languages = languages.joinToString(", "),
                        about = submittedForm.about
                    )
                )
                formState = formState.copy(
                    password = "",
                    isSubmitting = false,
                    isSuccess = true,
                    generalError = null
                )
                onSuccess()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                formState = formState.copy(
                    isSubmitting = false,
                    generalError = "We couldn't save your account profile. Please try again."
                )
            }
        }
    }
}

class RegistrationViewModelFactory(
    private val repository: FoodieRepository,
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegistrationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegistrationViewModel(repository, authRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

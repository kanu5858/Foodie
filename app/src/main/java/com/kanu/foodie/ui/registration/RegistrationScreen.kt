package com.kanu.foodie.ui.registration

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanu.foodie.ui.theme.FoodiePrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    viewModel: RegistrationViewModel,
    onNavigateToDashboard: () -> Unit
) {
    val state = viewModel.formState
    var passwordVisible by remember { mutableStateOf(false) }
    var countryExpanded by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header Section matching design reference
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(FoodiePrimary)
                .padding(top = 36.dp, bottom = 24.dp, start = 24.dp, end = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(60.dp),
                    shadowElevation = 6.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Fastfood,
                            contentDescription = "Foodie Logo",
                            tint = FoodiePrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "foodie",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Create Your Account & Start Ordering",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        // Form Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .offset(y = (-12).dp),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Registration Details",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                AnimatedVisibility(visible = state.generalError != null) {
                    state.generalError?.let { err ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // User ID
                CustomTextField(
                    value = state.userId,
                    onValueChange = { viewModel.onUserIdChanged(it) },
                    label = "User ID *",
                    placeholder = "5-12 characters",
                    leadingIcon = Icons.Default.Person,
                    error = state.userIdError
                )

                // Password
                OutlinedTextField(
                    value = state.password,
                    onValueChange = { viewModel.onPasswordChanged(it) },
                    label = { Text("Password *") },
                    placeholder = { Text("7-12 characters") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    isError = state.passwordError != null,
                    supportingText = state.passwordError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FoodiePrimary,
                        focusedLabelColor = FoodiePrimary
                    )
                )

                // Name
                CustomTextField(
                    value = state.name,
                    onValueChange = { viewModel.onNameChanged(it) },
                    label = "Full Name *",
                    placeholder = "Alphabetic characters only",
                    leadingIcon = Icons.Default.Badge,
                    error = state.nameError
                )

                // Address (Optional)
                CustomTextField(
                    value = state.address,
                    onValueChange = { viewModel.onAddressChanged(it) },
                    label = "Delivery Address (Optional)",
                    placeholder = "e.g. 8000 S Kirkland Ave, Chicago IL",
                    leadingIcon = Icons.Default.LocationOn,
                    error = null
                )

                // Country Dropdown
                ExposedDropdownMenuBox(
                    expanded = countryExpanded,
                    onExpandedChange = { countryExpanded = !countryExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = state.country,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Country *") },
                        leadingIcon = { Icon(Icons.Default.Public, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countryExpanded) },
                        isError = state.countryError != null,
                        supportingText = state.countryError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FoodiePrimary,
                            focusedLabelColor = FoodiePrimary
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = countryExpanded,
                        onDismissRequest = { countryExpanded = false }
                    ) {
                        viewModel.countriesList.forEach { country ->
                            DropdownMenuItem(
                                text = { Text(country) },
                                onClick = {
                                    viewModel.onCountrySelected(country)
                                    countryExpanded = false
                                }
                            )
                        }
                    }
                }

                // ZIP Code
                CustomTextField(
                    value = state.zipCode,
                    onValueChange = { viewModel.onZipCodeChanged(it) },
                    label = "ZIP Code *",
                    placeholder = "Numeric only (e.g. 60652)",
                    leadingIcon = Icons.Default.Pin,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    error = state.zipCodeError
                )

                // Email
                CustomTextField(
                    value = state.email,
                    onValueChange = { viewModel.onEmailChanged(it) },
                    label = "Email Address *",
                    placeholder = "name@domain.com",
                    leadingIcon = Icons.Default.Email,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    error = state.emailError
                )

                // Sex Radio Buttons
                Column {
                    Text(
                        text = "Sex *",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { viewModel.onSexSelected("Male") }
                        ) {
                            RadioButton(
                                selected = state.sex == "Male",
                                onClick = { viewModel.onSexSelected("Male") },
                                colors = RadioButtonDefaults.colors(selectedColor = FoodiePrimary)
                            )
                            Text(text = "Male", modifier = Modifier.padding(start = 4.dp))
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { viewModel.onSexSelected("Female") }
                        ) {
                            RadioButton(
                                selected = state.sex == "Female",
                                onClick = { viewModel.onSexSelected("Female") },
                                colors = RadioButtonDefaults.colors(selectedColor = FoodiePrimary)
                            )
                            Text(text = "Female", modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }

                // Language Checkboxes
                Column {
                    Text(
                        text = "Preferred Language * (Select at least one)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (state.languageError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                viewModel.onEnglishCheckedChange(!state.isEnglishChecked)
                            }
                        ) {
                            Checkbox(
                                checked = state.isEnglishChecked,
                                onCheckedChange = { viewModel.onEnglishCheckedChange(it) },
                                colors = CheckboxDefaults.colors(checkedColor = FoodiePrimary)
                            )
                            Text(text = "English", modifier = Modifier.padding(start = 4.dp))
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                viewModel.onNonEnglishCheckedChange(!state.isNonEnglishChecked)
                            }
                        ) {
                            Checkbox(
                                checked = state.isNonEnglishChecked,
                                onCheckedChange = { viewModel.onNonEnglishCheckedChange(it) },
                                colors = CheckboxDefaults.colors(checkedColor = FoodiePrimary)
                            )
                            Text(text = "Non-English", modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                    state.languageError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                        )
                    }
                }

                // About (Optional)
                OutlinedTextField(
                    value = state.about,
                    onValueChange = { viewModel.onAboutChanged(it) },
                    label = { Text("About Yourself (Optional)") },
                    placeholder = { Text("Food preferences, bio, or special dietary notes...") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Notes, contentDescription = null) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FoodiePrimary,
                        focusedLabelColor = FoodiePrimary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Submit Button
                Button(
                    onClick = {
                        viewModel.submitRegistration(onSuccess = onNavigateToDashboard)
                    },
                    enabled = !state.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FoodiePrimary)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (state.isSubmitting) "Creating account..." else "Register & Start Foodie",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    error: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(leadingIcon, contentDescription = null) },
        isError = error != null,
        supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = FoodiePrimary,
            focusedLabelColor = FoodiePrimary
        )
    )
}

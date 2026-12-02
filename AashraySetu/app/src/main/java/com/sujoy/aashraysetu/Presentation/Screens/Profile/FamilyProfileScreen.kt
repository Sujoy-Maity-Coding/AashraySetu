package com.sujoy.aashraysetu.Presentation.Screens.Profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.FamilyUser
import com.sujoy.aashraysetu.Presentation.ViewModel.AuthViewModel
import com.sujoy.aashraysetu.ui.components.AppCard
import com.sujoy.aashraysetu.ui.components.AppChip
import com.sujoy.aashraysetu.ui.components.AppTextField
import com.sujoy.aashraysetu.ui.components.HeroHeader
import com.sujoy.aashraysetu.ui.components.PrimaryButton

@Composable
fun FamilyProfileScreen(
    viewModel: AuthViewModel,
    onProfileSaved: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf("en") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val saveState by viewModel.saveProfileState.collectAsStateWithLifecycle()

    val languages = listOf(
        "English" to "en",
        "বাংলা" to "bn",
        "हिंदी" to "hi"
    )

    LaunchedEffect(saveState) {
        when (val state = saveState) {
            is ResultState.Success -> {
                viewModel.resetSaveProfileState()
                onProfileSaved()
            }

            is ResultState.Error -> errorMessage = state.message

            else -> Unit
        }
    }

    val isSaving = saveState is ResultState.Loading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        HeroHeader(
            title = "Complete your profile",
            subtitle = "Tell us a little about yourself."
        ) {
            androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 28.dp))
        }

        AppCard(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .offset(y = (-28).dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AppTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMessage = null
                },
                label = "Full name",
                enabled = !isSaving,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words
                )
            )

            Text(
                text = "Preferred language",
                style = MaterialTheme.typography.labelLarge
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                languages.forEach { (label, code) ->
                    AppChip(
                        label = label,
                        selected = language == code,
                        onClick = { language = code },
                        enabled = !isSaving
                    )
                }
            }

            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            PrimaryButton(
                text = "Save profile",
                loading = isSaving,
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Please enter your full name."
                    } else {
                        errorMessage = null
                        viewModel.saveFamilyProfile(
                            FamilyUser(
                                name = name.trim(),
                                preferredLanguage = language
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
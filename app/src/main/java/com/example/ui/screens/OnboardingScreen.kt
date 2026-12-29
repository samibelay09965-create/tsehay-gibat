package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialName: String,
    initialEmail: String,
    isSaving: Boolean,
    onComplete: (
        fullName: String,
        phone: String,
        educationLevel: String,
        grade: Int,
        gender: String,
        age: Int?,
        preferredLanguage: String,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    var fullName by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("13") }
    var educationLevel by remember { mutableStateOf("primary") }
    var grade by remember { mutableIntStateOf(7) }
    var gender by remember { mutableStateOf("male") }
    var language by remember { mutableStateOf("am") }
    val isAmharic = language == "am"

    val gradeOptions = if (educationLevel == "primary") (1..8).toList() else (9..12).toList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = if (isAmharic) "ምዝገባ / Sign Up" else "Complete Registration",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = if (isAmharic) "የክፍል ደረጃዎን መርጠው የመጽሐፍትዎን ስብስብ ያግኙ"
                            else "Choose your grade to unlock your textbooks",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            // Language selector
            Text(
                text = "ቋንቋ / Language",
                style = MaterialTheme.typography.titleSmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = language == "am",
                    onClick = { language = "am" },
                    label = { Text("አማርኛ") },
                    modifier = Modifier.testTag("lang_am_chip")
                )
                FilterChip(
                    selected = language == "en",
                    onClick = { language = "en" },
                    label = { Text("English") },
                    modifier = Modifier.testTag("lang_en_chip")
                )
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text(if (isAmharic) "ሙሉ ስም" else "Full Name") },
                leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )

            OutlinedTextField(
                value = initialEmail,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text(if (isAmharic) "ኢሜል (Google)" else "Email (Google)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(if (isAmharic) "ስልክ ቁጥር" else "Phone") },
                    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.7f)
                        .testTag("onboarding_phone_input")
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { if (it.length <= 2) ageText = it.filter(Char::isDigit) },
                    label = { Text(if (isAmharic) "ዕድሜ" else "Age") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("onboarding_age_input")
                )
            }

            Text(
                text = if (isAmharic) "የትምህርት ደረጃ" else "Education Level",
                style = MaterialTheme.typography.titleSmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = educationLevel == "primary",
                    onClick = {
                        educationLevel = "primary"
                        if (grade > 8) grade = 7
                    },
                    label = { Text(if (isAmharic) "አንደኛ ደረጃ (1–8)" else "Primary (1–8)") },
                    modifier = Modifier.testTag("level_primary_chip")
                )
                FilterChip(
                    selected = educationLevel == "secondary",
                    onClick = {
                        educationLevel = "secondary"
                        if (grade < 9) grade = 9
                    },
                    label = { Text(if (isAmharic) "ሁለተኛ ደረጃ (9–12)" else "Secondary (9–12)") },
                    modifier = Modifier.testTag("level_secondary_chip")
                )
            }

            Text(
                text = if (isAmharic) "ክፍል ይምረጡ (Grade)" else "Select Grade",
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                gradeOptions.forEach { g ->
                    FilterChip(
                        selected = grade == g,
                        onClick = { grade = g },
                        label = { Text(if (isAmharic) "${g}ኛ ክፍል" else "Grade $g") },
                        modifier = Modifier.testTag("grade_chip_$g")
                    )
                }
            }

            Text(
                text = if (isAmharic) "ፆታ (ለጥናት ማንቂያ አጠራር)" else "Gender (for study reminder phrasing)",
                style = MaterialTheme.typography.titleSmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = gender == "male",
                    onClick = { gender = "male" },
                    label = { Text(if (isAmharic) "ወንድ (Male)" else "Male") },
                    modifier = Modifier.testTag("gender_male_chip")
                )
                FilterChip(
                    selected = gender == "female",
                    onClick = { gender = "female" },
                    label = { Text(if (isAmharic) "ሴት (Female)" else "Female") },
                    modifier = Modifier.testTag("gender_female_chip")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val safeName = fullName.trim().ifBlank { initialName.ifBlank { "Student" } }
                    val parsedAge = ageText.toIntOrNull()?.coerceIn(5, 99)
                    onComplete(safeName, phone.trim(), educationLevel, grade, gender, parsedAge, language)
                },
                enabled = !isSaving && fullName.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("complete_registration_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAmharic) "ምዝገባ ጨርስ እና ግባ" else "Finish & Enter School App",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

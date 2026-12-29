package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.ActivityLog
import com.example.data.DataState
import com.example.data.UserProfile
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.SunsetAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    isAdmin: Boolean,
    activitiesState: DataState<List<ActivityLog>>,
    isSaving: Boolean,
    onSaveProfile: (
        fullName: String,
        phone: String,
        educationLevel: String,
        grade: Int,
        gender: String,
        age: Int?,
        preferredLanguage: String,
    ) -> Unit,
    onToggleTwoFactor: (Boolean) -> Unit,
    onOpenAdminConsole: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isAmharic = profile.preferredLanguage != "en"
    var isEditing by remember { mutableStateOf(false) }

    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var ageText by remember(profile.age) { mutableStateOf(profile.age?.toString().orEmpty()) }
    var educationLevel by remember(profile.educationLevel) { mutableStateOf(profile.educationLevel) }
    var grade by remember(profile.grade) { mutableIntStateOf(profile.grade) }
    var gender by remember(profile.gender) { mutableStateOf(profile.gender) }
    var language by remember(profile.preferredLanguage) { mutableStateOf(profile.preferredLanguage) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName.ifBlank { "Student" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = profile.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = if (isAmharic) "${profile.grade}ኛ ክፍል" else "Grade ${profile.grade}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            if (isAdmin) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = SunsetAmber
                                ) {
                                    Text(
                                        text = "ADMIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Admin Console Entry (Only visible for Admin users)
        if (isAdmin) {
            item {
                Button(
                    onClick = onOpenAdminConsole,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetAmber),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_admin_console_button")
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAmharic) "የአድሚን መቆጣጠሪያ ገፅ (Admin Panel)" else "Open Admin Control Panel",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // 2FA Security Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (profile.twoFactorEnabled) SuccessGreenContainer else MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Security,
                                contentDescription = null,
                                tint = if (profile.twoFactorEnabled) SuccessGreen else SunsetAmber
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAmharic) "ሁለት ደረጃ ማረጋገጫ (2FA)" else "Two-Step Verification (2FA)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (profile.twoFactorEnabled) {
                                if (isAmharic) "በርቷል — መለያዎ ተጨማሪ ጥበቃ አለው" else "Enabled — extra security active"
                            } else {
                                if (isAmharic) "ጠፍቷል — ለተሻለ ደህንነት ያብሩት" else "Off — enable for stronger security"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.twoFactorEnabled,
                        onCheckedChange = onToggleTwoFactor,
                        modifier = Modifier.testTag("two_factor_switch")
                    )
                }
            }
        }

        // Editable Profile Details
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAmharic) "የግል መረጃ" else "Personal Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = { isEditing = !isEditing },
                            modifier = Modifier.testTag("edit_profile_toggle")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isEditing) (if (isAmharic) "ሰርዝ" else "Cancel") else (if (isAmharic) "አስተካክል" else "Edit"))
                        }
                    }

                    if (!isEditing) {
                        InfoRow(if (isAmharic) "ስልክ" else "Phone", profile.phone.ifBlank { "—" })
                        InfoRow(if (isAmharic) "ዕድሜ" else "Age", profile.age?.toString() ?: "—")
                        InfoRow(
                            if (isAmharic) "ደረጃ" else "Level",
                            if (profile.educationLevel == "primary") (if (isAmharic) "አንደኛ ደረጃ" else "Primary") else (if (isAmharic) "ሁለተኛ ደረጃ" else "Secondary")
                        )
                        InfoRow(
                            if (isAmharic) "ፆታ" else "Gender",
                            if (profile.gender == "female") (if (isAmharic) "ሴት" else "Female") else (if (isAmharic) "ወንድ" else "Male")
                        )
                        InfoRow(if (isAmharic) "ቋንቋ" else "Language", if (isAmharic) "አማርኛ" else "English")
                    } else {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text(if (isAmharic) "ሙሉ ስም" else "Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text(if (isAmharic) "ስልክ" else "Phone") },
                                singleLine = true,
                                modifier = Modifier.weight(1.6f)
                            )
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { if (it.length <= 2) ageText = it.filter(Char::isDigit) },
                                label = { Text(if (isAmharic) "ዕድሜ" else "Age") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = educationLevel == "primary",
                                onClick = { educationLevel = "primary"; if (grade > 8) grade = 7 },
                                label = { Text(if (isAmharic) "አንደኛ ደረጃ" else "Primary") }
                            )
                            FilterChip(
                                selected = educationLevel == "secondary",
                                onClick = { educationLevel = "secondary"; if (grade < 9) grade = 9 },
                                label = { Text(if (isAmharic) "ሁለተኛ ደረጃ" else "Secondary") }
                            )
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val grades = if (educationLevel == "primary") (1..8) else (9..12)
                            grades.forEach { g ->
                                FilterChip(
                                    selected = grade == g,
                                    onClick = { grade = g },
                                    label = { Text("$g") }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = gender == "male", onClick = { gender = "male" }, label = { Text(if (isAmharic) "ወንድ" else "Male") })
                            FilterChip(selected = gender == "female", onClick = { gender = "female" }, label = { Text(if (isAmharic) "ሴት" else "Female") })
                            FilterChip(selected = language == "am", onClick = { language = "am" }, label = { Text("አማርኛ") })
                            FilterChip(selected = language == "en", onClick = { language = "en" }, label = { Text("EN") })
                        }
                        Button(
                            onClick = {
                                onSaveProfile(
                                    fullName.trim().ifBlank { profile.fullName },
                                    phone.trim(),
                                    educationLevel,
                                    grade,
                                    gender,
                                    ageText.toIntOrNull()?.coerceIn(5, 99),
                                    language,
                                )
                                isEditing = false
                            },
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth().testTag("save_profile_button")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAmharic) "ለውጦችን አስቀምጥ" else "Save Changes")
                        }
                    }
                }
            }
        }

        // Activity History
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isAmharic) "የቅርብ ጊዜ እንቅስቃሴዎች" else "Recent Activity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        when (activitiesState) {
            is DataState.Loading -> {
                item {
                    Text(
                        text = if (isAmharic) "በመጫን ላይ..." else "Loading activities...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is DataState.Error -> {
                item {
                    Text(
                        text = activitiesState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            is DataState.Success -> {
                if (activitiesState.data.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isAmharic) "መጽሐፍ ሲያወርዱ፣ ጥናት ሲያቅዱ ወይም AI ሲጠይቁ እዚህ ይታያል።"
                                else "Your downloaded books, alarms, AI questions, and reports will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(activitiesState.data, key = { it.id }) { act ->
                        val icon = when (act.category) {
                            "book" -> Icons.AutoMirrored.Filled.MenuBook
                            "study" -> Icons.Filled.Schedule
                            "ai" -> Icons.Filled.AutoAwesome
                            "report" -> Icons.Filled.Report
                            "chat" -> Icons.Filled.Forum
                            else -> Icons.Filled.Security
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(act.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    if (act.detail.isNotBlank()) {
                                        Text(act.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sign Out
        item {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isAmharic) "ውጣ (Sign Out)" else "Sign Out",
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

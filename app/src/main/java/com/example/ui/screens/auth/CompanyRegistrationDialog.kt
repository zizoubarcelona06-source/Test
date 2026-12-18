package com.example.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.cloudStringsFor
import com.example.core.sector.IndustrySector
import com.example.core.sector.SectorCatalog
import com.example.data.local.entity.CustomSectorEntity
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.viewmodel.AuthUiState

@Composable
fun CompanyRegistrationDialog(
    uiState: AuthUiState,
    customSectors: List<CustomSectorEntity>,
    currentLanguage: AppLanguage,
    onRegisterCompanyWithAdmin: (
        companyName: String,
        sectorCode: String,
        currencySymbol: String,
        adminFullName: String,
        adminPhone: String,
        adminPassword: String,
        recoveryHint: String,
        customSectorTitle: String,
        customSectorTagline: String
    ) -> Unit,
    onClearError: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val cs = remember(currentLanguage) { cloudStringsFor(currentLanguage) }

    var companyName by rememberSaveable { mutableStateOf("") }
    var selectedSectorCode by rememberSaveable { mutableStateOf(IndustrySector.BTP.code) }
    var useCustomSector by rememberSaveable { mutableStateOf(false) }
    var customSectorTitle by rememberSaveable { mutableStateOf("") }
    var customSectorTagline by rememberSaveable { mutableStateOf("") }
    var selectedCurrency by rememberSaveable { mutableStateOf("د.ج") }
    var adminFullName by rememberSaveable { mutableStateOf("") }
    var adminPhone by rememberSaveable { mutableStateOf("") }
    var adminPassword by rememberSaveable { mutableStateOf("") }
    var recoveryHint by rememberSaveable { mutableStateOf("") }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    val sectorCodes = remember(customSectors) {
        IndustrySector.entries.map { it.code } + customSectors.map { it.code }
    }
    val sectorDisplayName: (String) -> String = { code ->
        val builtIn = IndustrySector.fromCode(code)
        if (builtIn != null) {
            SectorCatalog.sectorName(builtIn, currentLanguage)
        } else {
            customSectors.firstOrNull { it.code == code }?.displayName ?: code
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = NavyContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddBusiness,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cs.newCompanyRegisterBtn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "إنشاء مساحة شركة مستقلة + حساب المدير العام",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    TextButton(onClick = onDismiss) {
                        Text(strings.close)
                    }
                }

                BtpInputField(
                    value = companyName,
                    onValueChange = {
                        companyName = it
                        localValidationError = null
                        if (uiState.errorMessage != null) onClearError()
                    },
                    label = strings.companyNameLabel
                )

                BtpDropdownField(
                    label = cs.sectorSelectLabel,
                    selectedValue = selectedSectorCode,
                    options = sectorCodes,
                    optionLabel = sectorDisplayName,
                    onOptionSelected = { selectedSectorCode = it }
                )

                OutlinedButton(
                    onClick = { useCustomSector = !useCustomSector },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(cs.customSectorBtn, fontWeight = FontWeight.Bold)
                }

                if (useCustomSector) {
                    BtpInputField(
                        value = customSectorTitle,
                        onValueChange = { customSectorTitle = it },
                        label = cs.customSectorNameLabel
                    )
                    BtpInputField(
                        value = customSectorTagline,
                        onValueChange = { customSectorTagline = it },
                        label = cs.customSectorTaglineLabel
                    )
                }

                BtpDropdownField(
                    label = strings.defaultCurrencyLabel,
                    selectedValue = selectedCurrency,
                    options = listOf("د.ج", "د.م", "د.ت", "ر.س", "د.إ", "€", "$"),
                    onOptionSelected = { selectedCurrency = it }
                )

                HorizontalDivider()

                Text(
                    text = "بيانات حساب مدير الشركة",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )

                BtpInputField(
                    value = adminFullName,
                    onValueChange = {
                        adminFullName = it
                        localValidationError = null
                    },
                    label = strings.fullNameLabel
                )

                BtpInputField(
                    value = adminPhone,
                    onValueChange = {
                        adminPhone = it
                        localValidationError = null
                    },
                    label = strings.phoneLabel,
                    keyboardType = KeyboardType.Phone
                )

                BtpInputField(
                    value = adminPassword,
                    onValueChange = {
                        adminPassword = it
                        localValidationError = null
                    },
                    label = strings.passwordMin4Label
                )

                BtpInputField(
                    value = recoveryHint,
                    onValueChange = { recoveryHint = it },
                    label = "رمز/كلمة استرجاع كلمة المرور (اختياري)"
                )

                val displayError = localValidationError ?: uiState.errorMessage?.let { strings.authErrorText(it) }
                AnimatedVisibility(visible = displayError != null) {
                    Surface(
                        color = StatusDangerBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = StatusDanger)
                            Text(
                                text = displayError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusDanger,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        val digits = adminPhone.trim().replace(" ", "").replace("-", "").removePrefix("+")
                        when {
                            companyName.isBlank() -> localValidationError = "يرجى إدخال اسم الشركة"
                            adminFullName.isBlank() -> localValidationError = "يرجى إدخال اسم المدير"
                            digits.length < 8 -> localValidationError = "يرجى إدخال رقم هاتف صحيح (8 أرقام على الأقل)"
                            adminPassword.length < 4 -> localValidationError = "كلمة المرور يجب أن لا تقل عن 4 أحرف"
                            else -> {
                                onRegisterCompanyWithAdmin(
                                    companyName.trim(),
                                    selectedSectorCode,
                                    selectedCurrency,
                                    adminFullName.trim(),
                                    adminPhone.trim(),
                                    adminPassword,
                                    recoveryHint.trim(),
                                    if (useCustomSector) customSectorTitle.trim() else "",
                                    if (useCustomSector) customSectorTagline.trim() else ""
                                )
                            }
                        }
                    },
                    enabled = !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberSecondary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("company_registration_submit_btn")
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.AddBusiness, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إنشاء الشركة والدخول", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

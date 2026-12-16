package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.cloudStringsFor
import com.example.core.sector.CustomSectorSpec
import com.example.core.sector.IndustrySector
import com.example.core.sector.SectorCatalog
import com.example.data.local.entity.CompanyWorkspaceEntity
import com.example.data.local.entity.CustomSectorEntity
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField
import com.example.ui.components.BtpSegmentedTabs
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg

@Composable
fun CompanySwitcherDialog(
    workspaces: List<CompanyWorkspaceEntity>,
    activeCompanyId: String,
    customSectors: List<CustomSectorEntity>,
    currentLanguage: AppLanguage,
    isCloudSignedIn: Boolean,
    onSwitchCompany: (CompanyWorkspaceEntity) -> Unit,
    onRegisterCompany: (
        companyName: String,
        sectorCode: String,
        currency: String,
        customSectorTitle: String,
        customSectorTagline: String
    ) -> Unit,
    onOpenCloudWorkspace: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val cs = remember(currentLanguage) { cloudStringsFor(currentLanguage) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var newCompanyName by remember { mutableStateOf("") }
    var selectedSectorCode by remember { mutableStateOf(IndustrySector.ELECTRICITY.code) }
    var useCustomSector by remember { mutableStateOf(false) }
    var customSectorTitle by remember { mutableStateOf("") }
    var customSectorTagline by remember { mutableStateOf("") }
    var selectedCurrency by remember { mutableStateOf("د.ج") }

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

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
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
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Text(
                            text = cs.companySwitcherTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text(strings.close)
                    }
                }

                BtpSegmentedTabs(
                    tabs = listOf(cs.switchCompanyBtn, cs.newCompanyRegisterBtn),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )

                if (selectedTab == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        workspaces.forEach { ws ->
                            val isActive = ws.id == activeCompanyId
                            val customSpec = customSectors.firstOrNull { it.code == ws.sectorCode }?.let {
                                CustomSectorSpec(
                                    code = it.code,
                                    displayName = it.displayName,
                                    tagline = it.tagline,
                                    baseTemplateCode = it.baseTemplateCode
                                )
                            }
                            val profile = SectorCatalog.resolve(ws.sectorCode, currentLanguage, customSpec)
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isActive) NavyContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                ),
                                border = BorderStroke(
                                    width = if (isActive) 1.5.dp else 1.dp,
                                    color = if (isActive) AmberSecondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        onSwitchCompany(ws)
                                        onDismiss()
                                    }
                                    .testTag("switch_company_${ws.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = profile.primaryColor.copy(alpha = 0.14f),
                                        modifier = Modifier.size(46.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = profile.emblemRes),
                                            contentDescription = profile.displayName,
                                            modifier = Modifier.padding(6.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = ws.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (isActive) {
                                                Surface(
                                                    color = StatusSuccessBg,
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        text = cs.activeCompanyTag,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = StatusSuccess,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${profile.displayName} • ${ws.currencySymbol}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (ws.isCloudLinked) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                                contentDescription = null,
                                                tint = if (ws.isCloudLinked) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = if (ws.isCloudLinked) cs.cloudConnectedBadge else cs.localOnlyBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (ws.isCloudLinked) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (isActive) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = cs.activeCompanyTag,
                                            tint = AmberSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isCloudSignedIn) {
                        HorizontalDivider()
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenCloudWorkspace()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.GroupAdd, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(cs.joinCompanyTab, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    BtpInputField(
                        value = newCompanyName,
                        onValueChange = { newCompanyName = it },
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

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (newCompanyName.isNotBlank()) {
                                onRegisterCompany(
                                    newCompanyName.trim(),
                                    selectedSectorCode,
                                    selectedCurrency,
                                    if (useCustomSector) customSectorTitle.trim() else "",
                                    if (useCustomSector) customSectorTagline.trim() else ""
                                )
                                onDismiss()
                            }
                        },
                        enabled = newCompanyName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberSecondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("confirm_register_company_btn")
                    ) {
                        Icon(Icons.Default.AddBusiness, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(cs.newCompanyRegisterBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

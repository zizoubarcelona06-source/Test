package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.ui.components.BtpVerticalBrandLockup
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.VeltronGold
import com.example.ui.theme.VeltronGoldBright
import com.example.ui.theme.VeltronNavyDeep

private data class WelcomeSectorTile(
    val code: String,
    val label: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color
)

@Composable
fun WelcomeScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenLogin: () -> Unit,
    onOpenCompanyRegistration: () -> Unit
) {
    val strings = LocalAppStrings.current
    var showLanguageDialog by remember { mutableStateOf(false) }

    val loginLabel = when (currentLanguage) {
        AppLanguage.FR -> "Connexion"
        AppLanguage.EN -> "Sign In"
        else -> "تسجيل الدخول"
    }
    val registerCompanyLabel = when (currentLanguage) {
        AppLanguage.FR -> "Inscription entreprise"
        AppLanguage.EN -> "Register Company"
        else -> "تسجيل الشركة"
    }
    val footerTagline = when (currentLanguage) {
        AppLanguage.FR -> "Gestion plus intelligente ... pour un meilleur avenir"
        AppLanguage.EN -> "Smarter Management ... For a Better Future"
        else -> "إدارة أذكى ... لمستقبل أفضل"
    }

    val sectorTiles = remember(currentLanguage) {
        listOf(
            WelcomeSectorTile(
                code = "BTP",
                label = "BTP",
                icon = Icons.Default.Construction,
                startColor = Color(0xFFF59E0B),
                endColor = Color(0xFFD97706)
            ),
            WelcomeSectorTile(
                code = "ELECTRICITY",
                label = "Electric",
                icon = Icons.Default.Bolt,
                startColor = Color(0xFF3B82F6),
                endColor = Color(0xFF1D4ED8)
            ),
            WelcomeSectorTile(
                code = "MAINTENANCE",
                label = "Mechanic",
                icon = Icons.Default.Build,
                startColor = Color(0xFF22C55E),
                endColor = Color(0xFF15803D)
            ),
            WelcomeSectorTile(
                code = "TRANSPORT",
                label = "Transport",
                icon = Icons.Default.LocalShipping,
                startColor = Color(0xFFA855F7),
                endColor = Color(0xFF6D28D9)
            ),
            WelcomeSectorTile(
                code = "WATER",
                label = "Energy",
                icon = Icons.Default.Eco,
                startColor = Color(0xFF10B981),
                endColor = Color(0xFF047857)
            )
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VeltronNavyDeep)
    ) {
        val isWideTablet = maxWidth >= 720.dp

        // Full-bleed Multi-Business Hero Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_veltron_welcome_hero_1797598804457),
            contentDescription = "VELTRON MANAGER",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric Deep Navy Gradient + Curved Bottom Swoosh Wave
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to VeltronNavyDeep.copy(alpha = 0.70f),
                        0.28f to NavyPrimary.copy(alpha = 0.45f),
                        0.55f to VeltronNavyDeep.copy(alpha = 0.80f),
                        0.76f to Color(0xFF04142E).copy(alpha = 0.96f),
                        1.0f to Color(0xFF030E22)
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Curved Gold/Orange Ribbon Above the Bottom Navy Action Panel
            val goldWave = Path().apply {
                moveTo(0f, h * 0.655f)
                quadraticBezierTo(w * 0.45f, h * 0.61f, w, h * 0.648f)
                lineTo(w, h * 0.685f)
                quadraticBezierTo(w * 0.45f, h * 0.645f, 0f, h * 0.685f)
                close()
            }
            drawPath(
                goldWave,
                brush = Brush.horizontalGradient(listOf(VeltronGoldBright, AmberSecondary, VeltronGold))
            )

            val navyPanelWave = Path().apply {
                moveTo(0f, h * 0.675f)
                quadraticBezierTo(w * 0.48f, h * 0.635f, w, h * 0.672f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                navyPanelWave,
                brush = Brush.verticalGradient(listOf(Color(0xFF061E49), Color(0xFF041432)))
            )

            // Bottom corner gold swoosh accent
            val cornerGold = Path().apply {
                moveTo(0f, h * 0.925f)
                quadraticBezierTo(w * 0.25f, h * 0.985f, w * 0.45f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(cornerGold, color = VeltronGold.copy(alpha = 0.92f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isWideTablet) 40.dp else 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Utility Row (Language Pill + Offline-First Security Badge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = VeltronNavyDeep.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, VeltronGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.OfflineBolt,
                            contentDescription = null,
                            tint = AmberBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.offlineBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.36f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { showLanguageDialog = true }
                        .testTag("welcome_language_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = strings.chooseLanguage,
                            tint = AmberBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentLanguage.nativeName,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Brand Lockup: Geometric V + VELTRON MANAGER + One Platform • Multi-Business
            BtpVerticalBrandLockup(
                subtitle = "One Platform • Multi-Business",
                onDarkBackground = true,
                emblemSize = if (isWideTablet) 118.dp else 96.dp
            )

            Spacer(modifier = Modifier.height(22.dp))

            // 5 Multi-Business Activity Icons Row (BTP • Electric • Mechanic • Transport • Energy)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                sectorTiles.forEach { tile ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(15.dp),
                            border = BorderStroke(1.25.dp, Color.White.copy(alpha = 0.42f)),
                            shadowElevation = 6.dp,
                            modifier = Modifier.size(if (isWideTablet) 64.dp else 54.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(tile.startColor, tile.endColor))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = tile.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(if (isWideTablet) 32.dp else 28.dp)
                                )
                            }
                        }
                        Text(
                            text = tile.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom Action CTAs (Login + Register Company ONLY — no management modules pre-login)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Primary Blue Gradient Pill CTA: Connexion / تسجيل الدخول
                Button(
                    onClick = onOpenLogin,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0E47A1), Color(0xFF2563EB), Color(0xFF1D4ED8))
                            )
                        )
                        .testTag("welcome_login_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = loginLabel,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(22.dp)
                                    .background(Color.White.copy(alpha = 0.45f))
                            )
                        }
                        Text(
                            text = loginLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Secondary Gold/Orange Gradient Pill CTA: Inscription entreprise / تسجيل الشركة
                Button(
                    onClick = onOpenCompanyRegistration,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFE65100), AmberSecondary, VeltronGoldBright)
                            )
                        )
                        .testTag("welcome_register_company_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Apartment,
                                contentDescription = registerCompanyLabel,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(22.dp)
                                    .background(Color.White.copy(alpha = 0.45f))
                            )
                        }
                        Text(
                            text = registerCompanyLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Footer Tagline
                Row(
                    modifier = Modifier.fillMaxWidth(0.92f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color.White.copy(alpha = 0.35f)
                    )
                    Text(
                        text = footerTagline,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.94f),
                        modifier = Modifier.padding(horizontal = 12.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color.White.copy(alpha = 0.35f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            currentLanguage = currentLanguage,
            onSelectLanguage = onSelectLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }
}

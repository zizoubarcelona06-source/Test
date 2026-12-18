package com.example.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.ui.components.BtpVerticalBrandLockup
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.OrangeDeep
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.viewmodel.AuthUiState

import android.content.Context
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.core.localization.cloudStringsFor
import com.example.data.local.entity.BtpConstants
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField

@Composable
fun LoginScreen(
    uiState: AuthUiState,
    companyName: String,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onLogin: (phoneOrUsername: String, password: String, rememberMe: Boolean) -> Unit,
    onLoginDemo: (phone: String, password: String, rememberMe: Boolean) -> Unit,
    onGoogleSignIn: (Context) -> Unit,
    onAttemptAutoSignIn: (Context) -> Unit,
    onClearError: () -> Unit,
    onRegister: (fullName: String, phone: String, role: String, password: String, rememberMe: Boolean) -> Unit = { _, _, _, _, _ -> },
    onBackToWelcome: (() -> Unit)? = null,
    onOpenCompanyRegistration: (() -> Unit)? = null,
    onRecoverPassword: (identifier: String, verificationKey: String, newPassword: String, onResult: (Boolean, String) -> Unit) -> Unit = { _, _, _, cb -> cb(false, "") }
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val cloudStrings = remember(currentLanguage) { cloudStringsFor(currentLanguage) }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var showPassword by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showRegisterDialog by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onAttemptAutoSignIn(context)
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val submitLogin: () -> Unit = {
        keyboardController?.hide()
        focusManager.clearFocus()
        onLogin(phone, password, rememberMe)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyPrimaryDark)
    ) {
        val isWideTablet = maxWidth >= 720.dp

        if (isWideTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left Panel: Matches the Brand Poster in the User Reference (White canvas + BTP MANAGER logo + Bottom Navy/Orange Swoosh Wave)
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White,
                                    Color(0xFFF3F6FB),
                                    Color(0xFFE7EFF9)
                                )
                            )
                        )
                ) {
                    // Bottom Navy & Orange Dynamic Swoosh Waves
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val orangeWave = Path().apply {
                            moveTo(0f, h * 0.91f)
                            quadraticBezierTo(w * 0.45f, h * 0.85f, w, h * 0.72f)
                            lineTo(w, h * 0.79f)
                            quadraticBezierTo(w * 0.48f, h * 0.90f, 0f, h * 0.95f)
                            close()
                        }
                        drawPath(orangeWave, color = AmberSecondary)

                        val navyWave = Path().apply {
                            moveTo(0f, h * 0.94f)
                            quadraticBezierTo(w * 0.50f, h * 0.89f, w, h * 0.77f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(navyWave, color = NavyPrimary)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onBackToWelcome != null) {
                                IconButton(
                                    onClick = onBackToWelcome,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("login_back_to_welcome")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = strings.close,
                                        tint = NavyPrimary
                                    )
                                }
                            }
                            OfflineSecurityBadge(text = strings.offlineBadge)
                        }

                        BtpVerticalBrandLockup(
                            subtitle = "One Platform • Multi-Business",
                            onDarkBackground = false,
                            emblemSize = 124.dp
                        )

                        Text(
                            text = "VELTRON MANAGER • $companyName",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Right Panel: Full-bleed Construction Site Backdrop + White Pill Login Form
                Box(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                ) {
                    ConstructionBackdropWithWaves()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 32.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 440.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            LanguageSelectorPill(
                                currentLanguage = currentLanguage,
                                chooseLanguageDesc = strings.chooseLanguage,
                                onClick = { showLanguageDialog = true }
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        LoginFormContent(
                            phone = phone,
                            onPhoneChange = {
                                phone = it
                                if (uiState.errorMessage != null) onClearError()
                            },
                            password = password,
                            onPasswordChange = {
                                password = it
                                if (uiState.errorMessage != null) onClearError()
                            },
                            rememberMe = rememberMe,
                            onRememberMeChange = { rememberMe = it },
                            showPassword = showPassword,
                            onToggleShowPassword = { showPassword = !showPassword },
                            uiState = uiState,
                            googleSignInText = cloudStrings.googleSignInBtn,
                            googleSignInSubtitle = cloudStrings.googleSignInSubtitle,
                            googleErrText = cloudStrings.errGoogleSignInFailed,
                            onGoogleSignIn = { onGoogleSignIn(context) },
                            onOpenRegister = {
                                onClearError()
                                showRegisterDialog = true
                            },
                            onOpenCompanyRegistration = onOpenCompanyRegistration,
                            onForgotPassword = { showRecoveryDialog = true },
                            onSubmitLogin = submitLogin,
                            onDemoLogin = { demoPhone, demoPass ->
                                phone = demoPhone
                                password = demoPass
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                onLoginDemo(demoPhone, demoPass, rememberMe)
                            },
                            modifier = Modifier.widthIn(max = 440.dp)
                        )
                    }
                }
            }
        } else {
            // Smartphone Full-Bleed Layout matching the Center Mockup Phone
            Box(modifier = Modifier.fillMaxSize()) {
                ConstructionBackdropWithWaves()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 22.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            if (onBackToWelcome != null) {
                                IconButton(
                                    onClick = onBackToWelcome,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("login_back_to_welcome")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = strings.close,
                                        tint = Color.White
                                    )
                                }
                            }
                            OfflineSecurityBadge(
                                text = strings.offlineBadge,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        LanguageSelectorPill(
                            currentLanguage = currentLanguage,
                            chooseLanguageDesc = strings.chooseLanguage,
                            onClick = { showLanguageDialog = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    BtpVerticalBrandLockup(
                        subtitle = companyName,
                        onDarkBackground = true,
                        emblemSize = 88.dp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    LoginFormContent(
                        phone = phone,
                        onPhoneChange = {
                            phone = it
                            if (uiState.errorMessage != null) onClearError()
                        },
                        password = password,
                        onPasswordChange = {
                            password = it
                            if (uiState.errorMessage != null) onClearError()
                        },
                        rememberMe = rememberMe,
                        onRememberMeChange = { rememberMe = it },
                        showPassword = showPassword,
                        onToggleShowPassword = { showPassword = !showPassword },
                        uiState = uiState,
                        googleSignInText = cloudStrings.googleSignInBtn,
                        googleSignInSubtitle = cloudStrings.googleSignInSubtitle,
                        googleErrText = cloudStrings.errGoogleSignInFailed,
                        onGoogleSignIn = { onGoogleSignIn(context) },
                        onOpenRegister = {
                            onClearError()
                            showRegisterDialog = true
                        },
                        onOpenCompanyRegistration = onOpenCompanyRegistration,
                        onForgotPassword = { showRecoveryDialog = true },
                        onSubmitLogin = submitLogin,
                        onDemoLogin = { demoPhone, demoPass ->
                            phone = demoPhone
                            password = demoPass
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            onLoginDemo(demoPhone, demoPass, rememberMe)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 440.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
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

    if (showRegisterDialog) {
        var regName by rememberSaveable { mutableStateOf("") }
        var regPhone by rememberSaveable { mutableStateOf("") }
        var regRole by rememberSaveable { mutableStateOf(BtpConstants.userRoles.first()) }
        var regPass by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRegisterDialog = false },
            title = { Text("إنشاء حساب جديد", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "سجّل اسمك ورقم هاتفك وكلمة المرور للدخول مباشرة إلى النظام.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BtpInputField(value = regName, onValueChange = { regName = it }, label = strings.fullNameLabel)
                    BtpInputField(value = regPhone, onValueChange = { regPhone = it }, label = strings.phoneLabel, keyboardType = KeyboardType.Phone)
                    BtpDropdownField(
                        label = strings.rolePermissionLabel,
                        selectedValue = regRole,
                        options = BtpConstants.userRoles,
                        onOptionSelected = { regRole = it }
                    )
                    BtpInputField(value = regPass, onValueChange = { regPass = it }, label = strings.passwordMin4Label)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRegisterDialog = false
                        onRegister(regName, regPhone, regRole, regPass, rememberMe)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSecondary, contentColor = Color.White),
                    modifier = Modifier.testTag("register_submit_button")
                ) {
                    Text("إنشاء والدخول")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showRegisterDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showRecoveryDialog) {
        var recId by rememberSaveable { mutableStateOf(phone) }
        var recKey by rememberSaveable { mutableStateOf("") }
        var recNewPass by rememberSaveable { mutableStateOf("") }
        var recMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

        AlertDialog(
            onDismissRequest = { showRecoveryDialog = false },
            title = { Text("استرجاع كلمة المرور", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "أدخل رقم الهاتف أو اسم المستخدم مع الاسم الكامل أو رمز الاسترجاع لتعيين كلمة مرور جديدة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BtpInputField(value = recId, onValueChange = { recId = it }, label = "الهاتف أو اسم المستخدم")
                    BtpInputField(value = recKey, onValueChange = { recKey = it }, label = "الاسم الكامل أو رمز الاسترجاع")
                    BtpInputField(value = recNewPass, onValueChange = { recNewPass = it }, label = strings.newPasswordLabel)
                    recMessage?.let { (ok, msg) ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (ok) Color(0xFF16A34A) else StatusDanger
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRecoverPassword(recId, recKey, recNewPass) { ok, msg ->
                            recMessage = ok to msg
                            if (ok) {
                                phone = recId
                                password = recNewPass
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSecondary, contentColor = Color.White),
                    modifier = Modifier.testTag("recover_password_submit_btn")
                ) {
                    Text("تحديث كلمة المرور")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showRecoveryDialog = false }) {
                    Text(strings.close)
                }
            }
        )
    }
}

@Composable
private fun ConstructionBackdropWithWaves() {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_veltron_welcome_hero_1797598804457),
            contentDescription = "VELTRON MANAGER",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Smooth atmospheric gradient transitioning from warm twilight crane view into deep architectural navy
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to NavyPrimaryDark.copy(alpha = 0.42f),
                        0.32f to NavyPrimary.copy(alpha = 0.72f),
                        0.58f to NavyPrimaryDark.copy(alpha = 0.94f),
                        1.0f to Color(0xFF04142E)
                    )
                )
        )
        // Diagonal subtle orange & steel-blue geometric corner accent matching the mockup
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bottomAccent = Path().apply {
                moveTo(w * 0.65f, h)
                lineTo(w, h * 0.87f)
                lineTo(w, h)
                close()
            }
            drawPath(bottomAccent, color = AmberSecondary.copy(alpha = 0.90f))

            val subtleWave = Path().apply {
                moveTo(0f, h * 0.88f)
                quadraticBezierTo(w * 0.45f, h * 0.96f, w * 0.78f, h * 0.86f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(subtleWave, color = NavyPrimary.copy(alpha = 0.45f))
        }
    }
}

@Composable
private fun OfflineSecurityBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NavyPrimaryDark.copy(alpha = 0.78f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, AmberSecondary.copy(alpha = 0.6f)),
        modifier = modifier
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
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LanguageSelectorPill(
    currentLanguage: AppLanguage,
    chooseLanguageDesc: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.18f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("login_language_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = chooseLanguageDesc,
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

@Composable
private fun LoginFormContent(
    phone: String,
    onPhoneChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    rememberMe: Boolean,
    onRememberMeChange: (Boolean) -> Unit,
    showPassword: Boolean,
    onToggleShowPassword: () -> Unit,
    uiState: AuthUiState,
    googleSignInText: String,
    googleSignInSubtitle: String,
    googleErrText: String,
    onGoogleSignIn: () -> Unit,
    onOpenRegister: () -> Unit,
    onOpenCompanyRegistration: (() -> Unit)?,
    onForgotPassword: () -> Unit,
    onSubmitLogin: () -> Unit,
    onDemoLogin: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Pure White Pill Phone Input Field
        OutlinedTextField(
            value = phone,
            onValueChange = onPhoneChange,
            placeholder = {
                Text(
                    text = "${strings.phoneLabel} (${strings.phonePlaceholder})",
                    color = Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Phone,
                    contentDescription = strings.phoneLabel,
                    tint = NavyPrimary
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            isError = uiState.errorMessage != null,
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White.copy(alpha = 0.96f),
                errorContainerColor = Color.White,
                focusedTextColor = Color(0xFF0B1B34),
                unfocusedTextColor = Color(0xFF0B1B34),
                focusedBorderColor = AmberSecondary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
                errorBorderColor = StatusDanger,
                cursorColor = AmberSecondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_phone_input")
        )

        // Pure White Pill Password Input Field with Visibility Toggle
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = {
                Text(
                    text = strings.passwordLabel,
                    color = Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = strings.passwordLabel,
                    tint = NavyPrimary
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = onToggleShowPassword,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_password_visibility")
                ) {
                    Icon(
                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (showPassword) strings.hidePassword else strings.showPassword,
                        tint = NavyPrimary.copy(alpha = 0.8f)
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { onSubmitLogin() }
            ),
            isError = uiState.errorMessage != null,
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White.copy(alpha = 0.96f),
                errorContainerColor = Color.White,
                focusedTextColor = Color(0xFF0B1B34),
                unfocusedTextColor = Color(0xFF0B1B34),
                focusedBorderColor = AmberSecondary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
                errorBorderColor = StatusDanger,
                cursorColor = AmberSecondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input")
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = onRememberMeChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = AmberSecondary,
                        uncheckedColor = Color.White.copy(alpha = 0.8f),
                        checkmarkColor = Color.White
                    )
                )
                Text(
                    text = strings.rememberMe,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
            TextButton(
                onClick = onForgotPassword,
                modifier = Modifier.testTag("forgot_password_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Key,
                    contentDescription = null,
                    tint = AmberBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "نسيت كلمة المرور؟",
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberBright,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        AnimatedVisibility(visible = uiState.errorMessage != null) {
            Surface(
                color = StatusDangerBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_error_banner")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = strings.errInvalidCredentials,
                        tint = StatusDanger,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (uiState.errorMessage) {
                            "ERR_GOOGLE_SIGN_IN" -> googleErrText
                            null -> ""
                            else -> strings.authErrorText(uiState.errorMessage)
                        },
                        color = StatusDanger,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Vibrant Orange Pill Login CTA Button (Matches Middle Mockup Phone)
        Button(
            onClick = onSubmitLogin,
            enabled = !uiState.isLoading,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberSecondary,
                contentColor = Color.White,
                disabledContainerColor = OrangeDeep.copy(alpha = 0.6f)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .testTag("login_submit_button")
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = strings.loginButton,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Compact Side-by-Side Secondary Registration Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenRegister,
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, AmberBright.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White.copy(alpha = 0.08f),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("open_register_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = AmberBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "حساب موظف",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onOpenCompanyRegistration != null) {
                OutlinedButton(
                    onClick = onOpenCompanyRegistration,
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White.copy(alpha = 0.08f),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("login_open_company_registration_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Apartment,
                        contentDescription = null,
                        tint = AmberBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "تسجيل شركة",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Primary Cloud Sync Sign-In with Google (Credential Manager)
        Button(
            onClick = onGoogleSignIn,
            enabled = !uiState.isLoading,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = NavyPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("login_google_button")
        ) {
            Icon(
                imageVector = Icons.Default.CloudSync,
                contentDescription = googleSignInText,
                tint = NavyPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = googleSignInText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Collapsible Quick Demo Access (keeps the login screen calm and focused)
        var showDemoAccounts by remember { mutableStateOf(false) }
        TextButton(
            onClick = { showDemoAccounts = !showDemoAccounts },
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text(
                text = strings.quickDemoTitle,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.78f),
                fontWeight = FontWeight.SemiBold
            )
        }

        AnimatedVisibility(visible = showDemoAccounts) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onDemoLogin("0550000001", "123456") },
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.12f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("demo_login_admin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = AmberBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.demoAdminButton,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = { onDemoLogin("0550000002", "123456") },
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.12f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("demo_login_engineer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Engineering,
                            contentDescription = null,
                            tint = AmberBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.demoEngineerButton,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = strings.demoCredentialsHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

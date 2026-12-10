package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.service.auth.FirebaseAuthManager
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

private val VeyraAmberGold = Color(0xFFF5A623)
private val VeyraDarkBg = Color(0xFF0E0D12)
private val VeyraInputBg = Color(0xFF16151B)
private val VeyraInputBorder = Color(0xFF2C2834)
private val VeyraTextPrimary = Color.White
private val VeyraTextSecondary = Color(0xFFA5A0A9)
private val VeyraIconTint = Color(0xFF8E8896)
private val VeyraDividerLine = Color(0xFF26242D)

@Composable
fun AuthScreen(
    authManager: FirebaseAuthManager,
    initialIsSignUp: Boolean = false,
    onAuthSuccess: (name: String, email: String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var isSignUp by remember { mutableStateOf(initialIsSignUp) }
    var fullName by remember { mutableStateOf("") }
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotPasswordEmail by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VeyraDarkBg)
            .testTag("screen_auth")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header: Sunset Temple Backdrop & Golden VEYRA Emblem Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isSignUp) 195.dp else 220.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.veyra_header_banner),
                    contentDescription = "Veyra Sunset Temple Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Top Status Bar scrim
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.5f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Seamless fade to dark background at the bottom of the banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    VeyraDarkBg.copy(alpha = 0.7f),
                                    VeyraDarkBg
                                )
                            )
                        )
                )
            }

            // Main Form Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // Screen Title (Serif)
                Text(
                    text = if (isSignUp) "Create Account" else "Welcome Back!",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 26.sp,
                    color = VeyraTextPrimary,
                    modifier = Modifier.testTag("auth_heading")
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Subtitle
                Text(
                    text = if (isSignUp) "Join VEYRA and start your musical journey" else "Sign in to continue your musical journey",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    color = VeyraTextSecondary,
                    modifier = Modifier.testTag("auth_subheading")
                )

                Spacer(modifier = Modifier.height(18.dp))

                // White Rounded Pill: "Continue with Google" Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .clickable {
                            isLoading = true
                            coroutineScope.launch {
                                try {
                                    val result = authManager.signInWithGoogle()
                                    isLoading = false
                                    if (result.isSuccess) {
                                        val user = result.getOrNull()
                                        onAuthSuccess(user?.displayName ?: "Google Listener", user?.email ?: "")
                                        onShowToast("Signed in with Google!")
                                    } else {
                                        onShowToast(result.exceptionOrNull()?.message ?: "Google Sign-In failed")
                                    }
                                } catch (e: GetCredentialCancellationException) {
                                    isLoading = false
                                } catch (e: Exception) {
                                    isLoading = false
                                    onShowToast("Google Sign-In: ${e.message}")
                                }
                            }
                        }
                        .testTag("btn_google_signin"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_google_logo),
                            contentDescription = "Google Logo",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Continue with Google",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = Color(0xFF1E1E22)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // OR Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(VeyraDividerLine)
                    )
                    Text(
                        text = "OR",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF6B6673),
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(VeyraDividerLine)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Input Fields
                if (isSignUp) {
                    // Full Name Input
                    VeyraInputField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        placeholder = "Full name",
                        leadingIcon = Icons.Default.Person,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        testTag = "auth_name_input"
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Email or Phone Input
                VeyraInputField(
                    value = emailOrPhone,
                    onValueChange = { emailOrPhone = it },
                    placeholder = "Email or phone number",
                    leadingIcon = Icons.Default.Email,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    testTag = "auth_email_input"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Password Input
                VeyraInputField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Password",
                    leadingIcon = Icons.Default.Lock,
                    isPassword = true,
                    isPasswordVisible = isPasswordVisible,
                    onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = if (isSignUp) ImeAction.Next else ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { keyboardController?.hide() }
                    ),
                    testTag = "auth_password_input"
                )

                if (isSignUp) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Confirm Password Input
                    VeyraInputField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = "Confirm password",
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        isPasswordVisible = isConfirmPasswordVisible,
                        onTogglePasswordVisibility = { isConfirmPasswordVisible = !isConfirmPasswordVisible },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { keyboardController?.hide() }
                        ),
                        testTag = "auth_confirm_password_input"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Terms of Service & Privacy Policy Checkbox
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { termsAccepted = !termsAccepted }
                    ) {
                        VeyraCheckbox(
                            checked = termsAccepted,
                            onCheckedChange = { termsAccepted = it },
                            testTag = "auth_terms_checkbox"
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "I agree to the ",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                color = VeyraTextSecondary
                            )
                            Text(
                                text = "Terms of Service",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VeyraAmberGold,
                                modifier = Modifier.clickable {
                                    onShowToast("Terms of Service: Enjoy authentic Tamil & Indian music responsibly.")
                                }
                            )
                            Text(
                                text = " and ",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                color = VeyraTextSecondary
                            )
                            Text(
                                text = "Privacy Policy",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VeyraAmberGold,
                                modifier = Modifier.clickable {
                                    onShowToast("Privacy Policy: Your data and playlists are encrypted and secure.")
                                }
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(14.dp))

                    // Remember Me & Forgot Password Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { rememberMe = !rememberMe }
                        ) {
                            VeyraCheckbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                testTag = "auth_remember_checkbox"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Remember me",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.5.sp,
                                color = VeyraTextSecondary
                            )
                        }

                        Text(
                            text = "Forgot password?",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = VeyraAmberGold,
                            modifier = Modifier
                                .clickable {
                                    forgotPasswordEmail = emailOrPhone
                                    showForgotPasswordDialog = true
                                }
                                .testTag("btn_forgot_password")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Bright Golden Amber Primary Button
                Button(
                    onClick = {
                        keyboardController?.hide()

                        if (isSignUp) {
                            if (fullName.isBlank()) {
                                onShowToast("Please enter your full name")
                                return@Button
                            }
                            if (emailOrPhone.isBlank()) {
                                onShowToast("Please enter email or phone number")
                                return@Button
                            }
                            if (password.isBlank()) {
                                onShowToast("Please enter a password")
                                return@Button
                            }
                            if (password.length < 6) {
                                onShowToast("Password must be at least 6 characters")
                                return@Button
                            }
                            if (password != confirmPassword) {
                                onShowToast("Passwords do not match")
                                return@Button
                            }
                            if (!termsAccepted) {
                                onShowToast("Please accept the Terms of Service & Privacy Policy")
                                return@Button
                            }

                            isLoading = true
                            coroutineScope.launch {
                                val emailToUse = if (emailOrPhone.contains("@")) emailOrPhone.trim() else "${emailOrPhone.trim()}@veyra.music"
                                val result = authManager.createUserWithEmailPassword(emailToUse, password)
                                isLoading = false
                                if (result.isSuccess) {
                                    val user = result.getOrNull()
                                    onAuthSuccess(fullName.trim(), user?.email ?: emailToUse)
                                    onShowToast("Welcome to VEYRA, ${fullName.trim()}!")
                                } else {
                                    onShowToast(result.exceptionOrNull()?.message ?: "Account creation failed")
                                }
                            }
                        } else {
                            if (emailOrPhone.isBlank()) {
                                onShowToast("Please enter email or phone number")
                                return@Button
                            }
                            if (password.isBlank()) {
                                onShowToast("Please enter your password")
                                return@Button
                            }

                            isLoading = true
                            coroutineScope.launch {
                                val emailToUse = if (emailOrPhone.contains("@")) emailOrPhone.trim() else "${emailOrPhone.trim()}@veyra.music"
                                val result = authManager.signInWithEmailPassword(emailToUse, password)
                                isLoading = false
                                if (result.isSuccess) {
                                    val user = result.getOrNull()
                                    val resolvedName = user?.displayName ?: emailToUse.substringBefore("@").replaceFirstChar { it.uppercase() }
                                    onAuthSuccess(resolvedName, user?.email ?: emailToUse)
                                    onShowToast("Welcome back, $resolvedName!")
                                } else {
                                    onShowToast(result.exceptionOrNull()?.message ?: "Sign in failed")
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VeyraAmberGold,
                        contentColor = Color(0xFF140E02)
                    ),
                    shape = RoundedCornerShape(25.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_auth_submit")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color(0xFF140E02),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = if (isSignUp) "Create Account" else "Sign In",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Footer Toggle ("Don't have an account? Sign Up" / "Already have an account? Sign In")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            isSignUp = !isSignUp
                        }
                        .testTag("auth_footer_toggle"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSignUp) "Already have an account? " else "Don't have an account? ",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        color = Color(0xFF8E8896)
                    )
                    Text(
                        text = if (isSignUp) "Sign In" else "Sign Up",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = VeyraAmberGold
                    )
                }
            }
        }
    }

    // Forgot Password Dialog
    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = {
                Text(
                    text = "Reset Password",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter your email address and we'll send you a link to reset your password.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        color = VeyraTextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    VeyraInputField(
                        value = forgotPasswordEmail,
                        onValueChange = { forgotPasswordEmail = it },
                        placeholder = "Email address",
                        leadingIcon = Icons.Default.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                        testTag = "forgot_password_input"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (forgotPasswordEmail.isBlank()) {
                            onShowToast("Please enter your email")
                            return@Button
                        }
                        showForgotPasswordDialog = false
                        coroutineScope.launch {
                            try {
                                FirebaseAuth.getInstance().sendPasswordResetEmail(forgotPasswordEmail.trim())
                                onShowToast("Password reset link sent to ${forgotPasswordEmail.trim()}")
                            } catch (e: Exception) {
                                onShowToast(e.message ?: "Failed to send reset email")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VeyraAmberGold,
                        contentColor = Color(0xFF140E02)
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Send Link", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPasswordDialog = false }) {
                    Text("Cancel", color = VeyraTextSecondary, fontSize = 13.sp)
                }
            },
            containerColor = Color(0xFF191720),
            shape = RoundedCornerShape(18.dp)
        )
    }
}

@Composable
private fun VeyraInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: () -> Unit = {},
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    testTag: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(VeyraInputBg)
            .border(BorderStroke(1.dp, VeyraInputBorder), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = VeyraIconTint,
                modifier = Modifier.size(19.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.5.sp,
                        color = Color(0xFF746F7B)
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 14.sp,
                        color = VeyraTextPrimary
                    ),
                    cursorBrush = SolidColor(VeyraAmberGold),
                    visualTransformation = if (isPassword && !isPasswordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }

            if (isPassword) {
                IconButton(
                    onClick = onTogglePasswordVisibility,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle password visibility",
                        tint = VeyraIconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VeyraCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (checked) VeyraAmberGold else Color.Transparent)
            .border(
                BorderStroke(1.dp, if (checked) VeyraAmberGold else Color(0xFF4B4553)),
                RoundedCornerShape(4.dp)
            )
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Checked",
                tint = Color(0xFF140E02),
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

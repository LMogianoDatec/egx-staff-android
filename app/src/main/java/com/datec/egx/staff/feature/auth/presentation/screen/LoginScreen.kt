package com.datec.egx.staff.feature.auth.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datec.egx.staff.R
import androidx.compose.foundation.isSystemInDarkTheme
import com.datec.egx.staff.core.ui.components.liquid.PrimaryButton
import com.datec.egx.staff.core.ui.components.liquid.liquidGlassLayer
import com.datec.egx.staff.core.ui.components.liquid.rememberLiquidGlassState
import com.datec.egx.staff.core.ui.util.HapticManager
import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.presentation.LoginIntent
import com.datec.egx.staff.feature.auth.presentation.LoginStatus
import com.datec.egx.staff.feature.auth.presentation.LoginViewModel
import org.koin.androidx.compose.koinViewModel

private val ErrorColor = Color(0xFFFF3B30)
private val EgxBlue = Color(0xFF0A63FF)

@Composable
fun LoginScreen(
    onAuthenticated: (AuthSession) -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    val dark = isSystemInDarkTheme()
    val bgColor = if (dark) Color(0xFF000A0F) else Color(0xFFF4F5F7)
    val cardColor = if (dark) Color(0xFF1C1C1E) else Color.White
    val textPrimary = if (dark) Color(0xFFE9EAF0) else Color(0xFF111114)
    val textSecondary = if (dark) Color.White.copy(alpha = 0.60f) else Color(0xFF6B7280)
    val dividerColor = if (dark) Color.White.copy(alpha = 0.10f) else Color(0xFFE5E5EA)

    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val glass = rememberLiquidGlassState()
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    val loginButton: @Composable () -> Unit = {
        if (state.status is LoginStatus.Loading || state.status is LoginStatus.Success) {
            CircularProgressIndicator(
                color = EgxBlue,
                modifier = Modifier.height(48.dp)
            )
        } else {
            PrimaryButton(
                label = "Iniciar sesión",
                onClick = { viewModel.handle(LoginIntent.Submit) },
                glass = glass,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canSubmit
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.handle(LoginIntent.Reset)
    }

    LaunchedEffect(state.status) {
        when (val s = state.status) {
            is LoginStatus.Success -> {
                HapticManager.success(context)
                viewModel.handle(LoginIntent.ConsumeSuccess)
                onAuthenticated(s.session)
            }
            is LoginStatus.Failure -> HapticManager.error(context)
            else -> Unit
        }
    }

    Box(Modifier.fillMaxSize()) {
        // Background layer — captured for glass sampling. Must be a separate zorder layer.
        Box(
            Modifier
                .fillMaxSize()
                .background(bgColor)
                .liquidGlassLayer(glass)
        )

        // Scroll — no imePadding, no se mueve con el teclado
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 56.dp, bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(cardColor, shape = RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.genius_neutral),
                    contentDescription = null,
                    modifier = Modifier.size(65.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "EGX Staff",
                style = TextStyle(color = textPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Control de acceso",
                style = TextStyle(color = textSecondary, fontSize = 15.sp)
            )

            Spacer(Modifier.height(28.dp))

            // Form card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardColor,
                shadowElevation = 1.dp,
                tonalElevation = 0.dp
            ) {
                Column(Modifier.fillMaxWidth()) {
                    FormFieldRow(
                        label = "Usuario",
                        value = state.deviceName,
                        onValueChange = { viewModel.handle(LoginIntent.DeviceNameChanged(it)) },
                        placeholder = "Tu usuario",
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            capitalization = KeyboardCapitalization.None,
                            autoCorrect = true
                        )
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 16.dp),
                        color = dividerColor,
                        thickness = 0.5.dp
                    )
                    FormFieldRow(
                        label = "Contraseña",
                        value = state.password,
                        onValueChange = { viewModel.handle(LoginIntent.PasswordChanged(it)) },
                        placeholder = "Tu contraseña",
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        visualTransformation = if (state.isPasswordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done,
                            capitalization = KeyboardCapitalization.None,
                            autoCorrect = false
                        ),
                        keyboardActions = KeyboardActions(onDone = { viewModel.handle(LoginIntent.Submit) }),
                        trailingIcon = {
                            IconButton(onClick = { viewModel.handle(LoginIntent.TogglePasswordVisibility) }) {
                                Icon(
                                    imageVector = if (state.isPasswordVisible) Icons.Filled.Visibility
                                    else Icons.Filled.VisibilityOff,
                                    contentDescription = if (state.isPasswordVisible) "Ocultar contraseña"
                                    else "Mostrar contraseña",
                                    tint = textSecondary
                                )
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Error message
            AnimatedVisibility(
                visible = state.errorMessage != null,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut()
            ) {
                state.errorMessage?.let { msg ->
                    Text(
                        msg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        style = TextStyle(color = ErrorColor, fontSize = 13.sp)
                    )
                }
            }

            // Forgot password
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = {}) {
                    Text(
                        "¿Olvidaste tu contraseña?",
                        style = TextStyle(color = EgxBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    )
                }
            }

        }

        // Texto fijo — no se mueve con teclado
        Box(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                "Acceso exclusivo para personal autorizado",
                style = TextStyle(color = textSecondary, fontSize = 12.sp)
            )
        }

        // Botón flotante — sube con el teclado, se posiciona encima del texto
        Box(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = if (imeVisible) 16.dp else 48.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            loginButton()
        }
    }
}

@Composable
private fun FormFieldRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textPrimary: Color,
    textSecondary: Color,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(16.dp))
        Text(
            label,
            style = TextStyle(color = textSecondary, fontSize = 15.sp),
            modifier = Modifier.width(96.dp)
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text(placeholder, style = TextStyle(color = textSecondary.copy(alpha = 0.5f), fontSize = 15.sp)) },
            textStyle = TextStyle(color = textPrimary, fontSize = 15.sp),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            singleLine = true,
            trailingIcon = trailingIcon,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = EgxBlue
            )
        )
    }
}

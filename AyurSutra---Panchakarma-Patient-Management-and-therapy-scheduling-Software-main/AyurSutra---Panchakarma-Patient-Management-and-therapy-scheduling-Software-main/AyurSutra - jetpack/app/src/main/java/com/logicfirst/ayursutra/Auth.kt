package com.logicfirst.ayursutra

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Extended Green Color Palette
val LightGreen = Color(0xFFE8F5E9)
val PrimaryGreen = Color(0xFF2E7D32)
val DarkGreen = Color(0xFF1B5E20)
val AccentGreen = Color(0xFF66BB6A)
val White = Color(0xFFFFFFFF)
val LightGray = Color(0xFFF5F5F5)

// Theme Colors (Green)
@Composable
fun GreenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PrimaryGreen,
            secondary = AccentGreen,
            background = LightGreen,
            surface = White,
            onPrimary = White,
            onSecondary = White,
            onBackground = DarkGreen,
            onSurface = DarkGreen,
        ),
        content = content
    )
}

@Composable
fun AppRoot(context: Context) {
    InteractiveReminderSystem()
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    var isLoggedIn by remember { mutableStateOf(prefs.getBoolean("isLoggedIn", false)) }

    if (isLoggedIn) {
        HomePage()
    } else {
        LoginPage(
            onOtpVerified = {
                prefs.edit().putBoolean("isLoggedIn", true).apply()
                isLoggedIn = true
            }
        )
    }
}

@Composable
fun LoginPage(onOtpVerified: () -> Unit) {
    var userId by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var otp by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(LightGreen, White)
                )
            )
    ) {
        // Background decorative element
//        Image(
//            painter = painterResource(id = R.drawable.ayurveda_pattern), // You'll need to add this asset
//            contentDescription = null,
//            modifier = Modifier
//                .fillMaxWidth()
//                .align(Alignment.TopCenter)
//                ,
//            contentScale = ContentScale.FillWidth
//        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Logo/Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 40.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo), // You'll need to add this asset
                    contentDescription = "AyurSutra Logo",
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "AyurSutra",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                )
                Text(
                    "Holistic Wellness Journey",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = DarkGreen,
                        fontSize = 14.sp
                    )
                )
            }

            // Login Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        if (!otpSent) "Welcome Back" else "Verify OTP",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkGreen
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        if (!otpSent) "Sign in to continue your wellness journey" else "Enter the OTP sent to your mobile",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DarkGreen.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    if (!otpSent) {
                        OutlinedTextField(
                            value = userId,
                            onValueChange = { userId = it },
                            label = { Text("User ID / Mobile Number") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = LightGray,
                                unfocusedContainerColor = LightGray,
                                focusedLabelColor = PrimaryGreen,
                                unfocusedLabelColor = DarkGreen.copy(alpha = 0.6f),
                                focusedIndicatorColor = PrimaryGreen,
                                unfocusedIndicatorColor = DarkGreen.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        OutlinedTextField(
                            value = otp,
                            onValueChange = { if (it.length <= 6) otp = it },
                            label = { Text("Enter OTP") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Check else Icons.Default.Lock,
                                        contentDescription = if (passwordVisible) "Hide OTP" else "Show OTP",
                                        tint = PrimaryGreen
                                    )
                                }
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = LightGray,
                                unfocusedContainerColor = LightGray,
                                focusedLabelColor = PrimaryGreen,
                                unfocusedLabelColor = DarkGreen.copy(alpha = 0.6f),
                                focusedIndicatorColor = PrimaryGreen,
                                unfocusedIndicatorColor = DarkGreen.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (!otpSent) {
                                otpSent = true
                            } else {
                                if (otp == "1234") { // Dummy check
                                    onOtpVerified()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen,
                            contentColor = White
                        )
                    ) {
                        Text(
                            if (!otpSent) "Send OTP" else "Verify & Continue",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (otpSent) {
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(
                            onClick = { otpSent = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Change Number",
                                color = PrimaryGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "Didn't receive OTP? ",
                                color = DarkGreen.copy(alpha = 0.6f)
                            )
                            TextButton(
                                onClick = { /* Resend OTP */ },
                                modifier = Modifier.padding(0.dp)
                            ) {
                                Text(
                                    "Resend",
                                    color = PrimaryGreen
                                )
                            }
                        }
                    }
                }
            }

            // Footer text
            if (!otpSent) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    "By continuing, you agree to our Terms of Service and Privacy Policy",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkGreen.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLogin() {
    GreenTheme {
        LoginPage(onOtpVerified = {})
    }
}


package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

@Composable
fun LoginSignupScreen(onLoginSuccess: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF090D16) // Solid dark base color
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenWidth = maxWidth
            val isWide = screenWidth > 600.dp
            val scrollState = rememberScrollState()

            if (isWide) {
                // Horizontal Layout: Left is beautiful Kenyan slideshow, Right is the form
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1.2f).fillMaxHeight()) {
                        SlideshowBrandingSection()
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(Color(0xFFEDE7DD))
                    ) {
                        LoginFormCard(isWide = true, onLoginSuccess = onLoginSuccess)
                    }
                }
            } else {
                // Vertical Layout: Top is the slideshow, bottom is the login/signup form
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(screenWidth * 0.95f) // high fidelity square box-aspect for photo slide
                    ) {
                        SlideshowBrandingSection()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEDE7DD))
                    ) {
                        LoginFormCard(isWide = false, onLoginSuccess = onLoginSuccess)
                    }
                }
            }
        }
    }
}

@Composable
fun BoxScope.SlideshowBrandingSection() {
    val images = remember {
        listOf(
            "https://images.unsplash.com/photo-1549488344-1f9b8d2bd1f3?w=800&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1547471080-7cc2caa01a7e?w=800&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1580618672591-eb180b1a973f?w=800&auto=format&fit=crop"
        )
    }
    var currentImageIndex by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            currentImageIndex = (currentImageIndex + 1) % images.size
        }
    }

    Crossfade(
        targetState = currentImageIndex,
        animationSpec = tween(1500),
        modifier = Modifier.fillMaxSize(),
        label = "slideshow_crossfade"
    ) { index ->
        AsyncImage(
            model = images[index],
            contentDescription = "Nairobi Slideshow Photo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }

    // High fidelity scrim overlay to blend photographs cleanly
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xB30B1220), // 70% dark blue slate opacity
                        Color(0x730B1220),
                        Color(0xE60A2E26)  // transitions beautifully to bottom-green teal hue
                    )
                )
            )
    )

    // Command/Power Branding layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF3B82F6), Color(0xFF10B981))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Hub,
                contentDescription = "PIVEE Engine Nodes",
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "PIVEE",
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = Color.White,
            letterSpacing = 4.sp
        )
        Text(
            text = "POLITICAL INTEL COMMAND COGNITIVE ENGINE",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF10B981),
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Region-centric regional mapping, local mood intelligence, and voter trend simulators at your command.",
            fontSize = 12.sp,
            color = Color(0xFFCBD5E1),
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 350.dp)
        )
    }
}

@Composable
fun LoginFormCard(
    isWide: Boolean,
    onLoginSuccess: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Login") } // "Login" or "Signup"
    var email by remember { mutableStateOf("director@pivee.com") } // Pre-seed helpful demo login
    var password by remember { mutableStateOf("pivee2026") }
    var actionCode by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var isEmailError by remember { mutableStateOf(false) }
    var isPasswordError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                if (isWide) {
                    RoundedCornerShape(topStart = 32.dp, bottomStart = 32.dp)
                } else {
                    RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                }
            )
            .background(Color(0xFFF3EFE6)) // Soft Almond Sand shade matching mockup exactly
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (isWide) Arrangement.Center else Arrangement.Top
    ) {
        // Mockup Sliding Segmented Line Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth(if (isWide) 0.85f else 1f)
                .padding(bottom = 28.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedTab = "Login" }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Login",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedTab == "Login") Color(0xFF0A2E26) else Color(0xFF948F82)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .height(3.dp)
                        .width(60.dp)
                        .background(if (selectedTab == "Login") Color(0xFF0A2E26) else Color.Transparent)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedTab = "Signup" }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Signup",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedTab == "Signup") Color(0xFF0A2E26) else Color(0xFF948F82)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .height(3.dp)
                        .width(60.dp)
                        .background(if (selectedTab == "Signup") Color(0xFF0A2E26) else Color.Transparent)
                )
            }
        }

        // Subtext labeling fields
        Column(
            modifier = Modifier.fillMaxWidth(if (isWide) 0.85f else 1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // E-mail Address Field Block
            Column {
                Text(
                    text = "E-mail Address",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A5D4E),
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        isEmailError = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input"),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Email Input icon",
                            tint = Color(0xFF7C725B)
                        )
                    },
                    placeholder = { Text("e.g. director@pivee.com", color = Color(0xFFA19985)) },
                    singleLine = true,
                    isError = isEmailError,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF0A2E26),
                        unfocusedTextColor = Color(0xFF0A2E26),
                        focusedBorderColor = Color(0xFF0A2E26),
                        unfocusedBorderColor = Color(0xFFC7BEAD),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        errorBorderColor = MaterialTheme.colorScheme.error
                    )
                )
                if (isEmailError) {
                    Text(
                        text = "Kindly provide a legitimate campaign email address",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Password Field Block
            Column {
                Text(
                    text = "Password",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A5D4E),
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        isPasswordError = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input"),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Password Lock icon",
                            tint = Color(0xFF7C725B)
                        )
                    },
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = "Toggle password mask")
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = isPasswordError,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF0A2E26),
                        unfocusedTextColor = Color(0xFF0A2E26),
                        focusedBorderColor = Color(0xFF0A2E26),
                        unfocusedBorderColor = Color(0xFFC7BEAD),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        errorBorderColor = MaterialTheme.colorScheme.error
                    )
                )
                if (isPasswordError) {
                    Text(
                        text = "Access security code must have at least 6 characters",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Signup access code
            if (selectedTab == "Signup") {
                Column {
                    Text(
                        text = "Campaign Access Code",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4A5D4E),
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = actionCode,
                        onValueChange = { actionCode = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("signup_access_code"),
                        placeholder = { Text("Enter optional regional access token", color = Color(0xFFA19985)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0A2E26),
                            unfocusedTextColor = Color(0xFF0A2E26),
                            focusedBorderColor = Color(0xFF0A2E26),
                            unfocusedBorderColor = Color(0xFFC7BEAD),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Intermediary option linkages
        Row(
            modifier = Modifier
                .fillMaxWidth(if (isWide) 0.85f else 1f)
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = "Forgot password!",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0A2E26),
                modifier = Modifier
                    .clickable { /* action */ }
                    .testTag("forgot_password_link")
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Modern Solid Rounded Pill Action Button
        Button(
            onClick = {
                var hasError = false
                if (email.isBlank() || !email.contains("@")) {
                    isEmailError = true
                    hasError = true
                }
                if (password.length < 6) {
                    isPasswordError = true
                    hasError = true
                }

                if (!hasError) {
                    onLoginSuccess()
                }
            },
            modifier = Modifier
                .fillMaxWidth(if (isWide) 0.85f else 1f)
                .height(50.dp)
                .testTag("submit_login_button"),
            shape = RoundedCornerShape(25.dp), // Fully rounded pill shape matching the mockup exactly
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0A2E26), // Match mockup button color
                contentColor = Color.White
            )
        ) {
            Text(
                text = if (selectedTab == "Login") "LOGIN" else "CREATE ACCOUNT",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.5.sp
            )
        }
    }
}

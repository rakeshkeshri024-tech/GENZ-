package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.example.data.database.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.*
import kotlin.math.roundToInt

// --- Standard Custom Reusable Glassmorphism Modifiers & Components ---

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderGlow: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = GlassWhite,
            contentColor = Color.White
        ),
        border = BorderStroke(
            1.dp,
            if (borderGlow) Brush.horizontalGradient(listOf(CyberBlue, CyberLime))
            else SolidColor(GlassWhiteStroke)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

// Custom Map Canvas Pinpoint Component
@Composable
fun LocationRadarPinpoint(
    latState: MutableState<Double>,
    lngState: MutableState<Double>,
    modifier: Modifier = Modifier
) {
    var widthSize by remember { mutableStateOf(400f) }
    var heightSize by remember { mutableStateOf(300f) }
    // Offset relative to center coordinates (25.594, 85.137 standard Patna map simulation)
    var touchX by remember { mutableStateOf(widthSize / 2f) }
    var touchY by remember { mutableStateOf(heightSize / 2f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
            .background(Color(0xFF0F1218))
            .pointerInput(Unit) {
                // Since pointerInput context requires tracking changes
            }
            .drawBehind {
                widthSize = size.width
                heightSize = size.height

                // Draw radar circles to looks cybernetic map style
                drawCircle(
                    color = CyberBlue.copy(alpha = 0.1f),
                    radius = size.width / 4,
                    center = Offset(size.width / 2, size.height / 2),
                    style = Stroke(width = 2f)
                )
                drawCircle(
                    color = CyberBlue.copy(alpha = 0.1f),
                    radius = size.width / 2,
                    center = Offset(size.width / 2, size.height / 2),
                    style = Stroke(width = 2f)
                )
                
                // Outer scanner sweep simulation
                drawLine(
                    color = CyberLime.copy(alpha = 0.2f),
                    start = Offset(0f, size.height / 2),
                    end = Offset(size.width, size.height / 2)
                )

                // Draw pinpoint
                drawCircle(
                    color = CyberLime,
                    radius = 12f,
                    center = Offset(touchX, touchY)
                )
                drawCircle(
                    color = CyberLime.copy(alpha = 0.4f),
                    radius = 24f,
                    center = Offset(touchX, touchY),
                    style = Stroke(width = 3f)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Overlay helpers
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                .padding(4.dp)
        ) {
            Text("TAP RADAR MAP TO GPS PINPOINT", color = CyberBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(
                "LAT: ${"%.4f".format(latState.value)} | LNG: ${"%.4f".format(lngState.value)}",
                color = Color.White,
                fontSize = 11.sp
            )
        }
        
        // Interaction overlay buttons
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        ) {
            IconButton(
                onClick = {
                    touchX = (50..250).random().toFloat()
                    touchY = (50..120).random().toFloat()
                    latState.value = 25.5940 + (touchY / 1000f)
                    lngState.value = 85.1375 + (touchX / 1000f)
                },
                modifier = Modifier
                    .background(Color(0x33FFFFFF), CircleShape)
                    .size(28.dp)
            ) {
                Icon(Icons.Default.MyLocation, "Locate", tint = CyberLime, modifier = Modifier.size(16.dp))
            }
        }
    }
}

// --- Dynamic Components ---

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    glowColor: Color = CyberBlue
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .testTag(testTag)
            .border(2.dp, glowColor, RoundedCornerShape(16.dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        )
    }
}

@Composable
fun CategoryChip(
    category: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isSelected) CyberBlue else Color(0x19FFFFFF)
    val stroke = if (isSelected) CyberBlue else Color(0x33FFFFFF)
    val textCol = if (isSelected) Color.Black else Color.White

    Box(
        modifier = Modifier
            .clickable(onClick = onClick)
            .border(1.dp, stroke, RoundedCornerShape(12.dp))
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(category, color = textCol, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

// --- Screen 1: Login Screen ---

@Composable
fun LoginScreen(viewModel: GenzViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var stepCode by remember { mutableStateOf("EMAIL") } // "EMAIL", "Google", "OTP"
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Futuristic background lights
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = CyberBlue.copy(alpha = 0.08f),
                radius = 300.dp.toPx(),
                center = Offset(0f, 0f)
            )
            drawCircle(
                color = CyberPurple.copy(alpha = 0.08f),
                radius = 250.dp.toPx(),
                center = Offset(size.width, size.height)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
        ) {
            // Visual Logo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(CyberBlue, CyberLime)))
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CyberBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Text("GZ", color = CyberBlue, fontSize = 38.sp, fontWeight = FontWeight.Black)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = buildAnnotatedString {
                    append("GEN")
                    withStyle(style = SpanStyle(color = CyberBlue)) {
                        append("Z")
                    }
                },
                color = Color.White,
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = (-1.5).sp
            )
            Text(
                "The Voice of a New Generation",
                color = CyberLime,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (stepCode == "EMAIL") "Secure Access Portal" else "Two-Factor Auth Gate",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (stepCode == "EMAIL") {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = Color(0x33FFFFFF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Secret Password", color = Color.Gray) },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = Color(0x33FFFFFF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("password_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    NeonButton(
                        text = "Initialize Feed",
                        onClick = {
                            if (email.isNotEmpty()) {
                                viewModel.login(email)
                            } else {
                                // Dynamic quick signup simulation
                                viewModel.signup("User", "demo@genz.io", "demo_gz")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "login_button"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Or choose alternative secure channel:",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TextButton(onClick = { stepCode = "OTP" }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PhoneAndroid, "", tint = CyberLime, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("OTP Login", color = CyberLime, fontSize = 12.sp)
                            }
                        }
                        TextButton(onClick = { viewModel.login("aarav@genz.io") }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ArrowForward, "", tint = CyberBlue, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Use Demo: Aarav", color = CyberBlue, fontSize = 12.sp)
                            }
                        }
                    }

                } else {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Mobile Phone Number", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberLime,
                            unfocusedBorderColor = Color(0x33FFFFFF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    NeonButton(
                        text = "Send Secure OTP",
                        onClick = {
                            // Automatically log in as sneak as realistic example
                            viewModel.login("sneha@genz.io")
                        },
                        glowColor = CyberLime,
                        modifier = Modifier.fillMaxWidth()
                    )

                    TextButton(onClick = { stepCode = "EMAIL" }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text("Return to Credentials Portal", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an authentication channel? ", color = Color.Gray, fontSize = 11.sp)
                Text(
                    "Sign Up",
                    color = CyberBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { viewModel.navigateTo(GenzScreen.SIGNUP) }
                )
            }
        }
    }
}

// --- Screen 2: Signup Screen ---

@Composable
fun SignupScreen(viewModel: GenzViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = buildAnnotatedString {
                    append("GEN")
                    withStyle(style = SpanStyle(color = CyberBlue)) {
                        append("Z")
                    }
                    append(" CREATOR TOKEN")
                },
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = (-1).sp
            )
            Text("Access the youth policy network instantly", color = Color.Gray, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(24.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Real Name", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberBlue, unfocusedBorderColor = Color(0x32FFFFFF)),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Channel ID", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberBlue, unfocusedBorderColor = Color(0x32FFFFFF)),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Unique Username Token", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberBlue, unfocusedBorderColor = Color(0x32FFFFFF)),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                NeonButton(
                    text = "Request Creator Token",
                    onClick = {
                        if (name.isNotEmpty() && email.isNotEmpty() && username.isNotEmpty()) {
                            viewModel.signup(name, email, username)
                        } else {
                            viewModel.signup("Demo Citizen", "test@genz.io", "test_citizen")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Already registered?", color = Color.Gray, fontSize = 12.sp)
            Text(
                "Access Secure Portal",
                color = CyberBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { viewModel.navigateTo(GenzScreen.LOGIN) }
                    .padding(top = 4.dp)
            )
        }
    }
}

// --- Screen 3: Onboarding Screen ---

@Composable
fun OnboardingScreen(viewModel: GenzViewModel) {
    var selectedState by remember { mutableStateOf("Bihar") }
    var selectedDistrict by remember { mutableStateOf("Patna") }
    var bio by remember { mutableStateOf("") }
    val interests = listOf("Civic Issues", "Startup Nodes", "NIT/IIT Education", "Cyber Tech", "Public Green Solutions", "Healthcare Systems")
    val selectedInterests = remember { mutableStateListOf("Civic Issues") }

    val stateDistrictsMap = mapOf(
        "Bihar" to listOf("Patna", "Gaya", "Muzaffarpur", "Bhagalpur"),
        "Maharashtra" to listOf("Mumbai", "Pune", "Nagpur", "Thane"),
        "Delhi" to listOf("Delhi Central", "New Delhi", "Dwarka", "Rajendra Nagar"),
        "Karnataka" to listOf("Bengaluru", "Mysuru", "Hubballi", "Mangaluru")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Text("CREATOR VERIFICATION", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text("Tell us which district you hold accountable", color = Color.Gray, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(20.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Select State Node", color = CyberBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                
                // Horizontal state chips selector
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(stateDistrictsMap.keys.toList()) { stateKey ->
                        CategoryChip(
                            category = stateKey,
                            isSelected = selectedState == stateKey,
                            onClick = {
                                selectedState = stateKey
                                selectedDistrict = stateDistrictsMap[stateKey]?.first() ?: ""
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Select Target District", color = CyberLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                
                // Horizontal districts chips selector
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(stateDistrictsMap[selectedState] ?: emptyList()) { dist ->
                        CategoryChip(
                            category = dist,
                            isSelected = selectedDistrict == dist,
                            onClick = { selectedDistrict = dist }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("What civic topics are you here to debate?", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberBlue, unfocusedBorderColor = Color(0x32FFFFFF)),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Select Sub-Interests Node Network", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            // Grid choice of interests
            Column {
                interests.chunked(2).forEach { rowList ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowList.forEach { interest ->
                            val isSelected = interest in selectedInterests
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        if (isSelected) selectedInterests.remove(interest)
                                        else selectedInterests.add(interest)
                                    }
                                    .border(
                                        1.dp,
                                        if (isSelected) CyberLime else Color(0x33FFFFFF),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .background(
                                        if (isSelected) CyberLime.copy(alpha = 0.1f) else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    interest,
                                    color = if (isSelected) CyberLime else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            NeonButton(
                text = "Finalize Onboarding & Gain 50 XP",
                onClick = {
                    viewModel.completeOnboarding(selectedState, selectedDistrict, bio, selectedInterests)
                },
                glowColor = CyberLime,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// --- MAIN NAVIGATION SCREEN HOLDER ---

@Composable
fun MainTabNavigationScreen(viewModel: GenzViewModel) {
    val activeTab by viewModel.currentTab.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = CyberDarkCard,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = activeTab == GenzTab.HOME,
                    onClick = { viewModel.navigateToTab(GenzTab.HOME) },
                    icon = { Icon(Icons.Default.Home, "Home Feed") },
                    label = { Text("Home", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberBlue,
                        selectedTextColor = CyberBlue,
                        indicatorColor = CyberBlue.copy(alpha = 0.15f),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == GenzTab.EXPLORE,
                    onClick = { viewModel.navigateToTab(GenzTab.EXPLORE) },
                    icon = { Icon(Icons.Default.Explore, "Explore Hub") },
                    label = { Text("Explore", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberLime,
                        selectedTextColor = CyberLime,
                        indicatorColor = CyberLime.copy(alpha = 0.15f),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == GenzTab.CREATE,
                    onClick = { viewModel.navigateToTab(GenzTab.CREATE) },
                    icon = { Icon(Icons.Default.AddCircle, "Publish", modifier = Modifier.size(28.dp)) },
                    label = { Text("Create", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberPink,
                        selectedTextColor = CyberPink,
                        indicatorColor = CyberPink.copy(alpha = 0.15f),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == GenzTab.COMMUNITIES,
                    onClick = { viewModel.navigateToTab(GenzTab.COMMUNITIES) },
                    icon = { Icon(Icons.Default.Group, "Communities Space") },
                    label = { Text("Groups", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberPurple,
                        selectedTextColor = CyberPurple,
                        indicatorColor = CyberPurple.copy(alpha = 0.15f),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == GenzTab.NOTIFICATIONS,
                    onClick = { viewModel.navigateToTab(GenzTab.NOTIFICATIONS) },
                    icon = { Icon(Icons.Default.Notifications, "Notifications Feed") },
                    label = { Text("Alerts", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberBlue,
                        selectedTextColor = CyberBlue,
                        indicatorColor = CyberBlue.copy(alpha = 0.15f),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == GenzTab.PROFILE,
                    onClick = { viewModel.navigateToTab(GenzTab.PROFILE) },
                    icon = { Icon(Icons.Default.Person, "My Account") },
                    label = { Text("Profile", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberLime,
                        selectedTextColor = CyberLime,
                        indicatorColor = CyberLime.copy(alpha = 0.15f),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberBlack)
                .padding(innerPadding)
        ) {
            when (activeTab) {
                GenzTab.HOME -> HomeScreen(viewModel)
                GenzTab.EXPLORE -> ExploreScreen(viewModel)
                GenzTab.CREATE -> CreateScreen(viewModel)
                GenzTab.COMMUNITIES -> CommunitiesScreen(viewModel)
                GenzTab.NOTIFICATIONS -> NotificationsScreen(viewModel)
                GenzTab.PROFILE -> ProfileScreen(viewModel)
            }
        }
    }
}

// --- TAB 1: HOME FEED ---

@Composable
fun HomeScreen(viewModel: GenzViewModel) {
    val posts by viewModel.allPosts.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    var selectedFeedSection by remember { mutableStateOf("FOR_YOU") } // FOR_YOU, TRENDING, FOLLOWING, LOCAL

    Column(modifier = Modifier.fillMaxSize()) {
        // Futuristic Stat Header Board (Streaks & XP Levels!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberDarkCard)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = buildAnnotatedString {
                            append("GEN")
                            withStyle(style = SpanStyle(color = CyberBlue)) {
                                append("Z")
                            }
                            append(" NODE ")
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = (-0.5).sp,
                        color = Color.White
                    )
                    Text("#${currentUser?.district ?: "Patna"}", color = CyberLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                
                // Linear Level Progress Bar
                val xp = currentUser?.xp ?: 120
                val level = currentUser?.level ?: 3
                val needed = level * 400
                val progress = xp.toFloat() / needed.toFloat()

                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("LVL $level", color = CyberBlue, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(CyberBlue, CyberLime)))
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("$xp/$needed XP", color = Color.LightGray, fontSize = 9.sp)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Dynamic Streak visual indicator
            Row(
                modifier = Modifier
                    .border(1.dp, CyberPink, RoundedCornerShape(8.dp))
                    .background(Color(0x19FF2E94))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Bolt, "Streak", tint = CyberPink, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text("${currentUser?.loginStreak ?: 5}D", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Administrative fast node launcher
            IconButton(
                onClick = { viewModel.navigateTo(GenzScreen.ADMIN_PANEL) },
                modifier = Modifier
                    .background(Color(0x19FFFFFF), CircleShape)
                    .size(32.dp)
            ) {
                Icon(Icons.Default.Security, "Admin Dashboard", tint = CyberLime, modifier = Modifier.size(16.dp))
            }
        }

        // Horizontal Navigation Feed Tabs
        ScrollableTabRow(
            selectedTabIndex = when (selectedFeedSection) {
                "FOR_YOU" -> 0
                "TRENDING" -> 1
                "FOLLOWING" -> 2
                else -> 3
            },
            containerColor = CyberBlack,
            contentColor = CyberBlue,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                // Basic underline M3 indicator
            }
        ) {
            Tab(selected = selectedFeedSection == "FOR_YOU", onClick = { selectedFeedSection = "FOR_YOU" }) {
                Text("For You", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = selectedFeedSection == "TRENDING", onClick = { selectedFeedSection = "TRENDING" }) {
                Text("🔥 Trending", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = selectedFeedSection == "FOLLOWING", onClick = { selectedFeedSection = "FOLLOWING" }) {
                Text("Following", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = selectedFeedSection == "LOCAL", onClick = { selectedFeedSection = "LOCAL" }) {
                Text("📍 Local Issues", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Action hub row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x0CFFFFFF))
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { viewModel.navigateTo(GenzScreen.QUESTIONS_HUB) }) {
                Icon(Icons.Default.HelpCenter, "Questions", tint = CyberLime, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Q&A Hub Center", color = CyberLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = { viewModel.navigateTo(GenzScreen.LEADERBOARDS) }) {
                Icon(Icons.Default.Leaderboard, "Leaderboard", tint = CyberBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Civic Leaderboards", color = CyberBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Active List filtration
        val filteredList = when (selectedFeedSection) {
            "LOCAL" -> posts.filter {
                it.district.equals(currentUser?.district ?: "Patna", ignoreCase = true) ||
                        it.state.equals(currentUser?.state ?: "Bihar", ignoreCase = true)
            }
            "FOLLOWING" -> posts.take(2) // Simulate posts from followed creators
            "TRENDING" -> posts.sortedByDescending { it.likesCount + it.commentsCount }
            else -> posts // FOR_YOU is general lists
        }

        if (filteredList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Inbox, "Empty Feed", tint = Color.Gray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No posts logged in this segment.", color = Color.Gray, fontSize = 13.sp)
                    Text("Be the first to raise a discussion!", color = CyberBlue, fontSize = 11.sp, modifier = Modifier.clickable {
                        viewModel.navigateToTab(GenzTab.CREATE)
                    })
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
            ) {
                items(filteredList) { post ->
                    PostCard(post, viewModel)
                }
            }
        }
    }
}

// --- STANDARD POST DISPLAY CARD WITH EMBEDDED COMMENT ENGINE & POLL VOTES ---

@Composable
fun PostCard(post: PostEntity, viewModel: GenzViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    var isCommentsExpanded by remember { mutableStateOf(false) }
    var commentText by remember { mutableStateOf("") }
    
    // Live comments fetching based on expand state
    val commentsState = remember { mutableStateListOf<CommentEntity>() }

    // Subscribe to comments dynamically
    LaunchedEffect(isCommentsExpanded) {
        if (isCommentsExpanded) {
            viewModel.repository.getCommentsForPost(post.postId).collect { list ->
                commentsState.clear()
                commentsState.addAll(list)
            }
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Profile image bubble
            AsyncImage(
                model = post.authorPhoto,
                contentDescription = "Avatar",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.dp, CyberBlue, CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(post.authorName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("@${post.authorUsername}", color = CyberLime, fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("•", color = Color.Gray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(post.category.uppercase(), color = CyberBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            // District location node pointer
            Row(
                modifier = Modifier
                    .background(Color(0x19FFFFFF), RoundedCornerShape(4.dp))
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, "Location", tint = Color.LightGray, modifier = Modifier.size(11.dp))
                Spacer(Modifier.width(2.dp))
                Text(post.district, color = Color.LightGray, fontSize = 9.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(post.content, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)

        // IMAGE DECORATION ELEMENT
        if (!post.image.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = post.image,
                contentDescription = "Post Artwork",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0x19FFFFFF), RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }

        // POLL DECORATION ELEMENT
        if (!post.pollOptionsJson.isNullOrEmpty() && !post.pollVotesJson.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                val moshi = Moshi.Builder().build()
                val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
                val options = moshi.adapter<List<String>>(stringListType).fromJson(post.pollOptionsJson) ?: emptyList()

                val voteMapType = Types.newParameterizedType(Map::class.java, String::class.java, java.lang.Integer::class.java)
                val votes = moshi.adapter<Map<String, Int>>(voteMapType).fromJson(post.pollVotesJson) ?: emptyMap()

                val voterMapType = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
                val voters = moshi.adapter<Map<String, String>>(voterMapType).fromJson(post.votedUserIdsJson ?: "{}") ?: emptyMap()

                val userVotedOption = voters[currentUser?.userId]
                val totalVotes = votes.values.map { (it as? Number)?.toInt() ?: 0 }.sum().coerceAtLeast(1)

                options.forEach { opt ->
                    val voteCount = (votes[opt] as? Number)?.toInt() ?: 0
                    val fraction = voteCount.toFloat() / totalVotes.toFloat()
                    val percentage = (fraction * 100).toInt()
                    val hasVoted = userVotedOption != null

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x330C0E12))
                            .border(
                                1.dp,
                                if (userVotedOption == opt) CyberLime else Color(0x1AFFFFFF),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable(enabled = !hasVoted) {
                                viewModel.votePoll(post.postId, opt)
                            }
                    ) {
                        // Expansion bar animator
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .background(if (userVotedOption == opt) CyberLime.copy(alpha = 0.2f) else CyberBlue.copy(alpha = 0.1f))
                                .align(Alignment.CenterStart)
                                .padding(vertical = 12.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .align(Alignment.Center),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(opt, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                if (userVotedOption == opt) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Default.CheckCircle, "Voted", tint = CyberLime, modifier = Modifier.size(14.dp))
                                }
                            }
                            Text("$percentage%", color = CyberBlue, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                Text("Total logged votes: $totalVotes", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Interaction bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Like count
            IconButton(onClick = { viewModel.likePost(post.postId) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val isLikedByMe = currentUser?.userId?.let { uId ->
                        post.likedByUserIdsJson.contains(uId)
                    } ?: false
                    Icon(
                        imageVector = if (isLikedByMe) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLikedByMe) CyberPink else Color.LightGray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${post.likesCount}", color = Color.White, fontSize = 12.sp)
                }
            }

            // Comments expander button
            IconButton(onClick = { isCommentsExpanded = !isCommentsExpanded }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Comment,
                        contentDescription = "Comments",
                        tint = Color.LightGray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${post.commentsCount}", color = Color.White, fontSize = 12.sp)
                }
            }

            // Share action simulation
            IconButton(onClick = {
                viewModel.likePost(post.postId) // Simulate engagement
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Share, "Share", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                }
            }

            // AISummarize Thread helper button
            IconButton(
                onClick = {
                    viewModel.askAiDiscussionSummary(post.postId, post.content)
                },
                modifier = Modifier
                    .background(CyberBlue.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .height(32.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AutoAwesome, "AI Summarize", tint = CyberBlue, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SUMMARIZE THR", color = CyberBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Sub Comments Thread section Expandable drawer
        AnimatedVisibility(
            visible = isCommentsExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                HorizontalDivider(color = Color(0x19FFFFFF))
                Spacer(modifier = Modifier.height(10.dp))

                // List of sub comments
                commentsState.forEach { comment ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        AsyncImage(
                            model = comment.userPhoto,
                            contentDescription = "User",
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .border(1.dp, CyberLime, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(comment.userName, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(comment.text, color = Color.LightGray, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Input box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Post a constructive comment...", color = Color.Gray, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = Color(0x33FFFFFF)
                        ),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (commentText.isNotEmpty()) {
                                viewModel.addComment(post.postId, commentText)
                                commentText = ""
                            }
                        },
                        modifier = Modifier.background(CyberBlue, CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.Black, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

// --- TAB 2: EXPLORE PAGE WITH LOCAL ISSUES REPORTING & VOICE STAGE ---

@Composable
fun ExploreScreen(viewModel: GenzViewModel) {
    val activeRooms by viewModel.activeVoiceRooms.collectAsState()
    val issues by viewModel.allIssues.collectAsState()
    var selectedSession by remember { mutableStateOf("MUNICIPAL_ISSUES") } // MUNICIPAL_ISSUES, VOICE_ROOMS, EXPLORE_TREND DETAILS

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = if (selectedSession == "MUNICIPAL_ISSUES") 0 else if (selectedSession == "VOICE_ROOMS") 1 else 2,
            containerColor = CyberDarkCard,
            contentColor = CyberLime
        ) {
            Tab(selected = selectedSession == "MUNICIPAL_ISSUES", onClick = { selectedSession = "MUNICIPAL_ISSUES" }) {
                Text("Municipal Grievances", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedSession == "VOICE_ROOMS", onClick = { selectedSession = "VOICE_ROOMS" }) {
                Text("🔥 Audio Rooms", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedSession == "EXPLORE_TREND", onClick = { selectedSession = "EXPLORE_TREND" }) {
                Text("Trends Node", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold)
            }
        }

        when (selectedSession) {
            "MUNICIPAL_ISSUES" -> MunicipalIssuesLayout(issues, viewModel)
            "VOICE_ROOMS" -> VoiceRoomsLayout(activeRooms, viewModel)
            "EXPLORE_TREND" -> SearchTrendsLayout(viewModel)
        }
    }
}

@Composable
fun MunicipalIssuesLayout(issues: List<IssueEntity>, viewModel: GenzViewModel) {
    var isCreatingIssue by remember { mutableStateOf(false) }

    if (isCreatingIssue) {
        CreateIssueFlow(
            viewModel = viewModel,
            onClose = { isCreatingIssue = false }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("District Solutions Hub", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                
                Button(
                    onClick = { isCreatingIssue = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberLime),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, "", tint = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Report Issue", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(issues) { issue ->
                    IssueReportCard(issue, viewModel)
                }
            }
        }
    }
}

@Composable
fun IssueReportCard(issue: IssueEntity, viewModel: GenzViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val moshi = Moshi.Builder().build()
    val listType = Types.newParameterizedType(List::class.java, String::class.java)
    val supporters = moshi.adapter<List<String>>(listType).fromJson(issue.supportersJson) ?: emptyList()
    val isSupported = currentUser?.userId in supporters

    GlassCard(modifier = Modifier.fillMaxWidth().clickable { viewModel.openIssueDetails(issue.issueId) }) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            val statusColor = when (issue.status) {
                "Resolved" -> CyberLime
                "Resolving" -> CyberBlue
                "Investigating" -> CyberPurple
                else -> CyberPink
            }
            Text(
                text = issue.category.uppercase(),
                color = CyberBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            
            // Highlighted Badge status
            Row(
                modifier = Modifier
                    .border(1.dp, statusColor, RoundedCornerShape(4.dp))
                    .background(statusColor.copy(alpha = 0.15f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(issue.status.uppercase(), color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Black)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(issue.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(
            issue.description,
            color = Color.LightGray,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )

        if (!issue.image.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = issue.image,
                contentDescription = "Visual Complaint proof",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, "Coords", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("${issue.district}, ${issue.state}", color = Color.LightGray, fontSize = 11.sp)
            }

            // Upvote Support action button
            Button(
                onClick = { viewModel.supportIssue(issue.issueId) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSupported) CyberBlue else GlassWhite
                ),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Support",
                    tint = if (isSupported) Color.Black else Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${supporters.count()} SUPPORT",
                    color = if (isSupported) Color.Black else Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// --- VOICE DISCUSSION ROOM SHEETS INTERFACES ---

@Composable
fun VoiceRoomsLayout(rooms: List<VoiceRoomEntity>, viewModel: GenzViewModel) {
    var isCreatingRoom by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Jobs") }

    if (isCreatingRoom) {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = buildAnnotatedString {
                    append("Launch ")
                    append("GEN")
                    withStyle(style = SpanStyle(color = CyberBlue)) {
                        append("Z")
                    }
                    append(" Audio Stage")
                },
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("What is our discussion agenda?", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberBlue, unfocusedBorderColor = Color(0x32FFFFFF)),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text("Category Panel Selector", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Jobs", "Education", "Technology", "Business", "Current Affairs", "Local Issues").forEach { cat ->
                    CategoryChip(category = cat, isSelected = category == cat, onClick = { category = cat })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = { isCreatingRoom = false }) { Text("Cancel", color = Color.Gray) }
                Spacer(modifier = Modifier.width(10.dp))
                NeonButton(text = "Initialize Mic", onClick = {
                    if (title.isNotEmpty()) {
                        viewModel.createVoiceRoom(title, category)
                        isCreatingRoom = false
                    }
                }, glowColor = CyberLime)
            }
        }
    } else {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Youth Voice Audio Stages", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { isCreatingRoom = true }) {
                    Icon(Icons.Default.Mic, "Create Stage", tint = CyberLime, modifier = Modifier.size(28.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (rooms.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("No live discussions. Tap mic above to start one!", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(rooms) { room ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(CyberPink)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("LIVE STAGE", color = CyberPink, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                            Text(room.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                            Text("Host Node: ${room.hostName}", color = Color.LightGray, fontSize = 12.sp)

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Headset, "Listeners", tint = CyberBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${room.membersCount} listening", color = CyberBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { viewModel.joinVoiceRoom(room.roomId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberLime),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("TUNE IN", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TRENDS SEARCH NODE TAB ---

@Composable
fun SearchTrendsLayout(viewModel: GenzViewModel) {
    val searchTerms = listOf("#CleanBaileyRoad", "#GovTechInternship", "StartupBihar", "KankarbaghHospitals", "DwarkaParks")
    val trends = listOf(
        TrendNode("Patna Drainage Plan", "Civic Insight Action pending in Patna Community.", 320),
        TrendNode("NIT Computer Eng.", "12 scholarship slots sharing in Delhi Union.", 280),
        TrendNode("Mumbai Waste Vigil", "Composting drive charts updated in Mumbai.", 420)
    )

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Trending Hashtags & Nodes", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(searchTerms) { hashtag ->
                Box(
                    modifier = Modifier
                        .clickable {}
                        .border(1.dp, CyberBlue, RoundedCornerShape(16.dp))
                        .background(CyberBlue.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(hashtag, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Trending Community Actions", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        trends.forEach { node ->
            GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TrendingUp, "Up", tint = CyberLime, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(node.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(node.desc, color = Color.LightGray, fontSize = 11.sp)
                    }
                    Text("${node.volunteersCount} Active", color = CyberLime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // AI Community insights section!
        GlassCard(modifier = Modifier.fillMaxWidth(), borderGlow = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, "Insights", tint = CyberBlue, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI COMMUNITY TOPIC INSIGHTS", color = CyberBlue, fontSize = 12.sp, fontWeight = FontWeight.Black)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Our Gemini AI scans community reports continuously. Right now, garbage disposal sorting is the #1 trending collective issue on the platform dynamically.",
                color = Color.White,
                fontSize = 11.sp
            )
        }
    }
}

data class TrendNode(val title: String, val desc: String, val volunteersCount: Int)

// --- TAB 3: CREATE SCREEN WITH GEMINI WRITING ASSISTANT ---

@Composable
fun CreateScreen(viewModel: GenzViewModel) {
    var content by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Jobs") }
    var pointsText by remember { mutableStateOf("") }
    var assistantTone by remember { mutableStateOf("Inspiring") } // Inspiring, Decisive, Sarcastic, Professional
    var isQuestion by remember { mutableStateOf(false) }
    var pollOption1 by remember { mutableStateOf("") }
    var pollOption2 by remember { mutableStateOf("") }
    
    val aiResult by viewModel.aiResultText.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val warning by viewModel.moderationWarning.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("CREATE SOCIAL NETWORK POST", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(10.dp))

        // AISubmit writing helper
        GlassCard(modifier = Modifier.fillMaxWidth(), borderGlow = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, "Writing Assistant", tint = CyberBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("GEMINI WRITING ASSISTANT", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = pointsText,
                onValueChange = { pointsText = it },
                placeholder = { Text("What bullet points do we want to structure...", color = Color.Gray, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberBlue, unfocusedBorderColor = Color(0x32FFFFFF)),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tone chip selector
                Row(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Inspiring", "Decisive", "Sarcastic", "Professional").forEach { t ->
                        Box(
                            modifier = Modifier
                                .clickable { assistantTone = t }
                                .border(1.dp, if (assistantTone == t) CyberLime else Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                .background(if (assistantTone == t) CyberLime.copy(alpha = 0.1f) else Color.Transparent)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(t, color = if (assistantTone == t) CyberLime else Color.White, fontSize = 10.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                
                Button(
                    onClick = {
                        if (pointsText.isNotEmpty()) {
                            viewModel.askAiWritingAssistant(pointsText, selectedCategory, assistantTone)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue)
                ) {
                    if (isAiLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.Black)
                    } else {
                        Text("GENERATE", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Generated output display box
            if (!aiResult.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F1218))
                        .border(1.dp, CyberLime, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(aiResult!!, color = Color.White, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(onClick = { viewModel.clearAiResult() }) { Text("Clear", color = Color.Gray, fontSize = 10.sp) }
                            Button(
                                onClick = {
                                    content = aiResult!!
                                    viewModel.clearAiResult()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberLime)
                            ) {
                                Text("COPY TO TEXTBOX", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main manual textbox
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            placeholder = { Text("What civic proposal / tech article is on your mind today...", color = Color.Gray) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberPink,
                unfocusedBorderColor = Color(0x33FFFFFF),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .testTag("post_content_input"),
            maxLines = 10
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Is it a Q&A Question toggler
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isQuestion = !isQuestion }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isQuestion,
                onCheckedChange = { isQuestion = it },
                colors = CheckboxDefaults.colors(checkedColor = CyberBlue)
            )
            Text("Publish inside Question Q&A Hub segment", color = Color.White, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Optional list elements for Polls Options
        Text("Create Interactive Poll (Optional Options)", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = pollOption1,
                onValueChange = { pollOption1 = it },
                placeholder = { Text("Yes / Option 1", color = Color.Gray, fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberBlue, unfocusedBorderColor = Color(0x32FFFFFF)),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = pollOption2,
                onValueChange = { pollOption2 = it },
                placeholder = { Text("No / Option 2", color = Color.Gray, fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberBlue, unfocusedBorderColor = Color(0x32FFFFFF)),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Select Category Focus", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Jobs", "Education", "Technology", "Governance", "Business", "Startup", "Local Issues", "Environment", "Healthcare").forEach { category ->
                CategoryChip(category = category, isSelected = selectedCategory == category, onClick = { selectedCategory = category })
            }
        }

        // AISensitive Warning bar
        if (!warning.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x33FF2E94))
                    .border(1.dp, CyberPink, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Warning, "Flagged", tint = CyberPink)
                Spacer(modifier = Modifier.width(8.dp))
                Text(warning!!, color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = { viewModel.clearModerationWarning() }) { Icon(Icons.Default.Close, "Dismiss", tint = Color.White) }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        NeonButton(
            text = if (isQuestion) "Publish Question" else "Publish Post Node",
            onClick = {
                if (content.isNotEmpty()) {
                    val pollOptions = if (pollOption1.isNotEmpty() && pollOption2.isNotEmpty()) listOf(pollOption1, pollOption2) else null
                    viewModel.createNewPost(content, selectedCategory, isQuestion, pollOptions)
                }
            },
            glowColor = CyberPink,
            modifier = Modifier.fillMaxWidth(),
            testTag = "submit_post_button"
        )
    }
}

// --- SUB CREATOR FLOW FOR REPORTING CIVIC ISSUES GRACEFULLY ---

@Composable
fun CreateIssueFlow(viewModel: GenzViewModel, onClose: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Road problems") }
    var imageTemplateUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1515162305285-0293e4767cc2") } // Default asphalt pothole placeholder
    val latState = remember { mutableStateOf(25.5942) }
    val lngState = remember { mutableStateOf(85.1378) }

    val issuesCategories = listOf("Road problems", "Water problems", "Electricity issues", "School issues", "Hospital issues", "Public complaints")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("File Municipal Incident", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Cancel", tint = Color.LightGray) }
        }

        Spacer(modifier = Modifier.height(10.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("What infrastructure element is broken?", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberBlue, unfocusedBorderColor = Color(0x32FFFFFF)),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Describe details of the location & civic threat...", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberBlue, unfocusedBorderColor = Color(0x32FFFFFF)),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text("Select Complaint Category", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                issuesCategories.forEach { cat ->
                    CategoryChip(category = cat, isSelected = category == cat, onClick = { category = cat })
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Select Visual Evidence Photo template", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Pothole template card option
            ImageOptionSelector(
                label = "Road",
                url = "https://images.unsplash.com/photo-1515162305285-0293e4767cc2",
                selectedUrl = imageTemplateUrl,
                onSelect = { imageTemplateUrl = it }
            )
            // Water dump template option
            ImageOptionSelector(
                label = "Water Trash",
                url = "https://images.unsplash.com/photo-1611284446314-60a58ac0deb9",
                selectedUrl = imageTemplateUrl,
                onSelect = { imageTemplateUrl = it }
            )
            // Broken lights option
            ImageOptionSelector(
                label = "Transit",
                url = "https://images.unsplash.com/photo-1594818856205-502aab3540ce",
                selectedUrl = imageTemplateUrl,
                onSelect = { imageTemplateUrl = it }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Set Pinpoint GPS Coordinates Hub", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        
        LocationRadarPinpoint(latState = latState, lngState = lngState)

        Spacer(modifier = Modifier.height(24.dp))

        NeonButton(
            text = "File Official Municipal Complaint",
            onClick = {
                if (title.isNotEmpty() && description.isNotEmpty()) {
                    viewModel.createNewIssue(title, description, category, imageTemplateUrl, latState.value, lngState.value)
                    onClose()
                }
            },
            glowColor = CyberLime,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ImageOptionSelector(label: String, url: String, selectedUrl: String, onSelect: (String) -> Unit) {
    val isSelected = url == selectedUrl
    Box(
        modifier = Modifier
            .size(90.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onSelect(url) }
            .border(2.dp, if (isSelected) CyberLime else Color.Transparent, RoundedCornerShape(8.dp))
    ) {
        AsyncImage(
            model = url,
            contentDescription = label,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xCC000000))
                .padding(vertical = 2.dp)
        ) {
            Text(label, color = Color.White, fontSize = 9.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

// --- TAB 4: COMMUNITIES & SECURE DISTRICT CHATS ---

@Composable
fun CommunitiesScreen(viewModel: GenzViewModel) {
    val communities by viewModel.allCommunities.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("District Connected Networks", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
        Text("Auto assigned and verified community modules based on district", color = Color.Gray, fontSize = 11.sp)

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            items(communities) { comm ->
                val alreadyJoined = currentUser?.userId?.let { uId ->
                    comm.joinedUserIdsJson.contains(uId)
                } ?: false

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(comm.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        if (comm.isOfficial) {
                            Box(
                                modifier = Modifier
                                    .background(CyberLime.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                    .border(1.dp, CyberLime, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("OFFICIAL", color = CyberLime, fontSize = 8.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(comm.description, color = Color.LightGray, fontSize = 11.sp, lineHeight = 16.sp)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${comm.membersCount} Verified Members", color = CyberBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                        Row {
                            if (!alreadyJoined) {
                                Button(
                                    onClick = {
                                        viewModel.joinCommunity(comm.communityId)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF)),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("JOIN NODE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }

                            Button(
                                onClick = {
                                    viewModel.openCommunityChat(comm.communityId, comm.name)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Forum, "", tint = Color.Black, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("OPEN CHAT", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 5: NOTIFICATIONS SCREEN FOR HISTORY TRAILING ---

@Composable
fun NotificationsScreen(viewModel: GenzViewModel) {
    val items by viewModel.notifications.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Incident & Action Alerts", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(12.dp))

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No incident flags active in this sector.", color = Color.Gray, fontSize = 12.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items) { item ->
                    val color = when (item.category) {
                        "Achievement" -> CyberLime
                        "Badge" -> CyberPurple
                        "Streak Alert" -> CyberPink
                        "Chat" -> CyberBlue
                        else -> Color.White
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(item.content, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 6: PROFILE & BADGES VIEW ---

@Composable
fun ProfileScreen(viewModel: GenzViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val posts by viewModel.allPosts.collectAsState()

    val myPosts = posts.filter { it.userId == user?.userId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .border(2.dp, Brush.horizontalGradient(listOf(CyberBlue, CyberLime)), CircleShape)
        ) {
            AsyncImage(
                model = user?.photo ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb",
                contentDescription = "My profile picture",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(user?.name ?: "Noble Citizen", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("@${user?.username ?: "citizen_test"}", color = CyberLime, fontSize = 13.sp)

        Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, "Local", tint = Color.LightGray, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(2.dp))
            Text("${user?.district ?: "Patna"}, ${user?.state ?: "Bihar"}", color = Color.LightGray, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Large Impact Score display!
        GlassCard(modifier = Modifier.fillMaxWidth(), borderGlow = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("CIVIC IMPACT SCORE", color = CyberBlue, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Text("${user?.impactScore ?: 250}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                }
                
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color(0x33FFFFFF)))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("LEVEL MULTIPLIER", color = CyberLime, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Text("Level ${user?.level ?: 3}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Badges Achievements Shelf
        Text("Verified Civic Badges Awards", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(8.dp))

        val badgeList = user?.badgesJson?.let {
            it.removeSurrounding("[", "]").split(",").map { it.trim().replace("\"", "") }.filter { it.isNotEmpty() }
        } ?: emptyList()

        if (badgeList.isEmpty()) {
            Text("Complete actions (local posts, reports) to unlock badges!", color = Color.Gray, fontSize = 11.sp)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                badgeList.forEach { badge ->
                    val color = when (badge) {
                        "Community Helper" -> CyberLime
                        "Debate Champion" -> CyberBlue
                        "Issue Reporter" -> CyberPink
                        else -> CyberPurple
                    }

                    Box(
                        modifier = Modifier
                            .border(1.dp, color, RoundedCornerShape(10.dp))
                            .background(color.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(badge, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("My Published Proposals (${myPosts.size})", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(8.dp))

        myPosts.forEach { post ->
            PostCard(post = post, viewModel = viewModel)
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))
        
        NeonButton(
            text = "Disconnect Session",
            onClick = { viewModel.navigateTo(GenzScreen.LOGIN) },
            glowColor = CyberPink,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// --- CHAT DETAILS SCREEN FOR COMMUNITY GROUP & PRIVATE DISCUSSIONS ---

@Composable
fun ChatDetailScreen(viewModel: GenzViewModel) {
    val partnerId by viewModel.chatPartnerId.collectAsState()
    val partnerName by viewModel.chatPartnerName.collectAsState()
    val roomType by viewModel.chatRoomType.collectAsState()
    var messageText by remember { mutableStateOf("") }
    val chatsState = remember { mutableStateListOf<ChatMessageEntity>() }

    // Subscribe to chat streams reactively
    LaunchedEffect(partnerId) {
        if (partnerId != null) {
            viewModel.repository.getChatHistory(roomType, partnerId!!).collect { list ->
                chatsState.clear()
                chatsState.addAll(list)
            }
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberDarkCard)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(GenzScreen.MAIN_TAB_NAV) }) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(partnerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(roomType.uppercase() + " DISCUSSION CHANNEL", color = CyberLime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberBlack)
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chatsState) { chat ->
                    val isMe = chat.senderId == viewModel.currentUserId.value
                    val alignment = if (isMe) Alignment.End else Alignment.Start
                    val bg = if (isMe) CyberBlue.copy(alpha = 0.2f) else GlassWhite
                    val stroke = if (isMe) CyberBlue else Color(0x33FFFFFF)

                    Column(modifier = Modifier.fillMaxWidth().align(alignment), horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isMe) {
                                AsyncImage(
                                    chat.senderPhoto,
                                    "Sender avatar",
                                    modifier = Modifier.size(20.dp).clip(CircleShape).border(1.dp, CyberBlue, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(chat.senderName, color = CyberLime, fontSize = 10.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clickable {
                                    viewModel.addReaction(chat.messageId, "👍")
                                }
                                .padding(vertical = 2.dp)
                                .border(1.dp, stroke, RoundedCornerShape(12.dp))
                                .background(bg, RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(chat.message, color = Color.White, fontSize = 12.sp)
                                // Show message reactions if any
                                if (chat.reactionsJson.length > 5) {
                                    Text("👍", modifier = Modifier.padding(top = 4.dp), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberDarkCard)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Compile secure message...", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberLime),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                IconButton(
                    onClick = {
                        if (messageText.isNotEmpty()) {
                            viewModel.sendChat(messageText)
                            messageText = ""
                        }
                    },
                    modifier = Modifier.background(CyberLime, CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.Black)
                }
            }
        }
    }
}

// --- VOICE ROOM ACTIVE CONSOLE PANEL STAGES ---

@Composable
fun VoiceRoomActiveScreen(viewModel: GenzViewModel) {
    val rooms by viewModel.activeVoiceRooms.collectAsState()
    val activeRoomId by viewModel.activeVoiceRoomId.collectAsState()
    val currentRoom = rooms.find { it.roomId == activeRoomId }

    // Infinite Ring Pulse Animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radius"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .border(1.dp, CyberPink, RoundedCornerShape(8.dp))
                    .background(Color(0x19FF2E94))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("DISCUSSION LIVE", color = CyberPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                currentRoom?.title ?: "Cyber National Roundtable Panel",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Pulsing Host Microphone avatar element
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(150.dp)) {
                // Expanding radial halo
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(CyberLime.copy(alpha = 0.1f))
                        .border(1.dp, CyberLime, CircleShape)
                )

                // Main logo bubble
                AsyncImage(
                    model = currentRoom?.hostPhoto ?: "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6",
                    contentDescription = "Speaker profile",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(2.dp, CyberLime, CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(currentRoom?.hostName ?: "Host Speaker", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("Active Speaker mic is streaming live...", color = CyberLime, fontSize = 11.sp)

            Spacer(modifier = Modifier.height(40.dp))

            // Action triggers
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = { /* Toggle Mic */ },
                    modifier = Modifier.background(Color(0x33FFFFFF), CircleShape).size(48.dp)
                ) {
                    Icon(Icons.Default.Mic, "Mute", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(20.dp))
                IconButton(
                    onClick = { viewModel.leaveVoiceRoom() },
                    modifier = Modifier.background(CyberPink, CircleShape).size(48.dp)
                ) {
                    Icon(Icons.Default.CallEnd, "Leave Room", tint = Color.White)
                }
            }
        }
    }
}

// --- INCIDENT REPORT CHRONIQUE DETAILS LAYOUT ---

@Composable
fun IssueDetailScreen(viewModel: GenzViewModel) {
    val issues by viewModel.allIssues.collectAsState()
    val activeId by viewModel.selectedIssueId.collectAsState()
    val currentIssue = issues.find { it.issueId == activeId }
    val currentUser by viewModel.currentUser.collectAsState()

    val moshi = Moshi.Builder().build()
    val listType = Types.newParameterizedType(List::class.java, String::class.java)
    val supporters = currentIssue?.supportersJson?.let { moshi.adapter<List<String>>(listType).fromJson(it) } ?: emptyList()
    val isSupported = currentUser?.userId in supporters

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberDarkCard)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateToTab(GenzTab.EXPLORE) }) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("Grievance Incident File", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    ) { innerPadding ->
        if (currentIssue != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CyberBlack)
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(currentIssue.category.uppercase(), color = CyberLime, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    val statusColor = if (currentIssue.status == "Resolved") CyberLime else CyberPink
                    Text("STATUS: ${currentIssue.status.uppercase()}", color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Black)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(currentIssue.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("Reported by ${currentIssue.creatorName} • Patna", color = Color.Gray, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(14.dp))

                if (!currentIssue.image.isNullOrEmpty()) {
                    AsyncImage(
                        model = currentIssue.image,
                        contentDescription = "Visual Complaint proof",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }

                Text(currentIssue.description, color = Color.LightGray, fontSize = 14.sp, lineHeight = 20.sp)

                Spacer(modifier = Modifier.height(20.dp))

                // GPS Coordinate box
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("GPS TELEMETRY BLOCK", color = CyberBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("LATITUDE: ${currentIssue.locationLat}", color = Color.White, fontSize = 12.sp)
                    Text("LONGITUDE: ${currentIssue.locationLng}", color = Color.White, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.supportIssue(currentIssue.issueId) },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isSupported) CyberLime else Color(0x33FFFFFF)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Support",
                        tint = if (isSupported) Color.Black else Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSupported) "SUPPORT ACTIVE (UPVOTED)" else "UPVOTE MUNICIPAL SUPPORT",
                        color = if (isSupported) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// --- QUESTIONS HUB CENTER Q&A PORTALS ---

@Composable
fun QuestionsHubScreen(viewModel: GenzViewModel) {
    val questions by viewModel.questionsHubPosts.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberDarkCard)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateToTab(GenzTab.HOME) }) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("Q&A Hub Center", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberBlack)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text("Civic Queries & Answers Exchange", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Vote or give professional responses on district inquiries", color = Color.Gray, fontSize = 11.sp)

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(questions) { post ->
                    PostCard(post = post, viewModel = viewModel)
                }
            }
        }
    }
}

// --- CIVIC ACHIEVEMENTS LEADERBOARDS ---

@Composable
fun LeaderboardsScreen(viewModel: GenzViewModel) {
    val users by viewModel.leaderboardUsers.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberDarkCard)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateToTab(GenzTab.HOME) }) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("Civic Leaderboard Node", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberBlack)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text("National Top Contributors", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Score dynamically computed based on helpful post counts and completed issues", color = Color.Gray, fontSize = 11.sp)

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(users.sortedByDescending { it.impactScore }) { user ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "#${users.indexOf(user) + 1}",
                                color = CyberLime,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.width(36.dp)
                            )
                            AsyncImage(
                                model = user.photo,
                                contentDescription = "",
                                modifier = Modifier.size(36.dp).clip(CircleShape).border(1.dp, CyberBlue, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("@${user.username} • Level ${user.level}", color = Color.LightGray, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${user.impactScore}", color = CyberLime, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                Text("IMPACT", color = Color.Gray, fontSize = 8.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 7: ADMINISTRATIVE MODERATORS CONTROL FOR PLATFORM GOVERNANCE ---

@Composable
fun AdminPanelScreen(viewModel: GenzViewModel) {
    val posts by viewModel.allPosts.collectAsState()
    val issues by viewModel.allIssues.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberDarkCard)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateToTab(GenzTab.HOME) }) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("Moderator Command Panel", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberBlack)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text("Platform Operation Metrics", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            // Stats grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.weight(1f).background(Color(0x19FFFFFF), RoundedCornerShape(8.dp)).padding(10.dp)) {
                    Column {
                        Text("DAU RETENTION", color = CyberBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("92.4%", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                }
                Box(modifier = Modifier.weight(1f).background(Color(0x19FFFFFF), RoundedCornerShape(8.dp)).padding(10.dp)) {
                    Column {
                        Text("ACTIVE POSTS", color = CyberLime, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${posts.size}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                }
                Box(modifier = Modifier.weight(1f).background(Color(0x19FFFFFF), RoundedCornerShape(8.dp)).padding(10.dp)) {
                    Column {
                        Text("RESOLVED GR.", color = CyberPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        val resolved = issues.count { it.status == "Resolved" }
                        Text("$resolved / ${issues.size}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Interactive Creator Moderation Queue", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            posts.forEach { post ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x0CFFFFFF), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("@${post.authorUsername}", color = CyberLime, fontSize = 12.sp)
                        Text(post.content, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = { viewModel.adminDeletePost(post.postId) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPink),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text("DELETE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Resolve Grievance Dashboard Queue", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            issues.forEach { issue ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x0CFFFFFF), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(issue.title, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Current status: ${issue.status}", color = CyberBlue, fontSize = 10.sp)
                    }

                    // Status toggler
                    if (issue.status != "Resolved") {
                        Button(
                            onClick = { viewModel.adminUpdateIssue(issue.issueId, "Resolved") },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberLime),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text("RESOLVE", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.adminUpdateIssue(issue.issueId, "Reported") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text("RE-OPEN", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

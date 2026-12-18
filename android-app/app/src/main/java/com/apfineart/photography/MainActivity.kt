package com.apfineart.photography

import android.app.Activity
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apfineart.photography.ui.components.*
import com.apfineart.photography.ui.screens.*
import com.apfineart.photography.ui.theme.*
import com.apfineart.photography.viewmodel.StudioViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val store = remember { AppearanceStore(context) }
            var appearance by remember { mutableStateOf(store.load()) }

            APFineArtTheme(settings = appearance) {
                APFineArtApp(
                    appearance = appearance,
                    onUpdateAppearance = { updated ->
                        appearance = updated
                        store.save(updated)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun APFineArtApp(
    appearance: AppearanceSettings,
    onUpdateAppearance: (AppearanceSettings) -> Unit,
    vm: StudioViewModel = viewModel()
) {
    val context = LocalContext.current
    val p = LocalStudioPalette.current
    val user by vm.user.collectAsState()
    val toastMsg by vm.toastMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableIntStateOf(0) }
    var showAccountSheet by remember { mutableStateOf(false) }
    var showCustomizerSheet by remember { mutableStateOf(false) }

    LaunchedEffect(toastMsg) {
        toastMsg?.let {
            snackbarHostState.showSnackbar(it)
            vm.consumeToast()
        }
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val token = account?.idToken
                if (token != null) {
                    vm.signInWithGoogleToken(token)
                } else {
                    vm.showToast("Google Sign-In needs Firebase Web Client ID")
                }
            } catch (e: Exception) {
                vm.showToast("Google Sign-In error: ${e.localizedMessage}")
            }
        }
    }

    fun triggerGoogleSignIn() {
        if (!vm.isFirebaseReady || BuildConfig.GOOGLE_WEB_CLIENT_ID.startsWith("YOUR_")) {
            showAccountSheet = true
            return
        }
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .requestEmail()
            .build()
        val client = GoogleSignIn.getClient(context, gso)
        googleSignInLauncher.launch(client.signInIntent)
    }

    // Thin crisp Outlined icons matching HAZEE Glass Studio
    val navItems = remember(user?.isAdmin, vm.isFirebaseReady) {
        buildList {
            add(PillNavItem(0, "Book", Icons.Outlined.PhotoCamera))
            add(PillNavItem(1, "Prints", Icons.Outlined.Collections))
            add(PillNavItem(2, "Gallery", Icons.Outlined.FavoriteBorder))
            add(PillNavItem(3, "Orders", Icons.Outlined.ReceiptLong))
            if (user?.isAdmin == true || !vm.isFirebaseReady) {
                add(PillNavItem(4, "Admin", Icons.Outlined.Tune))
            }
        }
    }

    // Animated specular sweep inside the curved top header
    val headerAnim = rememberInfiniteTransition(label = "header_light")
    val lightShift by headerAnim.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "header_shift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.bgSecondary, p.bg)))
    ) {
        // Floating Ambient Glow Orbs Layer
        AmbientGlowLayer()

        Column(modifier = Modifier.fillMaxSize()) {
            // HAZEE × One UI Curved Luxury Header (bottom corners 30dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp),
                        ambientColor = p.accent.copy(alpha = 0.25f)
                    )
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(p.headerBrush)
            ) {
                // Animated soft radial studio highlight inside header
                Canvas(modifier = Modifier.matchParentSize()) {
                    val center = Offset(size.width * lightShift, size.height * 0.2f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(p.accentLight.copy(alpha = 0.22f), Color.Transparent),
                            center = center,
                            radius = size.width * 0.6f
                        ),
                        radius = size.width * 0.6f,
                        center = center
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 18.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ap_logo),
                            contentDescription = "A&P Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(1.3.dp, p.accentLight, CircleShape)
                        )
                        Column {
                            Text(
                                "A&P Fine Art",
                                color = p.headerInk,
                                fontFamily = FontFamily.Serif,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.3.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (vm.isFirebaseReady) EmeraldSuccess else p.accentLight)
                                )
                                Text(
                                    if (vm.isFirebaseReady) "Live Sync • ${appearance.theme.label}" else "Preview • ${appearance.theme.label}",
                                    color = p.headerInk.copy(alpha = 0.72f),
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 1-Tap Appearance Customizer Pill Button
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, p.accentLight.copy(alpha = 0.55f), CircleShape)
                                .bouncyClickable { showCustomizerSheet = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "Customize UI",
                                tint = p.accentLight,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Account Pill
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, p.accentLight.copy(alpha = 0.55f), RoundedCornerShape(50))
                                .bouncyClickable {
                                    if (user == null) triggerGoogleSignIn() else showAccountSheet = true
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (user?.isAdmin == true) Icons.Outlined.Verified else Icons.Outlined.PersonOutline,
                                contentDescription = "Account",
                                tint = p.accentLight,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = when {
                                    user == null -> "Sign In"
                                    user?.isAdmin == true -> "Admin"
                                    else -> user?.displayName?.substringBefore(" ") ?: "Me"
                                },
                                color = p.headerInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // HAZEE-style Glass View Enter Transition (smooth vertical float + fade)
            AnimatedContent(
                targetState = activeTab,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    (fadeIn(tween(340)) +
                        slideInVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { 26 })
                        .togetherWith(fadeOut(tween(180)))
                },
                label = "glass_view_transition"
            ) { tab ->
                when (tab) {
                    0 -> BookingHomeScreen(vm)
                    1 -> PrintStoreScreen(vm)
                    2 -> PrivateGalleryScreen(vm)
                    3 -> MyOrdersScreen(vm)
                    4 -> AdminDashboardScreen(vm)
                }
            }
        }

        // Floating Pill Toast positioned cleanly above the sliding pill bottom bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 92.dp, start = 18.dp, end = 18.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = p.accent,
                contentColor = p.onAccent,
                shape = RoundedCornerShape(50)
            )
        }

        // TRUE HAZEE × One UI 9.5 Physically-Sliding Single Pill Glass Bottom Bar
        OneUiFloatingPillBottomBar(
            items = navItems,
            selectedIndex = activeTab,
            onSelect = { activeTab = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Appearance Customizer Bottom Sheet (5 Themes + Glass + Corners + Ambient Orbs)
    if (showCustomizerSheet) {
        AppearanceCustomizerSheet(
            settings = appearance,
            onUpdate = onUpdateAppearance,
            onDismiss = { showCustomizerSheet = false }
        )
    }

    // Account Bottom Sheet
    if (showAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSheet = false },
            containerColor = p.surface,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (user != null) {
                    StudioEyebrow(if (user?.isAdmin == true) "Studio Admin Access" else "Client Account")
                    Text(user?.displayName.orEmpty(), style = MaterialTheme.typography.headlineMedium)
                    Text(user?.email.orEmpty(), color = p.accent, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    OneUiOutlinePillButton(
                        text = "Customize App Theme & Glass",
                        icon = Icons.Outlined.Palette,
                        onClick = {
                            showAccountSheet = false
                            showCustomizerSheet = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OneUiOutlinePillButton(
                        text = "Sign Out",
                        icon = Icons.Outlined.Logout,
                        accent = RoseDanger,
                        onClick = {
                            vm.signOut()
                            if (activeTab == 4) activeTab = 0
                            showAccountSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    StudioEyebrow("Google Account")
                    Text("Sign in to A&P Fine Art", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Sync your shoot bookings, bank slips & album selections live.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OneUiGoldButton(
                        text = "Continue as Client (Preview)",
                        onClick = {
                            vm.signInDemo(asAdmin = false)
                            showAccountSheet = false
                        }
                    )
                    OneUiOutlinePillButton(
                        text = "Continue as Studio Admin",
                        onClick = {
                            vm.signInDemo(asAdmin = true)
                            activeTab = 4
                            showAccountSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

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
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
            APFineArtTheme {
                APFineArtApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun APFineArtApp(vm: StudioViewModel = viewModel()) {
    val context = LocalContext.current
    val user by vm.user.collectAsState()
    val toastMsg by vm.toastMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableIntStateOf(0) }
    var showAccountSheet by remember { mutableStateOf(false) }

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

    val navItems = remember(user?.isAdmin, vm.isFirebaseReady) {
        buildList {
            add(PillNavItem(0, "Book", Icons.Rounded.CameraAlt))
            add(PillNavItem(1, "Prints", Icons.Rounded.PhotoLibrary))
            add(PillNavItem(2, "Gallery", Icons.Rounded.Favorite))
            add(PillNavItem(3, "Orders", Icons.Rounded.ReceiptLong))
            if (user?.isAdmin == true || !vm.isFirebaseReady) {
                add(PillNavItem(4, "Admin", Icons.Rounded.AutoAwesome))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF100F14), ObsidianBlack, Color(0xFF050507))
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // One UI 9.5 Spacious Translucent Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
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
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.2.dp, RimLightGold, CircleShape)
                    )
                    Column {
                        Text(
                            "A&P FINE ART",
                            color = IvoryWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.8.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (vm.isFirebaseReady) EmeraldSuccess else RimLightGold)
                            )
                            Text(
                                if (vm.isFirebaseReady) "Live Real-Time Sync" else "Preview Mode",
                                color = if (vm.isFirebaseReady) EmeraldSuccess else RimLightGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Floating Account Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(CardElevated)
                        .border(1.dp, GoldBorderSubtle, RoundedCornerShape(50))
                        .bouncyClickable {
                            if (user == null) triggerGoogleSignIn() else showAccountSheet = true
                        }
                        .padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (user?.isAdmin == true) Icons.Rounded.Verified else Icons.Rounded.AccountCircle,
                        contentDescription = "Account",
                        tint = RimLightGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when {
                            user == null -> "Sign In"
                            user?.isAdmin == true -> "Admin"
                            else -> user?.displayName?.substringBefore(" ") ?: "Account"
                        },
                        color = IvoryWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Smooth Spring Animated Screen Switcher
            AnimatedContent(
                targetState = activeTab,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                        slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { it / 8 * direction } +
                        scaleIn(initialScale = 0.97f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                        .togetherWith(
                            fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
                                slideOutHorizontally(spring(stiffness = Spring.StiffnessMedium)) { -it / 10 * direction }
                        )
                },
                label = "screen_transition"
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

        // Snackbar positioned cleanly above the floating pill bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = CardElevated,
                contentColor = RimLightGold,
                shape = RoundedCornerShape(18.dp)
            )
        }

        // One UI 9.5 Floating Frosted Pill Bottom Bar
        OneUiFloatingPillBottomBar(
            items = navItems,
            selectedIndex = activeTab,
            onSelect = { activeTab = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // One UI Account & Sign-In Bottom Sheet
    if (showAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSheet = false },
            containerColor = CharcoalSurface,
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
                    Text(user?.displayName.orEmpty(), style = MaterialTheme.typography.headlineMedium)
                    Text(user?.email.orEmpty(), color = RimLightGold, fontSize = 13.sp)
                    OneUiStatusPill(if (user?.isAdmin == true) "Studio Admin Access" else "Client Account")
                    Spacer(Modifier.height(6.dp))
                    OneUiOutlinePillButton(
                        text = "Sign Out",
                        icon = Icons.Rounded.Logout,
                        accent = RoseDanger,
                        onClick = {
                            vm.signOut()
                            if (activeTab == 4) activeTab = 0
                            showAccountSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text("Sign in to A&P Fine Art", style = MaterialTheme.typography.headlineMedium, color = RimLightGold)
                    Text(
                        "Sync your shoot bookings, bank slips & album selections in real time.",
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

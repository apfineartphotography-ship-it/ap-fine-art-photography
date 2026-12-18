package com.apfineart.photography

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apfineart.photography.ui.screens.*
import com.apfineart.photography.ui.theme.*
import com.apfineart.photography.viewmodel.StudioViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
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
    var showDemoLoginDialog by remember { mutableStateOf(false) }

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
                    vm.showToast("Google Sign-In needs your Firebase Web Client ID in build.gradle.kts")
                }
            } catch (e: Exception) {
                vm.showToast("Google Sign-In error: ${e.localizedMessage}")
            }
        }
    }

    fun triggerGoogleSignIn() {
        if (!vm.isFirebaseReady || BuildConfig.GOOGLE_WEB_CLIENT_ID.startsWith("YOUR_")) {
            showDemoLoginDialog = true
            return
        }
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .requestEmail()
            .build()
        val client = GoogleSignIn.getClient(context, gso)
        googleSignInLauncher.launch(client.signInIntent)
    }

    Scaffold(
        containerColor = ObsidianBlack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CharcoalSurface,
                    titleContentColor = IvoryWhite
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.ap_logo),
                            contentDescription = "A&P Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.dp, AntiqueGold, CircleShape)
                        )
                        Column {
                            Text("A&P FINE ART", fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                            Text(
                                if (vm.isFirebaseReady) "Framing Timeless Stories • Live" else "Framing Timeless Stories • Preview",
                                color = if (vm.isFirebaseReady) EmeraldSuccess else RimLightGold,
                                fontSize = 10.sp
                            )
                        }
                    }
                },
                actions = {
                    if (user == null) {
                        TextButton(onClick = { triggerGoogleSignIn() }) {
                            Text("Google Sign In", color = RimLightGold, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        TextButton(onClick = { vm.signOut() }) {
                            Text(
                                "${if (user?.isAdmin == true) "✦ Admin" else "Client"} • Logout",
                                color = RimLightGold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = CharcoalSurface) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.PhotoCamera, contentDescription = "Book") },
                    label = { Text("Book", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.Collections, contentDescription = "Prints") },
                    label = { Text("Prints", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Gallery") },
                    label = { Text("Gallery", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Orders") },
                    label = { Text("Orders", fontSize = 10.sp) }
                )
                if (user?.isAdmin == true || !vm.isFirebaseReady) {
                    NavigationBarItem(
                        selected = activeTab == 4,
                        onClick = { activeTab = 4 },
                        icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin") },
                        label = { Text("Admin", fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (activeTab) {
                0 -> BookingHomeScreen(vm)
                1 -> PrintStoreScreen(vm)
                2 -> PrivateGalleryScreen(vm)
                3 -> MyOrdersScreen(vm)
                4 -> AdminDashboardScreen(vm)
            }
        }
    }

    if (showDemoLoginDialog) {
        AlertDialog(
            onDismissRequest = { showDemoLoginDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("Google Sign-In (Preview Mode)", color = RimLightGold) },
            text = {
                Text(
                    "Once you add google-services.json and your Web Client ID, this opens real Google Sign-In. Pick a role to test now:",
                    color = SilverMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.signInDemo(asAdmin = true)
                        activeTab = 4
                        showDemoLoginDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBlack)
                ) { Text("Studio Admin") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        vm.signInDemo(asAdmin = false)
                        showDemoLoginDialog = false
                    }
                ) { Text("Client Account", color = IvoryWhite) }
            }
        )
    }
}

package com.apfineart.photography.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apfineart.photography.R
import com.apfineart.photography.data.*
import com.apfineart.photography.ui.components.*
import com.apfineart.photography.ui.theme.*
import com.apfineart.photography.viewmodel.StudioViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class ShowcaseSlide(
    val title: String,
    val category: String,
    val location: String,
    val drawableRes: Int
)

private fun productDrawable(category: String, title: String): Int = when {
    category.equals("Albums", true) || title.contains("Album", true) -> R.drawable.portfolio_album
    category.equals("Frames", true) || title.contains("Frame", true) -> R.drawable.portfolio_wedding
    category.equals("Prints", true) -> R.drawable.portfolio_portrait
    else -> R.drawable.hero_camera
}

@Composable
fun BookingHomeScreen(vm: StudioViewModel) {
    val p = LocalStudioPalette.current
    val packages by vm.packages.collectAsState()
    val bookings by vm.bookings.collectAsState()
    val blockedDates by vm.blockedDates.collectAsState()
    val user by vm.user.collectAsState()
    val haptic = LocalHapticFeedback.current

    var selectedPkg by remember(packages) { mutableStateOf(packages.firstOrNull()) }
    var selectedDate by remember { mutableStateOf("") }
    var clientName by remember(user) { mutableStateOf(user?.displayName.orEmpty()) }
    var clientEmail by remember(user) { mutableStateOf(user?.email.orEmpty()) }
    var clientPhone by remember { mutableStateOf("") }
    var eventVenue by remember { mutableStateOf("") }
    var paymentRef by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var slipUri by remember { mutableStateOf<Uri?>(null) }

    var lightboxSlide by remember { mutableStateOf<ShowcaseSlide?>(null) }

    val slipPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        slipUri = uri
    }

    val showcaseSlides = remember {
        listOf(
            ShowcaseSlide("A Timeless Twilight Vow", "Weddings", "Colombo Heritage", R.drawable.portfolio_wedding),
            ShowcaseSlide("Chiaroscuro Portrait", "Portraits", "A&P Fine Art Studio", R.drawable.portfolio_portrait),
            ShowcaseSlide("Heirloom Craft Series", "Albums & Prints", "Sri Lanka", R.drawable.portfolio_album),
            ShowcaseSlide("Obsidian & Gold Editorial", "Events", "Galle Fort", R.drawable.hero_camera)
        )
    }

    val bookedSet = remember(bookings) {
        bookings.filter { it.status != "Cancelled" }.map { it.eventDate }.toSet()
    }
    val blockedSet = remember(blockedDates) { blockedDates.map { it.date }.toSet() }

    val upcomingDates = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayNumFmt = SimpleDateFormat("dd", Locale.US)
        val monthFmt = SimpleDateFormat("MMM", Locale.US)
        val dowFmt = SimpleDateFormat("EEE", Locale.US)
        (1..28).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            listOf(
                fmt.format(cal.time),
                dowFmt.format(cal.time),
                dayNumFmt.format(cal.time),
                monthFmt.format(cal.time)
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Editorial Full-Bleed Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(226.dp)
                    .clip(RoundedCornerShape(p.cardRadius))
                    .border(1.1.dp, p.featuredStrokeBrush, RoundedCornerShape(p.cardRadius))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hero_camera),
                    contentDescription = "A&P Fine Art Studio",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x22070709),
                                    Color(0x99070709),
                                    Color(0xF0070709)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    StudioEyebrow("A&P Fine Art • Sri Lanka", color = RimLightGold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Framing Timeless Stories",
                        color = Color.White,
                        fontFamily = FontFamily.Serif,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Weddings • Portraits • Events • Commercial",
                        color = Color(0xFFD0CED6),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Swipeable Portfolio Showcase Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        StudioEyebrow("Portfolio")
                        Spacer(Modifier.height(3.dp))
                        Text("Selected Works", style = MaterialTheme.typography.titleLarge)
                    }
                    Text("Tap to expand", color = p.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(showcaseSlides) { slide ->
                        Box(
                            modifier = Modifier
                                .width(232.dp)
                                .height(162.dp)
                                .clip(RoundedCornerShape(p.cardRadius))
                                .border(0.9.dp, p.cardStrokeBrush, RoundedCornerShape(p.cardRadius))
                                .bouncyClickable { lightboxSlide = slide }
                        ) {
                            Image(
                                painter = painterResource(id = slide.drawableRes),
                                contentDescription = slide.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xE8070709)))
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    "${slide.category.uppercase()} • ${slide.location}",
                                    color = RimLightGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    slide.title,
                                    color = Color.White,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1. Expandable Spring Package Cards
        item {
            Column {
                StudioEyebrow("Step 01")
                Spacer(Modifier.height(3.dp))
                Text("Signature Collections", style = MaterialTheme.typography.titleLarge)
                Text("Tap a package to inspect deliverables & LKR advance.", style = MaterialTheme.typography.bodyMedium)
            }
        }

        items(packages) { pkg ->
            val isSelected = selectedPkg?.id == pkg.id
            val advanceAmt = (pkg.priceLkr * StudioConfig.ADVANCE_PERCENT) / 100
            OneUiCard(
                featured = isSelected,
                modifier = Modifier.animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
                onClick = { selectedPkg = pkg }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OneUiStatusPill(pkg.category)
                    Text(pkg.duration, color = p.muted, fontSize = 12.sp)
                }
                Spacer(Modifier.height(10.dp))
                Text(pkg.title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        formatLkr(pkg.priceLkr),
                        color = p.accent,
                        fontFamily = FontFamily.Serif,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (isSelected) {
                        Text("✓ Selected", color = EmeraldSuccess, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(pkg.description, color = p.muted, fontSize = 13.sp)

                if (isSelected) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = p.muted.copy(alpha = 0.16f))
                    Spacer(Modifier.height(10.dp))
                    pkg.features.forEach { feat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
                            Text(feat, color = p.ink.copy(alpha = 0.9f), fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Recommended Advance (${StudioConfig.ADVANCE_PERCENT}%): ${formatLkr(advanceAmt)}",
                        color = p.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 2. Live Availability Squircle Calendar Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioEyebrow("Step 02")
                Text("Live Event Calendar", style = MaterialTheme.typography.titleLarge)
                Text("Real-time synced dates — tap a free date to reserve.", style = MaterialTheme.typography.bodyMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(upcomingDates) { item ->
                        val isoDate = item[0]
                        val dow = item[1]
                        val dayNum = item[2]
                        val mon = item[3]
                        val unavailable = bookedSet.contains(isoDate) || blockedSet.contains(isoDate)
                        val isPicked = selectedDate == isoDate

                        Column(
                            modifier = Modifier
                                .width(66.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    when {
                                        isPicked -> p.accent
                                        unavailable -> RoseDanger.copy(alpha = 0.14f)
                                        else -> p.surface
                                    }
                                )
                                .border(
                                    width = if (isPicked) 1.5.dp else 1.dp,
                                    color = when {
                                        isPicked -> p.accentLight
                                        unavailable -> RoseDanger.copy(alpha = 0.35f)
                                        else -> p.muted.copy(alpha = 0.18f)
                                    },
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .bouncyClickable(enabled = !unavailable) { selectedDate = isoDate }
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                dow.uppercase(),
                                color = if (isPicked) p.onAccent else p.muted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                dayNum,
                                color = when {
                                    isPicked -> p.onAccent
                                    unavailable -> RoseDanger
                                    else -> p.ink
                                },
                                fontFamily = FontFamily.Serif,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                mon,
                                color = if (isPicked) p.onAccent else p.muted,
                                fontSize = 10.sp
                            )
                            Spacer(Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isPicked -> p.onAccent
                                            unavailable -> RoseDanger
                                            else -> EmeraldSuccess
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }

        // 3. Booking & Bank Slip Form Card
        item {
            OneUiCard(featured = selectedDate.isNotBlank()) {
                StudioEyebrow("Step 03")
                Spacer(Modifier.height(3.dp))
                Text("Reservation & Bank Slip", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(p.accent.copy(alpha = 0.10f))
                        .border(0.8.dp, p.accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(StudioConfig.BANK_NAME, color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Account: ${StudioConfig.ACCOUNT_NAME}", color = p.muted, fontSize = 12.sp)
                        Text("No: ${StudioConfig.ACCOUNT_NO}", color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OneUiTextField(clientName, { clientName = it }, "Full Name *")
                    OneUiTextField(clientEmail, { clientEmail = it }, "Google Email *")
                    OneUiTextField(clientPhone, { clientPhone = it }, "WhatsApp / Phone (+94...) *")
                    OneUiTextField(eventVenue, { eventVenue = it }, "Event Venue / Location *")
                    OneUiTextField(paymentRef, { paymentRef = it }, "Bank Transfer Ref No. (Optional)")
                    OneUiTextField(notes, { notes = it }, "Event Notes / Schedule", singleLine = false)

                    OneUiOutlinePillButton(
                        text = if (slipUri != null) "Bank Slip Attached ✓ (Change)" else "Upload Bank Transfer Slip",
                        icon = Icons.Outlined.UploadFile,
                        accent = if (slipUri != null) EmeraldSuccess else p.accent,
                        onClick = { slipPicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (slipUri != null) {
                        StudioSmartImage(
                            source = slipUri.toString(),
                            contentDescription = "Selected Bank Slip",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.dp, p.accent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    OneUiGoldButton(
                        text = if (selectedDate.isNotBlank()) "Confirm Booking • $selectedDate" else "Pick a Free Date Above to Book",
                        icon = Icons.Outlined.EventAvailable,
                        onClick = {
                            val pkg = selectedPkg
                            if (pkg == null || selectedDate.isBlank() || clientName.isBlank() || clientPhone.isBlank()) {
                                vm.showToast("Please pick an available date and fill Name & Phone.")
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                vm.submitBooking(
                                    pkg = pkg,
                                    eventDate = selectedDate,
                                    clientName = clientName.trim(),
                                    clientEmail = clientEmail.trim(),
                                    clientPhone = clientPhone.trim(),
                                    eventVenue = eventVenue.trim().ifBlank { "Sri Lanka" },
                                    paymentMethod = "Bank Transfer",
                                    paymentRef = paymentRef.trim(),
                                    notes = notes.trim(),
                                    slipUri = slipUri
                                )
                                selectedDate = ""
                                eventVenue = ""
                                paymentRef = ""
                                notes = ""
                                slipUri = null
                            }
                        }
                    )
                }
            }
        }
    }

    lightboxSlide?.let { slide ->
        FullscreenLightboxDialog(
            title = "${slide.title} — ${slide.category}",
            drawableRes = slide.drawableRes,
            onDismiss = { lightboxSlide = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrintStoreScreen(vm: StudioViewModel) {
    val p = LocalStudioPalette.current
    val products by vm.products.collectAsState()
    val cart by vm.cart.collectAsState()
    val user by vm.user.collectAsState()

    var showCheckoutSheet by remember { mutableStateOf(false) }
    var activeFilter by remember { mutableStateOf("All") }
    val categories = listOf("All", "Albums", "Frames", "Prints")

    var name by remember(user) { mutableStateOf(user?.displayName.orEmpty()) }
    var email by remember(user) { mutableStateOf(user?.email.orEmpty()) }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var paymentRef by remember { mutableStateOf("") }
    var slipUri by remember { mutableStateOf<Uri?>(null) }

    val slipPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        slipUri = uri
    }

    val filtered = remember(products, activeFilter) {
        if (activeFilter == "All") products else products.filter { it.category.equals(activeFilter, true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StudioEyebrow("Fine Art Store")
            Spacer(Modifier.height(3.dp))
            Text("Prints, Frames & Albums", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text("Museum-grade flush-mount linen albums & gallery frames.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val selected = activeFilter == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) p.accent else p.surface)
                            .border(
                                1.dp,
                                if (selected) p.accentLight else p.muted.copy(alpha = 0.2f),
                                RoundedCornerShape(50)
                            )
                            .bouncyClickable { activeFilter = cat }
                            .padding(horizontal = 18.dp, vertical = 9.dp)
                    ) {
                        Text(
                            cat,
                            color = if (selected) p.onAccent else p.muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (cart.isNotEmpty()) {
            item {
                val total = cart.sumOf { it.priceLkr * it.qty }
                OneUiCard(featured = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${cart.sumOf { it.qty }} item(s) in order", color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                formatLkr(total),
                                color = p.ink,
                                fontFamily = FontFamily.Serif,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OneUiOutlinePillButton(text = "Clear", accent = p.muted, onClick = { vm.clearCart() })
                            Box(
                                modifier = Modifier
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(p.accentBrush)
                                    .bouncyClickable { showCheckoutSheet = true }
                                    .padding(horizontal = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Checkout →", color = p.onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        items(filtered) { prod ->
            OneUiCard {
                StudioSmartImage(
                    source = prod.imageUrl,
                    contentDescription = prod.title,
                    fallbackDrawableRes = productDrawable(prod.category, prod.title),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OneUiStatusPill(prod.category)
                    Text(
                        formatLkr(prod.priceLkr),
                        color = p.accent,
                        fontFamily = FontFamily.Serif,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(prod.title, style = MaterialTheme.typography.titleLarge)
                Text(prod.size, color = p.muted, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Text(prod.description, color = p.muted, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                OneUiOutlinePillButton(
                    text = "Add to Print Order",
                    icon = Icons.Outlined.ShoppingBag,
                    onClick = { vm.addToCart(prod) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showCheckoutSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCheckoutSheet = false },
            containerColor = p.surface,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        ) {
            val total = cart.sumOf { it.priceLkr * it.qty }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudioEyebrow("Checkout")
                Text("Complete Print Order", style = MaterialTheme.typography.headlineMedium)
                Text("Total: ${formatLkr(total)} • ${StudioConfig.BANK_NAME} (${StudioConfig.ACCOUNT_NO})", color = p.accent, fontSize = 13.sp)
                OneUiTextField(name, { name = it }, "Full Name *")
                OneUiTextField(phone, { phone = it }, "WhatsApp / Phone *")
                OneUiTextField(address, { address = it }, "Delivery Address (Sri Lanka) *", singleLine = false)
                OneUiTextField(paymentRef, { paymentRef = it }, "Bank Transfer Reference")
                OneUiOutlinePillButton(
                    text = if (slipUri != null) "Bank Slip Attached ✓" else "Attach Bank Slip (Optional)",
                    icon = Icons.Outlined.UploadFile,
                    accent = if (slipUri != null) EmeraldSuccess else p.accent,
                    onClick = { slipPicker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                OneUiGoldButton(
                    text = "Place Order • ${formatLkr(total)}",
                    icon = Icons.Outlined.CheckCircle,
                    onClick = {
                        vm.submitPrintOrder(name, email, phone, address, paymentRef, slipUri)
                        showCheckoutSheet = false
                    }
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
fun PrivateGalleryScreen(vm: StudioViewModel) {
    val p = LocalStudioPalette.current
    val galleries by vm.galleries.collectAsState()
    val user by vm.user.collectAsState()
    val haptic = LocalHapticFeedback.current
    var pinInput by remember { mutableStateOf("AP2026") }
    var lightboxPhoto by remember { mutableStateOf<GalleryPhoto?>(null) }

    val matching = remember(galleries, pinInput, user) {
        galleries.filter { g ->
            g.accessCode.equals(pinInput.trim(), ignoreCase = true) ||
                (user?.email?.isNotBlank() == true && g.clientEmail.equals(user?.email, ignoreCase = true)) ||
                user?.isAdmin == true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StudioEyebrow("Client Proofing")
            Spacer(Modifier.height(3.dp))
            Text("Private Photo Gallery", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text("Heart your favorite shoot photos for album design — synced live.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            OneUiTextField(pinInput, { pinInput = it }, "Private Gallery PIN (Demo: AP2026)")
        }

        if (matching.isEmpty()) {
            item {
                OneUiCard {
                    Text("No gallery unlocked yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Enter your event Access PIN (try AP2026) or sign in with your Google email.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            val gallery = matching.first()
            item {
                val ratio = if (gallery.photos.isEmpty()) 0f else gallery.selectedPhotoIds.size.toFloat() / gallery.photos.size
                val animRatio by animateFloatAsState(
                    targetValue = ratio,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "gal_ratio"
                )
                OneUiCard(featured = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OneUiStatusPill(if (gallery.downloadUnlocked) "Downloads Unlocked" else "Proofing Mode")
                        Text("PIN: ${gallery.accessCode}", color = p.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(gallery.title, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Album Selection: ${gallery.selectedPhotoIds.size} of ${gallery.photos.size} photos",
                        color = p.accent,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(p.muted.copy(alpha = 0.18f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animRatio)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(p.accentBrush)
                        )
                    }
                }
            }

            items(gallery.photos) { photo ->
                val isSelected = gallery.selectedPhotoIds.contains(photo.id)
                val heartScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.25f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "heart_bounce"
                )

                OneUiCard(featured = isSelected) {
                    StudioSmartImage(
                        source = photo.url,
                        contentDescription = photo.title,
                        fallbackDrawableRes = R.drawable.portfolio_wedding,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .bouncyClickable { lightboxPhoto = photo }
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(photo.title, color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) p.accent else p.fieldFill)
                                .border(1.dp, if (isSelected) p.accentLight else p.muted.copy(alpha = 0.25f), RoundedCornerShape(50))
                                .bouncyClickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    vm.togglePhotoHeart(gallery.id, photo.id)
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Select",
                                tint = if (isSelected) p.onAccent else p.accent,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer {
                                        scaleX = heartScale
                                        scaleY = heartScale
                                    }
                            )
                            Text(
                                if (isSelected) "Selected" else "Select",
                                color = if (isSelected) p.onAccent else p.ink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    lightboxPhoto?.let { ph ->
        FullscreenLightboxDialog(
            title = ph.title,
            imageUrl = ph.url,
            drawableRes = R.drawable.portfolio_wedding,
            onDismiss = { lightboxPhoto = null }
        )
    }
}

@Composable
fun MyOrdersScreen(vm: StudioViewModel) {
    val p = LocalStudioPalette.current
    val bookings by vm.bookings.collectAsState()
    val printOrders by vm.printOrders.collectAsState()
    val context = LocalContext.current
    var inspectSlipUrl by remember { mutableStateOf<Pair<String, String>?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StudioEyebrow("Live Tracker")
            Spacer(Modifier.height(3.dp))
            Text("My Bookings & Orders", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text("Real-time status updates from A&P Studio.", style = MaterialTheme.typography.bodyMedium)
        }

        if (bookings.isEmpty()) {
            item {
                OneUiCard {
                    Text("No shoot bookings yet", style = MaterialTheme.typography.titleMedium)
                    Text("Reserve your wedding, portrait, or event date on the Book tab.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        items(bookings) { b ->
            OneUiCard(featured = b.status == "Confirmed") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(b.id, color = p.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    OneUiStatusPill(b.status)
                }
                Spacer(Modifier.height(8.dp))
                Text(b.packageTitle, style = MaterialTheme.typography.titleLarge)
                Text("${b.eventDate} • ${b.eventVenue}", color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(12.dp))
                OrderProgressStepper(b.status)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            formatLkr(b.totalAmountLkr),
                            color = p.ink,
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        OneUiStatusPill(b.paymentStatus)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (b.slipImageUrl.isNotBlank()) {
                            OneUiOutlinePillButton(
                                text = "Slip",
                                icon = Icons.Outlined.Receipt,
                                onClick = { inspectSlipUrl = "Bank Slip • ${b.id}" to b.slipImageUrl }
                            )
                        }
                        OneUiOutlinePillButton(
                            text = "WhatsApp",
                            icon = Icons.Outlined.ChatBubbleOutline,
                            accent = EmeraldSuccess,
                            onClick = {
                                val msg = Uri.encode("Hi A&P Fine Art Photography! Checking booking ${b.id} (${b.eventDate}).")
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${StudioConfig.WHATSAPP_NUMBER}?text=$msg"))
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }

        if (printOrders.isNotEmpty()) {
            item {
                Text("Prints & Album Orders", style = MaterialTheme.typography.titleLarge)
            }
            items(printOrders) { o ->
                OneUiCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(o.id, color = p.muted, fontSize = 12.sp)
                        OneUiStatusPill(o.status)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        formatLkr(o.totalAmountLkr),
                        color = p.accent,
                        fontFamily = FontFamily.Serif,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    o.items.forEach { it ->
                        Text("• ${it.title} × ${it.qty}", color = p.ink, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("📍 ${o.deliveryAddress}", color = p.muted, fontSize = 12.sp)
                }
            }
        }
    }

    inspectSlipUrl?.let { (title, url) ->
        FullscreenLightboxDialog(title = title, imageUrl = url, onDismiss = { inspectSlipUrl = null })
    }
}

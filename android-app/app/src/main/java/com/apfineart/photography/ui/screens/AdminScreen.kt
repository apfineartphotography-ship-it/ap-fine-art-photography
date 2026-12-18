package com.apfineart.photography.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apfineart.photography.data.formatLkr
import com.apfineart.photography.ui.components.*
import com.apfineart.photography.ui.theme.*
import com.apfineart.photography.viewmodel.StudioViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(vm: StudioViewModel) {
    val p = LocalStudioPalette.current
    val user by vm.user.collectAsState()
    val bookings by vm.bookings.collectAsState()
    val printOrders by vm.printOrders.collectAsState()
    val blockedDates by vm.blockedDates.collectAsState()
    val galleries by vm.galleries.collectAsState()
    val packages by vm.packages.collectAsState()
    val products by vm.products.collectAsState()

    var activeSection by remember { mutableStateOf("All") }
    val sections = listOf("All", "Bookings", "Calendar", "Prices", "Prints", "Galleries")

    var editingItem by remember { mutableStateOf<Triple<String, String, Long>?>(null) }
    var editingIsPackage by remember { mutableStateOf(true) }
    var editTitleInput by remember { mutableStateOf("") }
    var editPriceInput by remember { mutableStateOf("") }
    var slipPreview by remember { mutableStateOf<Pair<String, String>?>(null) }

    if (user?.isAdmin != true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            OneUiCard(featured = true) {
                StudioEyebrow("Photographer Console")
                Spacer(Modifier.height(4.dp))
                Text("A&P Studio Admin", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Sign in with apfineartphotography@gmail.com to manage bookings, verify bank slips, block dates, and update LKR prices live.",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (!vm.isFirebaseReady) {
                    Spacer(Modifier.height(16.dp))
                    OneUiGoldButton(
                        text = "Enter Demo Admin Studio",
                        icon = Icons.Outlined.AdminPanelSettings,
                        onClick = { vm.signInDemo(asAdmin = true) }
                    )
                }
            }
        }
        return
    }

    val blockedSet = remember(blockedDates) { blockedDates.map { it.date }.toSet() }
    val upcomingDates = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val lbl = SimpleDateFormat("dd MMM", Locale.US)
        (1..21).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            fmt.format(cal.time) to lbl.format(cal.time)
        }
    }

    val totalValue = bookings.filter { it.status != "Cancelled" }.sumOf { it.totalAmountLkr } +
        printOrders.filter { it.status != "Cancelled" }.sumOf { it.totalAmountLkr }
    val pendingSlips = bookings.count { it.paymentStatus == "Slip Uploaded" } +
        printOrders.count { it.paymentStatus == "Slip Uploaded" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StudioEyebrow("Command Center")
            Spacer(Modifier.height(3.dp))
            Text("Studio Management", style = MaterialTheme.typography.headlineMedium)
            Text("Every approval & price change syncs instantly to your Website.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(14.dp))

            // 2x2 Editorial Serif KPI Cards (HAZEE Glass Studio style!)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OneUiCard(modifier = Modifier.weight(1f)) {
                    Text("BOOKINGS", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("${bookings.size}", color = p.accent, fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
                }
                OneUiCard(modifier = Modifier.weight(1f)) {
                    Text("SLIP REVIEWS", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "$pendingSlips",
                        color = if (pendingSlips > 0) AmberWarning else EmeraldSuccess,
                        fontFamily = FontFamily.Serif,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OneUiCard(featured = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOTAL PIPELINE VALUE", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            formatLkr(totalValue),
                            color = EmeraldSuccess,
                            fontFamily = FontFamily.Serif,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    OneUiStatusPill("${printOrders.size} Prints")
                }
            }
            Spacer(Modifier.height(14.dp))

            // Section Filter Pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections) { sec ->
                    val selected = activeSection == sec
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) p.accent else p.surface)
                            .border(
                                1.dp,
                                if (selected) p.accentLight else p.muted.copy(alpha = 0.2f),
                                RoundedCornerShape(50)
                            )
                            .bouncyClickable { activeSection = sec }
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                    ) {
                        Text(
                            sec,
                            color = if (selected) p.onAccent else p.muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Calendar Blocker
        if (activeSection == "All" || activeSection == "Calendar") {
            item {
                Text("Live Calendar Blocker", style = MaterialTheme.typography.titleLarge)
                Text("Tap any date to Block or Reopen for clients.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(upcomingDates) { (iso, label) ->
                        val isBlocked = blockedSet.contains(iso)
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (isBlocked) RoseDanger.copy(alpha = 0.18f) else p.surface)
                                .border(
                                    1.dp,
                                    if (isBlocked) RoseDanger.copy(alpha = 0.45f) else p.muted.copy(alpha = 0.2f),
                                    RoundedCornerShape(18.dp)
                                )
                                .bouncyClickable { vm.adminToggleBlockedDate(iso) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(label, color = if (isBlocked) RoseDanger else p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(if (isBlocked) "Blocked" else "Open", color = if (isBlocked) RoseDanger else EmeraldSuccess, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Shoot Bookings
        if (activeSection == "All" || activeSection == "Bookings") {
            item {
                Text("Shoot Bookings (${bookings.size})", style = MaterialTheme.typography.titleLarge)
            }
            items(bookings) { b ->
                OneUiCard(featured = b.paymentStatus == "Slip Uploaded") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(b.clientName, color = p.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        OneUiStatusPill(b.status)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("${b.packageTitle} • ${b.eventDate}", color = p.accent, fontSize = 13.sp)
                    Text("${b.clientPhone} • ${b.eventVenue}", color = p.muted, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OneUiStatusPill(b.paymentStatus)
                        if (b.slipImageUrl.isNotBlank()) {
                            OneUiOutlinePillButton(
                                text = "Inspect Slip",
                                icon = Icons.Outlined.ReceiptLong,
                                onClick = { slipPreview = "Slip • ${b.clientName}" to b.slipImageUrl }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OneUiGoldButton(
                            text = "✓ Verify & Confirm",
                            onClick = { vm.adminVerifyBooking(b.id) },
                            modifier = Modifier.weight(1.2f)
                        )
                        OneUiOutlinePillButton(
                            text = "Done",
                            accent = EmeraldSuccess,
                            onClick = { vm.adminUpdateBookingStatus(b.id, "Completed") },
                            modifier = Modifier.weight(0.75f).height(52.dp)
                        )
                    }
                }
            }
        }

        // Print & Album Orders
        if (activeSection == "All" || activeSection == "Prints") {
            item {
                Text("Print & Album Orders (${printOrders.size})", style = MaterialTheme.typography.titleLarge)
            }
            items(printOrders) { o ->
                OneUiCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${o.clientName} (${o.id})", color = p.ink, fontWeight = FontWeight.Bold)
                        OneUiStatusPill(o.status)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("${formatLkr(o.totalAmountLkr)} • ${o.deliveryAddress}", color = p.muted, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (o.slipImageUrl.isNotBlank()) {
                            OneUiOutlinePillButton(
                                text = "Slip",
                                icon = Icons.Outlined.ReceiptLong,
                                onClick = { slipPreview = "Print Slip • ${o.id}" to o.slipImageUrl }
                            )
                        }
                        if (o.paymentStatus != "Verified") {
                            OneUiGoldButton(
                                text = "Verify & Print",
                                onClick = { vm.adminVerifyPrintOrder(o.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Live LKR Price Editor
        if (activeSection == "All" || activeSection == "Prices") {
            item {
                Text("Packages & Print Prices (Live)", style = MaterialTheme.typography.titleLarge)
            }
            items(packages) { pkg ->
                OneUiCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(pkg.title, color = p.ink, fontWeight = FontWeight.SemiBold)
                            Text("${pkg.category} • ${formatLkr(pkg.priceLkr)}", color = p.accent, fontSize = 13.sp)
                        }
                        OneUiOutlinePillButton(
                            text = "Edit",
                            icon = Icons.Outlined.Edit,
                            onClick = {
                                editingIsPackage = true
                                editingItem = Triple(pkg.id, pkg.title, pkg.priceLkr)
                                editTitleInput = pkg.title
                                editPriceInput = pkg.priceLkr.toString()
                            }
                        )
                    }
                }
            }
            items(products) { prod ->
                OneUiCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(prod.title, color = p.ink, fontWeight = FontWeight.SemiBold)
                            Text("${prod.category} • ${formatLkr(prod.priceLkr)}", color = p.accent, fontSize = 13.sp)
                        }
                        OneUiOutlinePillButton(
                            text = "Edit",
                            icon = Icons.Outlined.Edit,
                            onClick = {
                                editingIsPackage = false
                                editingItem = Triple(prod.id, prod.title, prod.priceLkr)
                                editTitleInput = prod.title
                                editPriceInput = prod.priceLkr.toString()
                            }
                        )
                    }
                }
            }
        }

        // Private Galleries
        if (activeSection == "All" || activeSection == "Galleries") {
            item {
                Text("Client Gallery Selections", style = MaterialTheme.typography.titleLarge)
            }
            items(galleries) { g ->
                OneUiCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(g.title, color = p.ink, fontWeight = FontWeight.SemiBold)
                            Text(
                                "PIN: ${g.accessCode} • ${g.selectedPhotoIds.size}/${g.photos.size} hearted",
                                color = p.accent,
                                fontSize = 12.sp
                            )
                        }
                        OneUiOutlinePillButton(
                            text = if (g.downloadUnlocked) "Lock DL" else "Unlock DL",
                            accent = if (g.downloadUnlocked) EmeraldSuccess else p.accent,
                            onClick = { vm.adminToggleGalleryDownload(g.id) }
                        )
                    }
                }
            }
        }
    }

    editingItem?.let { (id, _, _) ->
        ModalBottomSheet(
            onDismissRequest = { editingItem = null },
            containerColor = p.surface,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StudioEyebrow("Live Pricing")
                Text(
                    if (editingIsPackage) "Edit Package & Price" else "Edit Print / Album Price",
                    style = MaterialTheme.typography.headlineMedium
                )
                OneUiTextField(editTitleInput, { editTitleInput = it }, "Title")
                OneUiTextField(
                    editPriceInput,
                    { editPriceInput = it.filter { ch -> ch.isDigit() } },
                    "Price (LKR)"
                )
                Spacer(Modifier.height(4.dp))
                OneUiGoldButton(
                    text = "Save Changes Live",
                    icon = Icons.Outlined.CheckCircle,
                    onClick = {
                        val price = editPriceInput.toLongOrNull() ?: 0L
                        if (editingIsPackage) {
                            vm.adminUpdatePackagePrice(id, editTitleInput.trim(), price)
                        } else {
                            vm.adminUpdateProductPrice(id, editTitleInput.trim(), price)
                        }
                        editingItem = null
                    }
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    slipPreview?.let { (title, url) ->
        FullscreenLightboxDialog(title = title, imageUrl = url, onDismiss = { slipPreview = null })
    }
}

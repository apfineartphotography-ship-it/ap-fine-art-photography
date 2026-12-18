package com.apfineart.photography.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apfineart.photography.data.formatLkr
import com.apfineart.photography.ui.theme.*
import com.apfineart.photography.viewmodel.StudioViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AdminDashboardScreen(vm: StudioViewModel) {
    val user by vm.user.collectAsState()
    val bookings by vm.bookings.collectAsState()
    val printOrders by vm.printOrders.collectAsState()
    val blockedDates by vm.blockedDates.collectAsState()
    val galleries by vm.galleries.collectAsState()
    val packages by vm.packages.collectAsState()
    val products by vm.products.collectAsState()

    var editingItem by remember { mutableStateOf<Triple<String, String, Long>?>(null) }
    var editingIsPackage by remember { mutableStateOf(true) }
    var editTitleInput by remember { mutableStateOf("") }
    var editPriceInput by remember { mutableStateOf("") }

    if (user?.isAdmin != true) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, AntiqueGold)
            ) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("A&P Photographer Admin", color = RimLightGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Sign in with apfineartphotography@gmail.com to manage bookings, verify bank slips, and block dates.",
                        color = SilverMuted,
                        fontSize = 13.sp
                    )
                    if (!vm.isFirebaseReady) {
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { vm.signInDemo(asAdmin = true) },
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBlack)
                        ) {
                            Text("Switch to Demo Admin")
                        }
                    }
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("✦ Studio Command Center", color = RimLightGold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Changes sync instantly to the A&P Website.", color = SilverMuted, fontSize = 13.sp)
        }

        // KPI Row
        item {
            val totalValue = bookings.filter { it.status != "Cancelled" }.sumOf { it.totalAmountLkr } +
                printOrders.filter { it.status != "Cancelled" }.sumOf { it.totalAmountLkr }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = CharcoalSurface)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("BOOKINGS", color = SilverMuted, fontSize = 10.sp)
                        Text("${bookings.size}", color = RimLightGold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = CharcoalSurface)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("PRINTS", color = SilverMuted, fontSize = 10.sp)
                        Text("${printOrders.size}", color = RimLightGold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(modifier = Modifier.weight(1.4f), colors = CardDefaults.cardColors(containerColor = CharcoalSurface)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("PIPELINE", color = SilverMuted, fontSize = 10.sp)
                        Text(formatLkr(totalValue), color = EmeraldSuccess, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Quick Calendar Blocker
        item {
            Text("Quick Calendar Blocker (Tap to Block / Unblock)", color = RimLightGold, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(upcomingDates) { (iso, label) ->
                    val isBlocked = blockedSet.contains(iso)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isBlocked) RoseDanger.copy(alpha = 0.22f) else CharcoalSurface)
                            .clickable { vm.adminToggleBlockedDate(iso) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(label, color = if (isBlocked) RoseDanger else IvoryWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(if (isBlocked) "Blocked" else "Open", color = if (isBlocked) RoseDanger else EmeraldSuccess, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Shoot Bookings Management
        item {
            Text("Shoot Bookings (${bookings.size})", color = RimLightGold, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }

        items(bookings) { b ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(b.clientName, color = IvoryWhite, fontWeight = FontWeight.Bold)
                        StatusPill(b.status)
                    }
                    Text("${b.packageTitle} • ${b.eventDate}", color = RimLightGold, fontSize = 13.sp)
                    Text("${b.clientPhone} • ${b.eventVenue}", color = SilverMuted, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(b.paymentStatus)
                        if (b.paymentRef.isNotBlank()) {
                            Text("Ref: ${b.paymentRef}", color = SilverMuted, fontSize = 11.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.adminVerifyBooking(b.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBlack),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("✓ Verify & Confirm", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { vm.adminUpdateBookingStatus(b.id, "Completed") },
                            border = BorderStroke(1.dp, AntiqueGold),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Mark Done", color = RimLightGold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Print & Album Orders Management
        item {
            Text("Print & Album Orders (${printOrders.size})", color = RimLightGold, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }

        items(printOrders) { o ->
            Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${o.clientName} (${o.id})", color = IvoryWhite, fontWeight = FontWeight.Bold)
                        StatusPill(o.status)
                    }
                    Text("${formatLkr(o.totalAmountLkr)} • ${o.deliveryAddress}", color = SilverMuted, fontSize = 12.sp)
                    if (o.paymentStatus != "Verified") {
                        Button(
                            onClick = { vm.adminVerifyPrintOrder(o.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBlack)
                        ) {
                            Text("Verify Payment & Start Printing", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Edit Package & Print Prices Live
        item {
            Text("Edit Package & Print Prices (Live)", color = RimLightGold, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }

        items(packages) { pkg ->
            Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(pkg.title, color = IvoryWhite, fontWeight = FontWeight.SemiBold)
                        Text("${pkg.category} • ${formatLkr(pkg.priceLkr)}", color = RimLightGold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            editingIsPackage = true
                            editingItem = Triple(pkg.id, pkg.title, pkg.priceLkr)
                            editTitleInput = pkg.title
                            editPriceInput = pkg.priceLkr.toString()
                        },
                        border = BorderStroke(1.dp, AntiqueGold)
                    ) {
                        Text("Edit Price", color = RimLightGold, fontSize = 11.sp)
                    }
                }
            }
        }

        items(products) { prod ->
            Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(prod.title, color = IvoryWhite, fontWeight = FontWeight.SemiBold)
                        Text("${prod.category} • ${formatLkr(prod.priceLkr)}", color = RimLightGold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            editingIsPackage = false
                            editingItem = Triple(prod.id, prod.title, prod.priceLkr)
                            editTitleInput = prod.title
                            editPriceInput = prod.priceLkr.toString()
                        },
                        border = BorderStroke(1.dp, AntiqueGold)
                    ) {
                        Text("Edit Price", color = RimLightGold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Private Galleries Selection Tracker
        item {
            Text("Client Gallery Selections", color = RimLightGold, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }

        items(galleries) { g ->
            Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(g.title, color = IvoryWhite, fontWeight = FontWeight.SemiBold)
                        Text(
                            "PIN: ${g.accessCode} • Client hearted ${g.selectedPhotoIds.size}/${g.photos.size} photos",
                            color = RimLightGold,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedButton(
                        onClick = { vm.adminToggleGalleryDownload(g.id) },
                        border = BorderStroke(1.dp, AntiqueGold)
                    ) {
                        Text(if (g.downloadUnlocked) "Lock DL" else "Unlock DL", color = RimLightGold, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    editingItem?.let { (id, _, _) ->
        AlertDialog(
            onDismissRequest = { editingItem = null },
            containerColor = CharcoalSurface,
            title = { Text(if (editingIsPackage) "Edit Package Price" else "Edit Print/Album Price", color = RimLightGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editTitleInput,
                        onValueChange = { editTitleInput = it },
                        label = { Text("Title") }
                    )
                    OutlinedTextField(
                        value = editPriceInput,
                        onValueChange = { editPriceInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Price (LKR)") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = editPriceInput.toLongOrNull() ?: 0L
                        if (editingIsPackage) {
                            vm.adminUpdatePackagePrice(id, editTitleInput.trim(), price)
                        } else {
                            vm.adminUpdateProductPrice(id, editTitleInput.trim(), price)
                        }
                        editingItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBlack)
                ) { Text("Save Live") }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Cancel", color = SilverMuted) }
            }
        )
    }
}

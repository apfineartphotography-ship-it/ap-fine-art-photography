package com.apfineart.photography.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.apfineart.photography.R
import com.apfineart.photography.data.*
import com.apfineart.photography.ui.theme.*
import com.apfineart.photography.viewmodel.StudioViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun StatusPill(label: String) {
    val bg = when (label.lowercase()) {
        "confirmed", "verified", "advance verified", "paid in full", "completed", "delivered" ->
            EmeraldSuccess.copy(alpha = 0.16f)
        "pending", "slip uploaded", "unpaid" ->
            AmberWarning.copy(alpha = 0.16f)
        "cancelled" ->
            RoseDanger.copy(alpha = 0.16f)
        else -> AntiqueGold.copy(alpha = 0.18f)
    }
    val fg = when (label.lowercase()) {
        "confirmed", "verified", "advance verified", "paid in full", "completed", "delivered" ->
            EmeraldSuccess
        "pending", "slip uploaded", "unpaid" -> AmberWarning
        "cancelled" -> RoseDanger
        else -> RimLightGold
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label.uppercase(), color = fg, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BookingHomeScreen(vm: StudioViewModel) {
    val packages by vm.packages.collectAsState()
    val bookings by vm.bookings.collectAsState()
    val blockedDates by vm.blockedDates.collectAsState()
    val user by vm.user.collectAsState()

    var selectedPkg by remember(packages) { mutableStateOf(packages.firstOrNull()) }
    var selectedDate by remember { mutableStateOf("") }
    var clientName by remember(user) { mutableStateOf(user?.displayName.orEmpty()) }
    var clientEmail by remember(user) { mutableStateOf(user?.email.orEmpty()) }
    var clientPhone by remember { mutableStateOf("") }
    var eventVenue by remember { mutableStateOf("") }
    var paymentRef by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var slipUri by remember { mutableStateOf<Uri?>(null) }

    val slipPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        slipUri = uri
    }

    val bookedSet = remember(bookings) {
        bookings.filter { it.status != "Cancelled" }.map { it.eventDate }.toSet()
    }
    val blockedSet = remember(blockedDates) { blockedDates.map { it.date }.toSet() }

    val upcomingDates = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("dd MMM", Locale.US)
        (1..28).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            fmt.format(cal.time) to labelFmt.format(cal.time)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Hero Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.ap_logo),
                            contentDescription = "A&P Official Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, AntiqueGold, CircleShape)
                        )
                        Column {
                            Text("A&P FINE ART PHOTOGRAPHY", color = RimLightGold, fontSize = 11.sp, letterSpacing = 1.8.sp)
                            Spacer(Modifier.height(3.dp))
                            Text("Framing Timeless Stories", color = IvoryWhite, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Weddings • Portraits • Events • Commercial (Sri Lanka)\nReal-time sync with A&P Website & Admin Studio.",
                        color = SilverMuted,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Packages Selector
        item {
            Text("1. Choose Photography Package", color = RimLightGold, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }

        items(packages) { pkg ->
            val isSelected = selectedPkg?.id == pkg.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedPkg = pkg },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) CardElevated else CharcoalSurface
                ),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) AntiqueGold else Color.White.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(pkg.category)
                        Text(pkg.duration, color = SilverMuted, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(pkg.title, color = IvoryWhite, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(formatLkr(pkg.priceLkr), color = RimLightGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(pkg.description, color = SilverMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    pkg.features.forEach { feat ->
                        Text("✓ $feat", color = IvoryWhite.copy(alpha = 0.85f), fontSize = 12.sp)
                    }
                }
            }
        }

        // Live Availability Calendar Strip
        item {
            Text("2. Pick an Available Event Date (Live)", color = RimLightGold, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(upcomingDates) { (isoDate, label) ->
                    val unavailable = bookedSet.contains(isoDate) || blockedSet.contains(isoDate)
                    val isPicked = selectedDate == isoDate
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isPicked -> AntiqueGold
                                    unavailable -> RoseDanger.copy(alpha = 0.15f)
                                    else -> CharcoalSurface
                                }
                            )
                            .border(
                                1.dp,
                                when {
                                    isPicked -> RimLightGold
                                    unavailable -> RoseDanger.copy(alpha = 0.4f)
                                    else -> AntiqueGold.copy(alpha = 0.25f)
                                },
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = !unavailable) { selectedDate = isoDate }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                label,
                                color = when {
                                    isPicked -> ObsidianBlack
                                    unavailable -> RoseDanger
                                    else -> IvoryWhite
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                if (unavailable) "Busy" else "Free",
                                color = if (isPicked) ObsidianBlack else if (unavailable) RoseDanger else EmeraldSuccess,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Booking Form + Bank Slip Upload
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("3. Reservation & Bank Advance Slip", color = RimLightGold, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${StudioConfig.BANK_NAME}\nAcc: ${StudioConfig.ACCOUNT_NO} (${StudioConfig.ACCOUNT_NAME})",
                        color = SilverMuted,
                        fontSize = 12.sp
                    )

                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it },
                        label = { Text("Your Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = clientEmail,
                        onValueChange = { clientEmail = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = clientPhone,
                        onValueChange = { clientPhone = it },
                        label = { Text("WhatsApp / Phone (+94...)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = eventVenue,
                        onValueChange = { eventVenue = it },
                        label = { Text("Event Venue / Location") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = paymentRef,
                        onValueChange = { paymentRef = it },
                        label = { Text("Bank Transfer Reference (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Event Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = { slipPicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, AntiqueGold)
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, tint = RimLightGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (slipUri != null) "Bank Slip Selected ✓ (Tap to change)" else "Upload Bank Transfer Slip",
                            color = RimLightGold
                        )
                    }

                    Button(
                        onClick = {
                            val pkg = selectedPkg
                            if (pkg == null || selectedDate.isBlank() || clientName.isBlank() || clientPhone.isBlank()) {
                                vm.showToast("Please select a free date and fill name & phone.")
                            } else {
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
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBlack)
                    ) {
                        Text(
                            "Confirm Shoot Booking ${if (selectedDate.isNotBlank()) "($selectedDate)" else ""}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrintStoreScreen(vm: StudioViewModel) {
    val products by vm.products.collectAsState()
    val cart by vm.cart.collectAsState()
    val user by vm.user.collectAsState()
    var showCheckout by remember { mutableStateOf(false) }

    var name by remember(user) { mutableStateOf(user?.displayName.orEmpty()) }
    var email by remember(user) { mutableStateOf(user?.email.orEmpty()) }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var paymentRef by remember { mutableStateOf("") }
    var slipUri by remember { mutableStateOf<Uri?>(null) }

    val slipPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        slipUri = uri
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Prints, Frames & Albums", color = IvoryWhite, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text("Museum-grade flush-mount albums & brushed gold gallery frames.", color = SilverMuted, fontSize = 13.sp)
        }

        if (cart.isNotEmpty()) {
            item {
                val total = cart.sumOf { it.priceLkr * it.qty }
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardElevated),
                    border = BorderStroke(1.dp, AntiqueGold)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${cart.sumOf { it.qty }} item(s) in order", color = RimLightGold, fontSize = 12.sp)
                            Text(formatLkr(total), color = IvoryWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showCheckout = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBlack)
                        ) {
                            Text("Checkout", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(products) { prod ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    StatusPill(prod.category)
                    Spacer(Modifier.height(6.dp))
                    Text(prod.title, color = IvoryWhite, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(prod.size, color = SilverMuted, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(formatLkr(prod.priceLkr), color = RimLightGold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(prod.description, color = SilverMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { vm.addToCart(prod) },
                        border = BorderStroke(1.dp, AntiqueGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = RimLightGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Add to Print Order", color = RimLightGold)
                    }
                }
            }
        }
    }

    if (showCheckout) {
        AlertDialog(
            onDismissRequest = { showCheckout = false },
            containerColor = CharcoalSurface,
            title = { Text("Complete Print Order", color = RimLightGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / WhatsApp") })
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Delivery Address") })
                    OutlinedTextField(value = paymentRef, onValueChange = { paymentRef = it }, label = { Text("Bank Transfer Ref") })
                    OutlinedButton(onClick = { slipPicker.launch("image/*") }) {
                        Text(if (slipUri != null) "Slip Attached ✓" else "Attach Bank Slip", color = RimLightGold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.submitPrintOrder(name, email, phone, address, paymentRef, slipUri)
                        showCheckout = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = ObsidianBlack)
                ) {
                    Text("Place Order")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckout = false }) { Text("Cancel", color = SilverMuted) }
            }
        )
    }
}

@Composable
fun PrivateGalleryScreen(vm: StudioViewModel) {
    val galleries by vm.galleries.collectAsState()
    val user by vm.user.collectAsState()
    var pinInput by remember { mutableStateOf("AP2026") }

    val matching = remember(galleries, pinInput, user) {
        galleries.filter { g ->
            g.accessCode.equals(pinInput.trim(), ignoreCase = true) ||
                (user?.email?.isNotBlank() == true && g.clientEmail.equals(user?.email, ignoreCase = true)) ||
                user?.isAdmin == true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Client Private Gallery", color = IvoryWhite, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text("Heart photos to select them for your album — syncs live to A&P Studio.", color = SilverMuted, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = pinInput,
                onValueChange = { pinInput = it },
                label = { Text("Gallery Access PIN (Demo: AP2026)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (matching.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface)) {
                    Text(
                        "Enter your private event PIN (try AP2026) or sign in with your booked Google account.",
                        color = SilverMuted,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            val gallery = matching.first()
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardElevated),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f))
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(gallery.title, color = IvoryWhite, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Selected for Album: ${gallery.selectedPhotoIds.size} / ${gallery.photos.size} photos",
                            color = RimLightGold,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        StatusPill(if (gallery.downloadUnlocked) "Downloads Unlocked" else "Proofing Mode")
                    }
                }
            }

            items(gallery.photos) { photo ->
                val isSelected = gallery.selectedPhotoIds.contains(photo.id)
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) AntiqueGold else Color.White.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column {
                        if (photo.url.startsWith("http")) {
                            AsyncImage(
                                model = photo.url,
                                contentDescription = photo.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(210.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(photo.title, color = IvoryWhite, fontWeight = FontWeight.Medium)
                            IconButton(onClick = { vm.togglePhotoHeart(gallery.id, photo.id) }) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Select Photo",
                                    tint = if (isSelected) AntiqueGold else SilverMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyOrdersScreen(vm: StudioViewModel) {
    val bookings by vm.bookings.collectAsState()
    val printOrders by vm.printOrders.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("My Bookings & Orders", color = IvoryWhite, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text("Live updates from A&P Fine Art Photography.", color = SilverMuted, fontSize = 13.sp)
        }

        items(bookings) { b ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(b.id, color = SilverMuted, fontSize = 12.sp)
                        StatusPill(b.status)
                    }
                    Text(b.packageTitle, color = IvoryWhite, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Date: ${b.eventDate} • ${b.eventVenue}", color = RimLightGold, fontSize = 13.sp)
                    Text("Total: ${formatLkr(b.totalAmountLkr)} • Advance: ${formatLkr(b.advanceAmountLkr)}", color = SilverMuted, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(b.paymentStatus)
                        TextButton(onClick = {
                            val msg = Uri.encode("Hi A&P Fine Art Photography! Checking booking ${b.id} (${b.eventDate}).")
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${StudioConfig.WHATSAPP_NUMBER}?text=$msg"))
                            context.startActivity(intent)
                        }) {
                            Text("WhatsApp Studio →", color = EmeraldSuccess)
                        }
                    }
                }
            }
        }

        if (printOrders.isNotEmpty()) {
            item {
                Text("Print & Album Orders", color = RimLightGold, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
            items(printOrders) { o ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(o.id, color = SilverMuted, fontSize = 12.sp)
                            StatusPill(o.status)
                        }
                        Text(formatLkr(o.totalAmountLkr), color = RimLightGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        o.items.forEach { it ->
                            Text("• ${it.title} × ${it.qty}", color = IvoryWhite, fontSize = 13.sp)
                        }
                        Text("Delivery: ${o.deliveryAddress}", color = SilverMuted, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

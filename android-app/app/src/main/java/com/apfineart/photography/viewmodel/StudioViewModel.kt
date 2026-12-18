package com.apfineart.photography.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apfineart.photography.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = StudioRepository(application)

    val isFirebaseReady: Boolean = repo.isFirebaseReady
    val user: StateFlow<AppUser?> = repo.user
    val packages: StateFlow<List<StudioPackage>> = repo.packages
    val products: StateFlow<List<PrintProduct>> = repo.products
    val blockedDates: StateFlow<List<BlockedDate>> = repo.blockedDates
    val bookings: StateFlow<List<ShootBooking>> = repo.bookings
    val printOrders: StateFlow<List<PrintOrder>> = repo.printOrders
    val galleries: StateFlow<List<PrivateGallery>> = repo.galleries

    private val _cart = MutableStateFlow<List<PrintOrderItem>>(emptyList())
    val cart: StateFlow<List<PrintOrderItem>> = _cart.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun signInWithGoogleToken(idToken: String) {
        viewModelScope.launch {
            val res = repo.signInWithGoogleIdToken(idToken)
            res.onSuccess { showToast("Welcome, ${it.displayName}!") }
                .onFailure { showToast("Google Sign-In failed: ${it.localizedMessage}") }
        }
    }

    fun signInDemo(asAdmin: Boolean) {
        repo.signInDemo(asAdmin)
        showToast(if (asAdmin) "Signed in as A&P Admin" else "Signed in as Demo Client")
    }

    fun signOut() {
        repo.signOut()
        showToast("Signed out")
    }

    fun submitBooking(
        pkg: StudioPackage,
        eventDate: String,
        clientName: String,
        clientEmail: String,
        clientPhone: String,
        eventVenue: String,
        paymentMethod: String,
        paymentRef: String,
        notes: String,
        slipUri: Uri?
    ) {
        viewModelScope.launch {
            val slipUrl = if (slipUri != null) repo.uploadBankSlip(slipUri) else ""
            val advance = (pkg.priceLkr * StudioConfig.ADVANCE_PERCENT) / 100
            val created = repo.createBooking(
                ShootBooking(
                    clientName = clientName,
                    clientEmail = clientEmail,
                    clientPhone = clientPhone,
                    packageId = pkg.id,
                    packageTitle = pkg.title,
                    category = pkg.category,
                    eventDate = eventDate,
                    eventVenue = eventVenue,
                    notes = notes,
                    totalAmountLkr = pkg.priceLkr,
                    advanceAmountLkr = advance,
                    paymentMethod = paymentMethod,
                    paymentRef = paymentRef,
                    slipImageUrl = slipUrl,
                    paymentStatus = if (slipUrl.isNotBlank()) "Slip Uploaded" else "Unpaid",
                    status = "Pending"
                )
            )
            showToast("Booking ${created.id} submitted!")
        }
    }

    fun addToCart(product: PrintProduct) {
        val list = _cart.value.toMutableList()
        val idx = list.indexOfFirst { it.productId == product.id }
        if (idx >= 0) {
            list[idx] = list[idx].copy(qty = list[idx].qty + 1)
        } else {
            list.add(
                PrintOrderItem(
                    productId = product.id,
                    title = product.title,
                    size = product.size,
                    qty = 1,
                    priceLkr = product.priceLkr
                )
            )
        }
        _cart.value = list
        showToast("Added ${product.title} to Print Order")
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    fun submitPrintOrder(
        clientName: String,
        clientEmail: String,
        clientPhone: String,
        deliveryAddress: String,
        paymentRef: String,
        slipUri: Uri?
    ) {
        val currentItems = _cart.value
        if (currentItems.isEmpty()) return
        viewModelScope.launch {
            val slipUrl = if (slipUri != null) repo.uploadBankSlip(slipUri) else ""
            val total = currentItems.sumOf { it.priceLkr * it.qty }
            val created = repo.createPrintOrder(
                PrintOrder(
                    clientName = clientName,
                    clientEmail = clientEmail,
                    clientPhone = clientPhone,
                    deliveryAddress = deliveryAddress,
                    items = currentItems,
                    totalAmountLkr = total,
                    paymentMethod = "Bank Transfer",
                    paymentRef = paymentRef,
                    slipImageUrl = slipUrl,
                    paymentStatus = if (slipUrl.isNotBlank()) "Slip Uploaded" else "Unpaid",
                    status = "Pending"
                )
            )
            _cart.value = emptyList()
            showToast("Print Order ${created.id} placed!")
        }
    }

    fun togglePhotoHeart(galleryId: String, photoId: String) {
        viewModelScope.launch {
            repo.toggleGalleryPhotoSelection(galleryId, photoId)
        }
    }

    // ---- ADMIN OPERATIONS ----
    fun adminVerifyBooking(bookingId: String) {
        viewModelScope.launch {
            repo.updateBookingStatus(bookingId, status = "Confirmed", paymentStatus = "Advance Verified")
            showToast("Booking $bookingId confirmed & synced!")
        }
    }

    fun adminUpdateBookingStatus(bookingId: String, status: String) {
        viewModelScope.launch {
            repo.updateBookingStatus(bookingId, status = status)
            showToast("Booking $bookingId -> $status")
        }
    }

    fun adminVerifyPrintOrder(orderId: String) {
        viewModelScope.launch {
            repo.updatePrintOrderStatus(orderId, status = "Printing", paymentStatus = "Verified")
            showToast("Print Order $orderId verified & moved to Printing!")
        }
    }

    fun adminToggleBlockedDate(dateStr: String) {
        viewModelScope.launch {
            repo.toggleBlockedDate(dateStr)
            showToast("Updated availability for $dateStr")
        }
    }

    fun adminUpdatePackagePrice(packageId: String, newTitle: String, newPriceLkr: Long) {
        viewModelScope.launch {
            repo.updatePackagePrice(packageId, newTitle, newPriceLkr)
            showToast("Package updated live!")
        }
    }

    fun adminUpdateProductPrice(productId: String, newTitle: String, newPriceLkr: Long) {
        viewModelScope.launch {
            repo.updateProductPrice(productId, newTitle, newPriceLkr)
            showToast("Print/Album price updated live!")
        }
    }

    fun adminToggleGalleryDownload(galleryId: String) {
        viewModelScope.launch {
            repo.toggleGalleryDownload(galleryId)
            showToast("Gallery download access updated!")
        }
    }

    override fun onCleared() {
        super.onCleared()
        repo.clearListeners()
    }
}

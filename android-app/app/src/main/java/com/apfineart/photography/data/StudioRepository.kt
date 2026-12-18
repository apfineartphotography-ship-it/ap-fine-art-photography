package com.apfineart.photography.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

/**
 * Unified Real-Time Studio Repository.
 *
 * Uses the exact same Cloud Firestore collections as the A&P Website:
 * - packages
 * - products
 * - blockedDates
 * - bookings
 * - printOrders
 * - privateGalleries
 *
 * Automatically runs in Live Firebase Mode once google-services.json is placed in app/,
 * or in Interactive Demo Mode so you can test the APK right away!
 */
class StudioRepository(private val appContext: Context) {

    val isFirebaseReady: Boolean = try {
        FirebaseApp.getApps(appContext).isNotEmpty() || FirebaseApp.initializeApp(appContext) != null
    } catch (_: Exception) {
        false
    }

    private val auth: FirebaseAuth? = if (isFirebaseReady) FirebaseAuth.getInstance() else null
    private val db: FirebaseFirestore? = if (isFirebaseReady) FirebaseFirestore.getInstance() else null

    private val registrations = mutableListOf<ListenerRegistration>()

    private val _user = MutableStateFlow<AppUser?>(null)
    val user: StateFlow<AppUser?> = _user.asStateFlow()

    private val _packages = MutableStateFlow(seedPackages())
    val packages: StateFlow<List<StudioPackage>> = _packages.asStateFlow()

    private val _products = MutableStateFlow(seedProducts())
    val products: StateFlow<List<PrintProduct>> = _products.asStateFlow()

    private val _blockedDates = MutableStateFlow(seedBlockedDates())
    val blockedDates: StateFlow<List<BlockedDate>> = _blockedDates.asStateFlow()

    private val _bookings = MutableStateFlow(seedBookings())
    val bookings: StateFlow<List<ShootBooking>> = _bookings.asStateFlow()

    private val _printOrders = MutableStateFlow(seedPrintOrders())
    val printOrders: StateFlow<List<PrintOrder>> = _printOrders.asStateFlow()

    private val _galleries = MutableStateFlow(seedGalleries())
    val galleries: StateFlow<List<PrivateGallery>> = _galleries.asStateFlow()

    init {
        if (isFirebaseReady && auth != null && db != null) {
            auth.addAuthStateListener { firebaseAuth ->
                val fbUser = firebaseAuth.currentUser
                _user.value = fbUser?.let {
                    val email = it.email.orEmpty()
                    AppUser(
                        uid = it.uid,
                        displayName = it.displayName ?: "Client",
                        email = email,
                        photoUrl = it.photoUrl?.toString().orEmpty(),
                        isAdmin = StudioConfig.ADMIN_EMAILS.contains(email.lowercase())
                    )
                }
            }
            startRealtimeListeners(db)
        }
    }

    private fun startRealtimeListeners(firestore: FirebaseFirestore) {
        registrations += firestore.collection("packages").addSnapshotListener { snap, _ ->
            val list = snap?.documents?.mapNotNull { it.toObject(StudioPackage::class.java)?.copy(id = it.id) }
            if (!list.isNullOrEmpty()) _packages.value = list
        }

        registrations += firestore.collection("products").addSnapshotListener { snap, _ ->
            val list = snap?.documents?.mapNotNull { it.toObject(PrintProduct::class.java)?.copy(id = it.id) }
            if (!list.isNullOrEmpty()) _products.value = list
        }

        registrations += firestore.collection("blockedDates").addSnapshotListener { snap, _ ->
            val list = snap?.documents?.mapNotNull {
                it.toObject(BlockedDate::class.java)?.copy(date = it.id)
            } ?: emptyList()
            _blockedDates.value = list
        }

        registrations += firestore.collection("bookings").addSnapshotListener { snap, _ ->
            val list = snap?.documents?.mapNotNull {
                it.toObject(ShootBooking::class.java)?.copy(id = it.id)
            }?.sortedByDescending { it.createdAt } ?: emptyList()
            _bookings.value = list
        }

        registrations += firestore.collection("printOrders").addSnapshotListener { snap, _ ->
            val list = snap?.documents?.mapNotNull {
                it.toObject(PrintOrder::class.java)?.copy(id = it.id)
            }?.sortedByDescending { it.createdAt } ?: emptyList()
            _printOrders.value = list
        }

        registrations += firestore.collection("privateGalleries").addSnapshotListener { snap, _ ->
            val list = snap?.documents?.mapNotNull {
                it.toObject(PrivateGallery::class.java)?.copy(id = it.id)
            }?.sortedByDescending { it.createdAt } ?: emptyList()
            _galleries.value = list
        }
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<AppUser> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException("Firebase not configured"))
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val fbUser = result.user ?: error("Google Sign-In returned empty user")
            val email = fbUser.email.orEmpty()
            val appUser = AppUser(
                uid = fbUser.uid,
                displayName = fbUser.displayName ?: "Client",
                email = email,
                photoUrl = fbUser.photoUrl?.toString().orEmpty(),
                isAdmin = StudioConfig.ADMIN_EMAILS.contains(email.lowercase())
            )
            _user.value = appUser
            Result.success(appUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signInDemo(asAdmin: Boolean) {
        _user.value = if (asAdmin) {
            AppUser(
                uid = "admin-ap-studio",
                displayName = "A&P Photographer (Admin)",
                email = StudioConfig.STUDIO_EMAIL,
                isAdmin = true
            )
        } else {
            AppUser(
                uid = "demo-client-1",
                displayName = "Kavindu Perera",
                email = "client@demo.lk",
                isAdmin = false
            )
        }
    }

    fun signOut() {
        auth?.signOut()
        _user.value = null
    }

    // 100% Free Spark-Plan Bank Slip Upload (compresses slip to lightweight Data URL stored directly in Firestore — NO card needed!)
    suspend fun uploadBankSlip(uri: Uri): String {
        return try {
            val stream = appContext.contentResolver.openInputStream(uri) ?: return ""
            val original = BitmapFactory.decodeStream(stream)
            stream.close()
            if (original == null) return ""
            val maxDim = 800
            val scale = minOf(1f, maxDim.toFloat() / maxOf(original.width, original.height))
            val resized = Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt().coerceAtLeast(1),
                (original.height * scale).toInt().coerceAtLeast(1),
                true
            )
            val baos = ByteArrayOutputStream()
            resized.compress(Bitmap.CompressFormat.JPEG, 70, baos)
            val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        } catch (_: Exception) {
            ""
        }
    }

    suspend fun createBooking(booking: ShootBooking): ShootBooking {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val id = "BK-$year-${Random.nextInt(1000, 9999)}"
        val record = booking.copy(
            id = id,
            userId = _user.value?.uid ?: "guest",
            createdAt = System.currentTimeMillis()
        )
        if (isFirebaseReady && db != null) {
            db.collection("bookings").document(id).set(record).await()
        } else {
            _bookings.value = listOf(record) + _bookings.value
        }
        return record
    }

    suspend fun updateBookingStatus(id: String, status: String, paymentStatus: String? = null) {
        val updates = mutableMapOf<String, Any>("status" to status)
        if (paymentStatus != null) updates["paymentStatus"] = paymentStatus

        if (isFirebaseReady && db != null) {
            db.collection("bookings").document(id).update(updates).await()
        } else {
            _bookings.value = _bookings.value.map { b ->
                if (b.id == id) b.copy(
                    status = status,
                    paymentStatus = paymentStatus ?: b.paymentStatus
                ) else b
            }
        }
    }

    suspend fun createPrintOrder(order: PrintOrder): PrintOrder {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val id = "PR-$year-${Random.nextInt(1000, 9999)}"
        val record = order.copy(
            id = id,
            userId = _user.value?.uid ?: "guest",
            createdAt = System.currentTimeMillis()
        )
        if (isFirebaseReady && db != null) {
            db.collection("printOrders").document(id).set(record).await()
        } else {
            _printOrders.value = listOf(record) + _printOrders.value
        }
        return record
    }

    suspend fun updatePrintOrderStatus(id: String, status: String, paymentStatus: String? = null) {
        val updates = mutableMapOf<String, Any>("status" to status)
        if (paymentStatus != null) updates["paymentStatus"] = paymentStatus

        if (isFirebaseReady && db != null) {
            db.collection("printOrders").document(id).update(updates).await()
        } else {
            _printOrders.value = _printOrders.value.map { o ->
                if (o.id == id) o.copy(
                    status = status,
                    paymentStatus = paymentStatus ?: o.paymentStatus
                ) else o
            }
        }
    }

    suspend fun toggleBlockedDate(dateStr: String, reason: String = "Blocked by Photographer") {
        val exists = _blockedDates.value.any { it.date == dateStr }
        if (isFirebaseReady && db != null) {
            val docRef = db.collection("blockedDates").document(dateStr)
            if (exists) {
                docRef.delete().await()
            } else {
                docRef.set(
                    BlockedDate(
                        date = dateStr,
                        reason = reason,
                        blockedBy = _user.value?.email ?: StudioConfig.STUDIO_EMAIL
                    )
                ).await()
            }
        } else {
            _blockedDates.value = if (exists) {
                _blockedDates.value.filterNot { it.date == dateStr }
            } else {
                _blockedDates.value + BlockedDate(date = dateStr, reason = reason)
            }
        }
    }

    suspend fun toggleGalleryPhotoSelection(galleryId: String, photoId: String) {
        val gallery = _galleries.value.firstOrNull { it.id == galleryId } ?: return
        val next = gallery.selectedPhotoIds.toMutableSet()
        if (!next.add(photoId)) next.remove(photoId)
        val updated = next.toList()

        if (isFirebaseReady && db != null) {
            db.collection("privateGalleries").document(galleryId)
                .update("selectedPhotoIds", updated).await()
        } else {
            _galleries.value = _galleries.value.map { g ->
                if (g.id == galleryId) g.copy(selectedPhotoIds = updated) else g
            }
        }
    }

    suspend fun updatePackagePrice(packageId: String, newTitle: String, newPriceLkr: Long) {
        if (isFirebaseReady && db != null) {
            db.collection("packages").document(packageId)
                .update(mapOf("title" to newTitle, "priceLkr" to newPriceLkr)).await()
        } else {
            _packages.value = _packages.value.map { p ->
                if (p.id == packageId) p.copy(title = newTitle, priceLkr = newPriceLkr) else p
            }
        }
    }

    suspend fun updateProductPrice(productId: String, newTitle: String, newPriceLkr: Long) {
        if (isFirebaseReady && db != null) {
            db.collection("products").document(productId)
                .update(mapOf("title" to newTitle, "priceLkr" to newPriceLkr)).await()
        } else {
            _products.value = _products.value.map { p ->
                if (p.id == productId) p.copy(title = newTitle, priceLkr = newPriceLkr) else p
            }
        }
    }

    suspend fun toggleGalleryDownload(galleryId: String) {
        val gallery = _galleries.value.firstOrNull { it.id == galleryId } ?: return
        val next = !gallery.downloadUnlocked
        if (isFirebaseReady && db != null) {
            db.collection("privateGalleries").document(galleryId)
                .update("downloadUnlocked", next).await()
        } else {
            _galleries.value = _galleries.value.map { g ->
                if (g.id == galleryId) g.copy(downloadUnlocked = next) else g
            }
        }
    }

    fun clearListeners() {
        registrations.forEach { it.remove() }
        registrations.clear()
    }

    companion object {
        private fun futureDate(daysAhead: Int): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, daysAhead)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }

        private fun seedPackages() = listOf(
            StudioPackage(
                id = "pkg-wedding-royal",
                title = "Royal Fine-Art Wedding",
                category = "Weddings",
                priceLkr = 185_000,
                duration = "Full Day (12 Hours)",
                description = "Full wedding coverage, 500+ edited fine-art photos, 12x18 heirloom album & private gallery.",
                features = listOf("Full-day coverage", "500+ edited photos", "12x18 Luxury Leather Album", "Private proofing gallery"),
                featured = true
            ),
            StudioPackage(
                id = "pkg-wedding-intimate",
                title = "Intimate Engagement / Homecoming",
                category = "Weddings",
                priceLkr = 95_000,
                duration = "6 Hours",
                description = "Warm editorial storytelling for engagements & homecomings with 10x15 album.",
                features = listOf("6 hours coverage", "250+ edited photos", "10x15 Fine-Art Album")
            ),
            StudioPackage(
                id = "pkg-event-celebration",
                title = "Anniversary & Birthday Story",
                category = "Events",
                priceLkr = 55_000,
                duration = "4 Hours",
                description = "Candid evening & golden-hour celebration photography delivered in 7 days.",
                features = listOf("4 hours coverage", "150+ edited photos", "Online family gallery")
            ),
            StudioPackage(
                id = "pkg-portrait-studio",
                title = "Low-Key Fine Art Portrait",
                category = "Portraits",
                priceLkr = 35_000,
                duration = "2 Hours",
                description = "Dramatic studio or outdoor fine-art portrait session with 2 museum prints.",
                features = listOf("2 hours studio session", "30 master-retouched photos", "2 Archival 12x18 prints")
            )
        )

        private fun seedProducts() = listOf(
            PrintProduct(
                id = "prod-album-heirloom",
                title = "Heirloom Flush-Mount Album",
                category = "Albums",
                size = "12×18 in • 60 Pages • Linen & Gold Foil",
                priceLkr = 42_000,
                description = "Handcrafted lay-flat archival wedding & event album with gold embossing."
            ),
            PrintProduct(
                id = "prod-frame-gallery",
                title = "Brushed Gold Gallery Frame",
                category = "Frames",
                size = "16×24 in • Museum Anti-Glare Glass",
                priceLkr = 16_500,
                description = "Cotton rag fine-art print framed in matte black wood & brushed gold."
            ),
            PrintProduct(
                id = "prod-prints-box",
                title = "Fine Art Cotton Print Box",
                category = "Prints",
                size = "25 Prints (6×8 in) • Black Linen Box",
                priceLkr = 12_500,
                description = "25 velvety matte cotton archival prints in a magnetic keepsake box."
            )
        )

        private fun seedBlockedDates() = listOf(
            BlockedDate(date = futureDate(5), reason = "Editing & Color Grading Day"),
            BlockedDate(date = futureDate(12), reason = "Outstation Wedding Reserved")
        )

        private fun seedBookings() = listOf(
            ShootBooking(
                id = "BK-2026-101",
                userId = "demo-client-1",
                clientName = "Kavindu & Nethmi Perera",
                clientEmail = "client@demo.lk",
                clientPhone = "+94 77 456 7890",
                packageId = "pkg-wedding-royal",
                packageTitle = "Royal Fine-Art Wedding",
                category = "Weddings",
                eventDate = futureDate(9),
                eventVenue = "Shangri-La Colombo",
                totalAmountLkr = 185_000,
                advanceAmountLkr = 55_500,
                paymentMethod = "Bank Transfer",
                paymentRef = "COM-8849201",
                paymentStatus = "Slip Uploaded",
                status = "Pending"
            )
        )

        private fun seedPrintOrders() = listOf(
            PrintOrder(
                id = "PR-2026-201",
                userId = "demo-client-1",
                clientName = "Kavindu & Nethmi Perera",
                clientEmail = "client@demo.lk",
                clientPhone = "+94 77 456 7890",
                deliveryAddress = "42 Park Road, Colombo 05",
                items = listOf(
                    PrintOrderItem("prod-album-heirloom", "Heirloom Flush-Mount Album", "12×18 in", 1, 42_000)
                ),
                totalAmountLkr = 42_000,
                paymentMethod = "Bank Transfer",
                paymentStatus = "Verified",
                status = "Printing"
            )
        )

        private fun seedGalleries() = listOf(
            PrivateGallery(
                id = "gal-anniversary-2026",
                title = "A Timeless Celebration — Anniversary Album",
                eventDate = futureDate(-14),
                clientEmail = "client@demo.lk",
                accessCode = "AP2026",
                downloadUnlocked = true,
                photos = listOf(
                    GalleryPhoto("ph-1", "Golden Hour Couple Walk", "https://images.unsplash.com/photo-1519741497674-611481863552?w=900"),
                    GalleryPhoto("ph-2", "Low-Key Studio Portrait", "https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?w=900"),
                    GalleryPhoto("ph-3", "Evening Candlelight Toast", "https://images.unsplash.com/photo-1511795409834-ef04bbd61622?w=900")
                ),
                selectedPhotoIds = listOf("ph-1")
            )
        )
    }
}

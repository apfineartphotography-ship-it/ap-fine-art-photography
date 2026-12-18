package com.apfineart.photography.data

object StudioConfig {
    const val BRAND_NAME = "A&P Fine Art Photography"
    const val MONOGRAM = "Λ & P"
    const val TAGLINE = "Framing Timeless Stories"
    const val WHATSAPP_NUMBER = "94707700818"
    const val STUDIO_EMAIL = "apfineartphotography@gmail.com"
    const val BANK_NAME = "Commercial Bank of Ceylon PLC"
    const val ACCOUNT_NAME = "A&P Fine Art Photography"
    const val ACCOUNT_NO = "8001 2345 6789"
    const val ADVANCE_PERCENT = 30

    val ADMIN_EMAILS = setOf(
        "apfineartphotography@gmail.com"
    )
}

data class AppUser(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val isAdmin: Boolean = false
)

data class StudioPackage(
    val id: String = "",
    val title: String = "",
    val category: String = "Weddings",
    val priceLkr: Long = 0L,
    val duration: String = "",
    val description: String = "",
    val features: List<String> = emptyList(),
    val featured: Boolean = false
)

data class PrintProduct(
    val id: String = "",
    val title: String = "",
    val category: String = "Albums",
    val size: String = "",
    val priceLkr: Long = 0L,
    val description: String = "",
    val imageUrl: String = "",
    val inStock: Boolean = true
)

data class BlockedDate(
    val date: String = "",
    val reason: String = "Blocked by Studio",
    val blockedBy: String = StudioConfig.STUDIO_EMAIL
)

data class ShootBooking(
    val id: String = "",
    val userId: String = "",
    val clientName: String = "",
    val clientEmail: String = "",
    val clientPhone: String = "",
    val packageId: String = "",
    val packageTitle: String = "",
    val category: String = "",
    val eventDate: String = "",
    val eventVenue: String = "",
    val notes: String = "",
    val totalAmountLkr: Long = 0L,
    val advanceAmountLkr: Long = 0L,
    val paymentMethod: String = "Bank Transfer",
    val paymentRef: String = "",
    val slipImageUrl: String = "",
    val paymentStatus: String = "Unpaid",
    val status: String = "Pending",
    val createdAt: Long = System.currentTimeMillis()
)

data class PrintOrderItem(
    val productId: String = "",
    val title: String = "",
    val size: String = "",
    val qty: Int = 1,
    val priceLkr: Long = 0L
)

data class PrintOrder(
    val id: String = "",
    val userId: String = "",
    val clientName: String = "",
    val clientEmail: String = "",
    val clientPhone: String = "",
    val deliveryAddress: String = "",
    val items: List<PrintOrderItem> = emptyList(),
    val totalAmountLkr: Long = 0L,
    val paymentMethod: String = "Bank Transfer",
    val paymentRef: String = "",
    val slipImageUrl: String = "",
    val paymentStatus: String = "Unpaid",
    val status: String = "Pending",
    val createdAt: Long = System.currentTimeMillis()
)

data class GalleryPhoto(
    val id: String = "",
    val title: String = "",
    val url: String = ""
)

data class PrivateGallery(
    val id: String = "",
    val title: String = "",
    val eventDate: String = "",
    val clientEmail: String = "",
    val accessCode: String = "",
    val downloadUnlocked: Boolean = false,
    val photos: List<GalleryPhoto> = emptyList(),
    val selectedPhotoIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

fun formatLkr(amount: Long): String {
    return "LKR %,d".format(amount)
}

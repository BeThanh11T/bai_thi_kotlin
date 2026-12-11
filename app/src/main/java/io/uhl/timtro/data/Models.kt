package io.uhl.timtro.data

import kotlin.math.roundToInt

data class University(
    val id: String,
    val name: String,
    val shortName: String,
    val address: String
)

enum class UserRole(val label: String) {
    STUDENT("Sinh viên"),
    LANDLORD("Chủ trọ"),
    ADMIN("Admin duyệt")
}

enum class VerificationStatus(val label: String) {
    NONE("Chưa gửi xác minh"),
    PENDING("Đang chờ Admin duyệt"),
    APPROVED("Đã được Admin xác minh"),
    REJECTED("Bị từ chối")
}

data class UserProfile(
    val id: String = "",
    val username: String = "",
    val password: String = "123456",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.STUDENT,
    val landlordVerified: Boolean = false, // Có tích xanh chủ trọ sau khi Admin xác minh
    val studentCardVerified: Boolean = false, // Sinh viên đã up thẻ SV và được Admin duyệt để đăng pass trọ
    val verificationStatus: VerificationStatus = VerificationStatus.NONE,
    val studentIdCode: String = "",
    val studentUniversityName: String = "",
    val studentCardImageBase64: String = "",
    val landlordAddressProof: String = "",
    val createdByAdmin: String = ""
)

enum class Amenity(val label: String, val shortLabel: String) {
    WIFI("Wifi tốc độ cao", "Wifi"),
    WASHING_MACHINE("Máy giặt", "Máy giặt"),
    COOKING_SPACE("Không gian nấu ăn", "Nấu ăn"),
    PRIVATE_BALCONY("Ban công riêng", "Ban công riêng"),
    SHARED_BALCONY("Ban công chung", "Ban công chung"),
    AIR_CONDITIONER("Điều hòa", "Điều hòa"),
    WATER_HEATER("Bình nóng lạnh", "Nóng lạnh"),
    PARKING("Chỗ để xe an ninh", "Để xe")
}

enum class ListingType(val label: String) {
    LANDLORD_RENTAL("Chủ trọ cho thuê"),
    STUDENT_PASS("Sinh viên pass lại trọ")
}

enum class DistanceFilter(val label: String) {
    ALL("Tất cả khoảng cách"),
    UNDER_1KM("Dưới 1km"),
    FROM_1_TO_5KM("1 - 5km"),
    FROM_5_TO_10KM("5 - 10km"),
    OVER_10KM("Trên 10km");

    fun matches(distanceKm: Double): Boolean = when (this) {
        ALL -> true
        UNDER_1KM -> distanceKm < 1.0
        FROM_1_TO_5KM -> distanceKm in 1.0..5.0
        FROM_5_TO_10KM -> distanceKm > 5.0 && distanceKm <= 10.0
        OVER_10KM -> distanceKm > 10.0
    }
}

enum class PriceSortOrder(val label: String) {
    NONE("Mặc định"),
    LOW_TO_HIGH("Giá: Thấp đến cao"),
    HIGH_TO_LOW("Giá: Cao đến thấp")
}

enum class LandlordShareFilter(val label: String) {
    ALL("Tất cả loại hình"),
    NOT_WITH_LANDLORD("Không chung chủ"),
    WITH_LANDLORD("Chung chủ")
}

enum class BalconyFilter(val label: String) {
    ALL("Tất cả ban công"),
    PRIVATE_ONLY("Ban công riêng"),
    SHARED_ONLY("Ban công chung")
}

data class RoomListing(
    val id: String = "",
    val title: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerPhone: String = "",
    val sellerIsVerifiedLandlord: Boolean = false,
    val sellerIsVerifiedStudent: Boolean = false,
    val listingType: ListingType = ListingType.LANDLORD_RENTAL,
    val priceMillion: Double = 2.0, // VD: 2.2 = 2.200.000đ/tháng
    val distancesByUniversity: Map<String, Double> = emptyMap(),
    val withLandlord: Boolean = false, // true = Chung chủ, false = Không chung chủ
    val maxOccupants: Int = 2,
    val areaM2: Int = 22,
    val minContractMonths: Int = 6, // Giới hạn tối thiểu thời gian hợp đồng thuê trọ (tháng)
    val availableRooms: Int = 1, // Số lượng phòng trống
    val address: String = "",
    val description: String = "",
    val amenities: List<Amenity> = emptyList(), // Mỗi tiêu chí tiện ích = 1 sao khi hiển thị
    val electricityCost: String = "3.500đ / kWh",
    val waterCost: String = "60.000đ / người/tháng",
    val trashCost: String = "20.000đ / phòng/tháng",
    val internetCost: String = "50.000đ / phòng/tháng",
    val otherCosts: String = "Miễn phí để xe, giờ giấc tự do",
    val imagesBase64: List<String> = emptyList(),
    val visualPaletteIndex: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    /**
     * Mỗi tiêu chí tiện ích đạt được sẽ tính là 1 sao khi hiển thị
     */
    val amenityStarCount: Int
        get() = amenities.size

    fun distanceTo(universityId: String): Double {
        return distancesByUniversity[universityId] ?: 3.5
    }

    /**
     * Hiển thị khoảng cách gọn trong ngoặc ví dụ (7km) hoặc (0.8km)
     */
    fun formattedDistanceCompact(universityId: String): String {
        val d = distanceTo(universityId)
        return if (d >= 1.0 && (d * 10).roundToInt() % 10 == 0) {
            "(${d.roundToInt()}km)"
        } else {
            "(${String.format("%.1f", d)}km)"
        }
    }

    fun formattedPrice(): String {
        val vnd = (priceMillion * 1_000_000).roundToInt()
        return if (vnd % 1_000_000 == 0) {
            "${vnd / 1_000_000} triệu/tháng"
        } else {
            "${String.format("%.1f", priceMillion)}tr/tháng"
        }
    }
}

enum class BookingStatus(val label: String) {
    PENDING_24H("Chờ người bán xác nhận (trong 24h)"),
    CONFIRMED("Đã xác nhận giữ chỗ / Đã thuê"),
    EXPIRED_24H("Quá 24h không xác nhận - Đã bỏ chỗ"),
    CANCELLED("Đã hủy giữ chỗ")
}

data class BookingHold(
    val id: String = "",
    val roomId: String = "",
    val roomTitle: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerPhone: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val expiresAtMillis: Long = System.currentTimeMillis() + 24L * 3600L * 1000L,
    val status: BookingStatus = BookingStatus.PENDING_24H
) {
    fun effectiveStatus(nowMillis: Long = System.currentTimeMillis()): BookingStatus {
        return if (status == BookingStatus.PENDING_24H && nowMillis >= expiresAtMillis) {
            BookingStatus.EXPIRED_24H
        } else {
            status
        }
    }

    fun remainingTimeText(nowMillis: Long = System.currentTimeMillis()): String {
        val eff = effectiveStatus(nowMillis)
        if (eff == BookingStatus.CONFIRMED) return "Đã xác nhận thành công"
        if (eff == BookingStatus.EXPIRED_24H) return "Quá hạn 24h (Đã tự động bỏ chỗ)"
        if (eff == BookingStatus.CANCELLED) return "Đã hủy"
        val diff = (expiresAtMillis - nowMillis).coerceAtLeast(0L)
        val hours = diff / (3600L * 1000L)
        val minutes = (diff % (3600L * 1000L)) / (60L * 1000L)
        val seconds = (diff % (60L * 1000L)) / 1000L
        return String.format("Còn %02dh:%02dp:%02ds để người bán xác nhận", hours, minutes, seconds)
    }
}

data class SellerReview(
    val id: String = "",
    val sellerId: String = "",
    val roomId: String = "",
    val reviewerId: String = "",
    val reviewerName: String = "",
    val isAnonymous: Boolean = false,
    val rating: Int = 5,
    val comment: String = "",
    val roomTitle: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val displayAuthorName: String
        get() = if (isAnonymous) "Người thuê ẩn danh" else reviewerName
}

data class ChatMessage(
    val id: String = "",
    val roomId: String = "",
    val roomTitle: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val receiverId: String = "",
    val receiverName: String = "",
    val content: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
    val sendStatus: String = "SENT" // "SENT" hoặc "FAILED_OFFLINE"
)

data class RoomReport(
    val id: String = "",
    val roomId: String = "",
    val roomTitle: String = "",
    val sellerId: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val reason: String = "",
    val description: String = "",
    val evidenceImageBase64: String = "",
    val status: String = "PENDING", // "PENDING", "RESOLVED"
    val createdAtMillis: Long = System.currentTimeMillis()
)

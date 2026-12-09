package io.uhl.timtro.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.uhl.timtro.data.BookingStatus
import io.uhl.timtro.data.RoomListing
import io.uhl.timtro.data.TimTroRepository
import io.uhl.timtro.data.UserRole
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomDetailScreen(
    room: RoomListing,
    repository: TimTroRepository,
    onBack: () -> Unit,
    onSellerClick: (String) -> Unit,
    onChatClick: (RoomListing) -> Unit
) {
    val selectedUni = repository.selectedUniversity ?: repository.universities.first()
    var selectedImageIndex by remember { mutableIntStateOf(0) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val currentUser = repository.currentUser
    val isOwnRoom = currentUser.id == room.sellerId
    val isLandlordRole = currentUser.role == UserRole.LANDLORD

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val roomBookings = repository.bookings.filter { it.roomId == room.id }
    val activeHold = roomBookings.firstOrNull()
    val roomMessagesCount = repository.messages.count { it.roomId == room.id }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isOwnRoom) {
                    // Chủ trọ / người bán đang xem chính bài đăng của mình -> Không được tự thuê trọ của mình!
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onChatClick(room) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Hộp thư khách hỏi phòng ($roomMessagesCount)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Phòng của bạn\n(Không tự thuê)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onChatClick(room) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chat người bán", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        val isRoomAvailable = activeHold == null ||
                            activeHold.effectiveStatus(nowMillis) == BookingStatus.EXPIRED_24H ||
                            activeHold.effectiveStatus(nowMillis) == BookingStatus.CANCELLED

                        val canRent = isRoomAvailable && !isLandlordRole

                        Button(
                            onClick = {
                                if (canRent) {
                                    repository.createBookingHold24h(room)
                                    nowMillis = System.currentTimeMillis()
                                }
                            },
                            enabled = canRent,
                            modifier = Modifier.weight(1.25f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PriceRed
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isLandlordRole -> "Chủ trọ không thuê"
                                    isRoomAvailable -> "Thuê trọ (Giữ chỗ 24h)"
                                    else -> "Đang giữ chỗ"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. TIÊU ĐỀ: Tên trọ + nút quay lại
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                }
                Text(
                    text = room.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            // 2. ĐẦY ĐỦ TÊN NGƯỜI BÁN BÊN DƯỚI (Bố cục FlowRow gọn đẹp, không bao giờ bị ép chữ dọc)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSellerClick(room.sellerId) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Người đăng / Người bán (Ấn để xem đánh giá & bài đã đăng):",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = room.sellerName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            if (room.sellerIsVerifiedLandlord) {
                                VerifiedBlueBadge(text = "Tích xanh Admin")
                            } else if (room.sellerIsVerifiedStudent) {
                                VerifiedStudentBadge()
                            }
                        }
                        Text(
                            text = "SĐT: ${room.sellerPhone} • Loại: ${room.listingType.label}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. BÊN DƯỚI LÀ HÌNH ẢNH PHÒNG TRỌ
            val images = room.imagesBase64
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Base64OrFallbackImage(
                    base64 = images.getOrNull(selectedImageIndex),
                    fallbackTitle = room.title,
                    paletteIndex = room.visualPaletteIndex,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = Color(0xAA000000),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Ảnh ${selectedImageIndex + 1}/${images.size.coerceAtLeast(1)}",
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if (images.size > 1) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    images.forEachIndexed { idx, imgBase64 ->
                        Box(
                            modifier = Modifier
                                .size(width = 84.dp, height = 58.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedImageIndex = idx }
                        ) {
                            Base64OrFallbackImage(
                                base64 = imgBase64,
                                fallbackTitle = room.title,
                                paletteIndex = idx,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Trạng thái giữ chỗ 24h (nếu có)
            if (activeHold != null) {
                val effStatus = activeHold.effectiveStatus(nowMillis)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when (effStatus) {
                            BookingStatus.CONFIRMED -> Color(0xFFDCFCE7)
                            BookingStatus.EXPIRED_24H -> Color(0xFFFEE2E2)
                            else -> Color(0xFFFEF3C7)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Trạng thái Giữ chỗ (Quy tắc xác nhận trong 24h):",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "• Người giữ chỗ: ${activeHold.buyerName} (${activeHold.buyerPhone})",
                            fontSize = 13.sp,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "• Trạng thái: ${effStatus.label}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "• Thời gian: ${activeHold.remainingTimeText(nowMillis)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFB45309)
                        )

                        if (effStatus == BookingStatus.PENDING_24H) {
                            val isSellerOrAdmin = repository.currentUser.id == room.sellerId ||
                                repository.currentUser.role == UserRole.ADMIN
                            val isBuyer = repository.currentUser.id == activeHold.buyerId

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (isSellerOrAdmin) {
                                    Button(
                                        onClick = {
                                            repository.confirmBookingWithin24h(activeHold.id)
                                            nowMillis = System.currentTimeMillis()
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Xác nhận cho thuê (trong 24h)", fontSize = 12.sp)
                                    }
                                }
                                if (isBuyer || isSellerOrAdmin) {
                                    OutlinedButton(
                                        onClick = {
                                            repository.cancelOrRejectBooking(activeHold.id)
                                            nowMillis = System.currentTimeMillis()
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (isSellerOrAdmin) "Từ chối giữ chỗ" else "Hủy giữ chỗ",
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. THÔNG TIN CHI TIẾT PHÒNG & SỐ NGƯỜI Ở TỐI ĐA
            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = room.formattedPrice(),
                            color = PriceRed,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Cách ${selectedUni.shortName}: ${room.formattedDistanceCompact(selectedUni.id)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider()

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Địa chỉ: ${room.address}", fontSize = 14.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Số người ở tối đa: Tối đa ${room.maxOccupants} người / phòng (${room.areaM2}m²)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hình thức ở: ${if (room.withLandlord) "Chung chủ" else "Không chung chủ (Giờ giấc tự do)"}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    Text(
                        text = room.description,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 5. TIỆN ÍCH PHÒNG TRỌ (MỖI TIÊU CHÍ = 1 SAO)
            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tiện ích phòng trọ (Mỗi tiêu chí = 1 sao ★)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    AmenityStarsBadge(starCount = room.amenityStarCount, compact = false)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        room.amenities.forEach { amenity ->
                            Surface(
                                color = StarGold.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = StarGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${amenity.label} (+1★)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. CÁC CHI PHÍ TIỀN ĐIỆN, TIỀN NƯỚC, TIỀN RÁC, TIỀN MẠNG...
            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Bảng chi phí dịch vụ (Điện, Nước, Rác, Mạng...)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    CostRowItem(
                        icon = Icons.Filled.Bolt,
                        label = "Tiền điện:",
                        value = room.electricityCost
                    )
                    CostRowItem(
                        icon = Icons.Filled.WaterDrop,
                        label = "Tiền nước:",
                        value = room.waterCost
                    )
                    CostRowItem(
                        icon = Icons.Filled.DeleteOutline,
                        label = "Tiền rác:",
                        value = room.trashCost
                    )
                    CostRowItem(
                        icon = Icons.Filled.Wifi,
                        label = "Tiền mạng / Wifi:",
                        value = room.internetCost
                    )
                    CostRowItem(
                        icon = Icons.Filled.CheckCircle,
                        label = "Chi phí & Quy định khác:",
                        value = room.otherCosts
                    )
                }
            }
        }
    }
}

@Composable
private fun CostRowItem(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.width(140.dp)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * MÀN HÌNH KHI ẤN VÀO NGƯỜI BÁN:
 * - Hiển thị thông tin xác minh (Tích xanh chủ trọ / Thẻ sinh viên đã duyệt)
 * - Phần đánh giá: Chỉ những người đã từng thuê mới được đánh giá & có thể đánh giá ẩn danh
 * - Danh sách các bài đăng từng đăng của người bán đó
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SellerProfileScreen(
    sellerId: String,
    repository: TimTroRepository,
    onBack: () -> Unit,
    onRoomClick: (RoomListing) -> Unit
) {
    val seller = repository.getUserById(sellerId)
    val sellerRooms = repository.rooms.filter { it.sellerId == sellerId }
    val sellerReviews = repository.reviews.filter { it.sellerId == sellerId }
    val selectedUni = repository.selectedUniversity ?: repository.universities.first()

    val hasRentedFromSeller = repository.hasUserRentedFromSeller(
        userId = repository.currentUser.id,
        sellerId = sellerId
    )

    var ratingInput by remember { mutableIntStateOf(5) }
    var commentInput by remember { mutableStateOf("") }
    var isAnonymousInput by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                }
                Text(
                    text = "Hồ sơ người bán & Đánh giá",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp
                )
            }
        }

        // Thông tin người bán
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = seller?.fullName ?: "Người bán",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        if (seller?.landlordVerified == true) {
                            VerifiedBlueBadge(text = "Chủ trọ tích xanh")
                        } else if (seller?.studentCardVerified == true) {
                            VerifiedStudentBadge()
                        }
                    }
                    Text(
                        text = "Vai trò: ${seller?.role?.label ?: "Chủ trọ"} • SĐT: ${seller?.phone ?: ""}",
                        fontSize = 13.sp
                    )
                    val avgRating = if (sellerReviews.isNotEmpty()) {
                        sellerReviews.map { it.rating }.average()
                    } else 5.0
                    Text(
                        text = "Điểm uy tín: ${String.format("%.1f", avgRating)} ★ (${sellerReviews.size} đánh giá) • Đã đăng ${sellerRooms.size} bài",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFFB45309)
                    )
                }
            }
        }

        // Khu vực Gửi đánh giá (Chỉ người đã từng thuê mới được đánh giá + có chế độ Ẩn danh)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Viết đánh giá cho người bán",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    if (hasRentedFromSeller) {
                        Surface(
                            color = Color(0xFFDCFCE7),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "✓ Bạn đã từng thuê trọ của người bán này nên được quyền gửi đánh giá.",
                                color = Color(0xFF166534),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Chất lượng:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(8.dp))
                            (1..5).forEach { star ->
                                IconButton(
                                    onClick = { ratingInput = star },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = "$star sao",
                                        tint = if (star <= ratingInput) StarGold else Color.LightGray
                                    )
                                }
                            }
                            Text("($ratingInput/5 sao)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedTextField(
                            value = commentInput,
                            onValueChange = { commentInput = it },
                            label = { Text("Nội dung đánh giá thực tế sau khi thuê...") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isAnonymousInput = !isAnonymousInput }
                        ) {
                            Checkbox(
                                checked = isAnonymousInput,
                                onCheckedChange = { isAnonymousInput = it }
                            )
                            Text(
                                text = "Đánh giá ẩn danh (Hiển thị tên là \"Người thuê ẩn danh\")",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        if (feedbackBanner != null) {
                            Text(
                                text = feedbackBanner!!,
                                color = PassStudentGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                if (commentInput.isNotBlank()) {
                                    repository.addSellerReview(
                                        sellerId = sellerId,
                                        rating = ratingInput,
                                        comment = commentInput,
                                        isAnonymous = isAnonymousInput
                                    )
                                    commentInput = ""
                                    feedbackBanner = "Đã gửi đánh giá thành công!"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Gửi đánh giá")
                        }
                    } else {
                        Surface(
                            color = Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "🔒 Chỉ những người đã từng thuê trọ của người bán này (đơn giữ chỗ đã được người bán xác nhận) mới được phép đánh giá.",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF92400E)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Danh sách đánh giá từ người từng thuê
        item {
            Text(
                text = "Đánh giá từ người từng thuê (${sellerReviews.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        items(sellerReviews, key = { it.id }) { rev ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = rev.displayAuthorName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Row {
                            repeat(rev.rating) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Phòng đã thuê: ${rev.roomTitle}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = rev.comment,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Danh sách các bài đăng từng đăng của người bán này
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Danh sách các bài đăng từng đăng (${sellerRooms.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        items(sellerRooms, key = { it.id }) { room ->
            RoomListItemCard(
                room = room,
                selectedUniversityId = selectedUni.id,
                onClick = { onRoomClick(room) }
            )
        }
    }
}

/**
 * MÀN HÌNH CHAT VỚI NGƯỜI BÁN (TỰ ĐỘNG ĐẨY KHUNG NHẬP & TIN NHẮN LÊN TRÊN BÀN PHÍM)
 */
@Composable
fun ChatWithSellerScreen(
    room: RoomListing,
    repository: TimTroRepository,
    onBack: () -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    val roomMessages = repository.messages.filter { it.roomId == room.id }
    val listState = rememberLazyListState()
    val timeFormat = remember { SimpleDateFormat("HH:mm dd/MM", Locale.getDefault()) }

    // Tự động cuộn xuống tin nhắn mới nhất khi mở chat hoặc khi gửi tin nhắn mới
    LaunchedEffect(roomMessages.size) {
        if (roomMessages.isNotEmpty()) {
            listState.animateScrollToItem(roomMessages.lastIndex)
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding() // Tự động đẩy khung nhập tin nhắn và danh sách chat lên trên bàn phím Laban Key
        ) {
            // Thanh tiêu đề cuộc trò chuyện
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Chat: ${room.sellerName}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            if (room.sellerIsVerifiedLandlord) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = VerifiedBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = "Phòng: ${room.title} • Giá: ${room.formattedPrice()}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Danh sách tin nhắn (co giãn theo chiều cao bàn phím)
            if (roomMessages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        )
                    ) {
                        Text(
                            text = "Chưa có tin nhắn nào cho phòng này.\nHãy nhập tin nhắn bên dưới để hỏi phòng hoặc hẹn lịch xem trọ với ${room.sellerName}!",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(roomMessages, key = { it.id }) { msg ->
                        val isMe = msg.senderId == repository.currentUser.id
                        Column(
                            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = if (isMe) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = RoundedCornerShape(
                                    topStart = 14.dp,
                                    topEnd = 14.dp,
                                    bottomStart = if (isMe) 14.dp else 4.dp,
                                    bottomEnd = if (isMe) 4.dp else 14.dp
                                ),
                                modifier = Modifier.widthIn(max = 290.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${msg.senderName} • ${timeFormat.format(Date(msg.timestampMillis))}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isMe) Color.White.copy(alpha = 0.85f)
                                        else MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = msg.content,
                                        fontSize = 14.sp,
                                        color = if (isMe) Color.White
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Khung nhập tin nhắn nằm ngay trên bàn phím
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        placeholder = { Text("Nhập tin nhắn hỏi phòng...", fontSize = 14.sp) },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f),
                        maxLines = 3
                    )
                    Button(
                        onClick = {
                            if (messageInput.isNotBlank()) {
                                repository.sendChatMessage(
                                    room = room,
                                    receiverId = room.sellerId,
                                    receiverName = room.sellerName,
                                    content = messageInput
                                )
                                messageInput = ""
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Gửi",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Gửi", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

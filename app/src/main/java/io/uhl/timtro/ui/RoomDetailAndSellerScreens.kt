package io.uhl.timtro.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.uhl.timtro.data.Amenity
import io.uhl.timtro.data.BookingStatus
import io.uhl.timtro.data.ImageUtils
import io.uhl.timtro.data.RoomListing
import io.uhl.timtro.data.TimTroRepository
import io.uhl.timtro.data.UserRole
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomDetailScreen(
    room: RoomListing,
    repository: TimTroRepository,
    onBack: () -> Unit,
    onSellerClick: (String) -> Unit
) {
    val selectedUni = repository.selectedUniversity ?: repository.universities.first()
    var selectedImageIndex by remember { mutableIntStateOf(0) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val currentUser = repository.currentUser
    val isOwnRoom = currentUser.id == room.sellerId
    val isLandlordRole = currentUser.role == UserRole.LANDLORD
    val canManageRoom = isOwnRoom || currentUser.role == UserRole.ADMIN

    var holdLimitErrorDialog by remember { mutableStateOf<String?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val roomBookings = repository.bookings.filter { it.roomId == room.id }
    val activeHold = roomBookings.firstOrNull()

    // Dialog thông báo giới hạn giữ chỗ (tối đa 2 trọ khác nhau / ngày)
    if (holdLimitErrorDialog != null) {
        AlertDialog(
            onDismissRequest = { holdLimitErrorDialog = null },
            title = { Text("Không thể giữ chỗ", fontWeight = FontWeight.Bold) },
            text = { Text(holdLimitErrorDialog!!) },
            confirmButton = {
                Button(onClick = { holdLimitErrorDialog = null }) {
                    Text("Đã hiểu")
                }
            }
        )
    }

    // Dialog Chỉnh sửa thông tin trọ (Chủ trọ hoặc Admin)
    if (showEditDialog) {
        EditRoomDialog(
            room = room,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                repository.updateRoomListing(updated)
                showEditDialog = false
            }
        )
    }

    // Dialog Xác nhận xoá trọ (Chủ trọ hoặc Admin)
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Xác nhận xoá phòng trọ", fontWeight = FontWeight.Bold) },
            text = { Text("Bạn có chắc chắn muốn xoá bài đăng \"${room.title}\" khỏi hệ thống không?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        repository.deleteRoomListing(room.id)
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PriceRed)
                ) {
                    Text("Xoá trọ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Huỷ")
                }
            }
        )
    }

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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Phòng của bạn (Không tự đặt thuê)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isRoomAvailable = activeHold == null ||
                            activeHold.effectiveStatus(nowMillis) == BookingStatus.EXPIRED_24H ||
                            activeHold.effectiveStatus(nowMillis) == BookingStatus.CANCELLED

                        val canRent = isRoomAvailable && !isLandlordRole && room.availableRooms > 0

                        Button(
                            onClick = {
                                if (canRent) {
                                    val res = repository.createBookingHold24hResult(room)
                                    res.onFailure { err ->
                                        holdLimitErrorDialog = err.message
                                    }.onSuccess {
                                        nowMillis = System.currentTimeMillis()
                                    }
                                }
                            },
                            enabled = canRent,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PriceRed)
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
                                    room.availableRooms <= 0 -> "Hết phòng trống"
                                    isRoomAvailable -> "Thuê trọ (Giữ chỗ 24h)"
                                    else -> "Đang giữ chỗ"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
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
            // 1. TIÊU ĐỀ: Tên trọ + Nút quay lại
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                }
                Text(
                    text = room.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            // Thanh Chỉnh sửa / Xoá trọ dành cho Chủ trọ của phòng đó hoặc Admin
            if (canManageRoom) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chỉnh sửa trọ", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PriceRed)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Xoá trọ", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 2. ĐẦY ĐỦ TÊN NGƯỜI BÁN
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
                            text = "Người đăng / Người bán (Ấn để xem hồ sơ & các bài đã đăng):",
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

            // 3. HÌNH ẢNH PHÒNG TRỌ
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

            // Trạng thái giữ chỗ 24h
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
                            text = "Trạng thái Giữ chỗ (Giới hạn tối đa 2 trọ khác nhau/ngày):",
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
                                        Text("Xác nhận cho thuê", fontSize = 12.sp)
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
                                            text = if (isSellerOrAdmin) "Từ chối" else "Hủy giữ chỗ",
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. THÔNG TIN CHI TIẾT PHÒNG, HỢP ĐỒNG TỐI THIỂU & SỐ LƯỢNG PHÒNG TRỐNG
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
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Thời gian hợp đồng tối thiểu: Tối thiểu ${room.minContractMonths} tháng",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MeetingRoom,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Số lượng phòng trống hiện tại: ${room.availableRooms} phòng",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (room.availableRooms > 0) PassStudentGreen else PriceRed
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

            // 5. TIỆN ÍCH PHÒNG TRỌ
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

            // 6. CÁC CHI PHÍ DỊCH VỤ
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
                    CostRowItem(Icons.Filled.Bolt, "Tiền điện:", room.electricityCost)
                    CostRowItem(Icons.Filled.WaterDrop, "Tiền nước:", room.waterCost)
                    CostRowItem(Icons.Filled.DeleteOutline, "Tiền rác:", room.trashCost)
                    CostRowItem(Icons.Filled.Wifi, "Tiền mạng / Wifi:", room.internetCost)
                    CostRowItem(Icons.Filled.CheckCircle, "Chi phí & Quy định khác:", room.otherCosts)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditRoomDialog(
    room: RoomListing,
    onDismiss: () -> Unit,
    onSave: (RoomListing) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(room.title) }
    var priceText by remember { mutableStateOf(room.priceMillion.toString()) }
    var availableRoomsText by remember { mutableStateOf(room.availableRooms.toString()) }
    var minContractText by remember { mutableStateOf(room.minContractMonths.toString()) }
    var maxOccupantsText by remember { mutableStateOf(room.maxOccupants.toString()) }
    var withLandlord by remember { mutableStateOf(room.withLandlord) }
    var address by remember { mutableStateOf(room.address) }
    var description by remember { mutableStateOf(room.description) }
    val amenities = remember { mutableStateListOf<Amenity>().apply { addAll(room.amenities) } }
    val photos = remember { mutableStateListOf<String>().apply { addAll(room.imagesBase64) } }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            ImageUtils.uriToCompressedBase64(context, uri)?.let { photos.add(it) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chỉnh sửa thông tin trọ", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên trọ") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Giá (triệu)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = availableRoomsText,
                        onValueChange = { availableRoomsText = it },
                        label = { Text("Phòng trống") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minContractText,
                        onValueChange = { minContractText = it },
                        label = { Text("HĐ tối thiểu (tháng)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxOccupantsText,
                        onValueChange = { maxOccupantsText = it },
                        label = { Text("Tối đa (người)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !withLandlord,
                        onClick = { withLandlord = false },
                        label = { Text("Không chung chủ", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = withLandlord,
                        onClick = { withLandlord = true },
                        label = { Text("Chung chủ", fontSize = 11.sp) }
                    )
                }
                Text("Tiêu chí tiện ích (${amenities.size}★):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Amenity.entries.forEach { a ->
                        val sel = amenities.contains(a)
                        FilterChip(
                            selected = sel,
                            onClick = { if (sel) amenities.remove(a) else amenities.add(a) },
                            label = { Text(a.shortLabel, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Địa chỉ") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Mô tả") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Hình ảnh (${photos.size} ảnh):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { picker.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Thêm ảnh mới", fontSize = 11.sp)
                    }
                    if (photos.size > 1) {
                        OutlinedButton(
                            onClick = { photos.removeAt(photos.lastIndex) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Xoá ảnh cuối", fontSize = 11.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        room.copy(
                            title = title.trim().ifBlank { room.title },
                            priceMillion = priceText.toDoubleOrNull() ?: room.priceMillion,
                            availableRooms = (availableRoomsText.toIntOrNull() ?: room.availableRooms).coerceAtLeast(0),
                            minContractMonths = (minContractText.toIntOrNull() ?: room.minContractMonths).coerceAtLeast(1),
                            maxOccupants = (maxOccupantsText.toIntOrNull() ?: room.maxOccupants).coerceAtLeast(1),
                            withLandlord = withLandlord,
                            address = address.trim(),
                            description = description.trim(),
                            amenities = amenities.toList(),
                            imagesBase64 = photos.toList()
                        )
                    )
                }
            ) {
                Text("Lưu thay đổi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Huỷ") }
        }
    )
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
 * MÀN HÌNH HỒ SƠ NGƯỜI BÁN & DANH SÁCH BÀI ĐÃ ĐĂNG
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
    val selectedUni = repository.selectedUniversity ?: repository.universities.first()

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
                    text = "Hồ sơ người bán & Bài đã đăng",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp
                )
            }
        }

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
                        text = "Vai trò: ${seller?.role?.label ?: "Chủ trọ"} • SĐT liên hệ: ${seller?.phone ?: ""}",
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Tổng số bài trọ đã đăng: ${sellerRooms.size} bài",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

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

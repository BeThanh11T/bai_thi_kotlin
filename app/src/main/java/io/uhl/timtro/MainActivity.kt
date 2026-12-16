package io.uhl.timtro

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.uhl.timtro.data.BookingStatus
import io.uhl.timtro.data.TimTroRepository
import io.uhl.timtro.data.UserRole
import io.uhl.timtro.ui.AdminDashboardScreen
import io.uhl.timtro.ui.AuthLoginScreen
import io.uhl.timtro.ui.PassStudentGreen
import io.uhl.timtro.ui.PostAndVerifyScreen
import io.uhl.timtro.ui.RoomDetailScreen
import io.uhl.timtro.ui.RoomListScreen
import io.uhl.timtro.ui.SellerProfileScreen
import io.uhl.timtro.ui.UniversitySelectionDialog
import io.uhl.timtro.ui.UserAccountScreen
import io.uhl.timtro.ui.VerifiedBlue
import io.uhl.timtro.ui.theme.TìmTrọTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    companion object {
        private const val TAG = "TimTroLifecycle"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val repository = remember { TimTroRepository(context) }
            TìmTrọTheme(darkTheme = repository.isDarkTheme) {
                TimTroMainApp(repository = repository)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }
}

sealed interface ActiveScreen {
    data object MainTabs : ActiveScreen
    data class RoomDetail(val roomId: String) : ActiveScreen
    data class SellerProfile(val sellerId: String, val fromRoomId: String? = null) : ActiveScreen
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimTroMainApp(repository: TimTroRepository) {
    val context = LocalContext.current

    var showUniversityDialog by remember { mutableStateOf(repository.selectedUniversity == null) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }
    var currentTab by remember(repository.currentUser.id) { mutableIntStateOf(0) }
    var activeScreen by remember(repository.currentUser.id) {
        mutableStateOf<ActiveScreen>(ActiveScreen.MainTabs)
    }

    // Xử lý vuốt cạnh (Back gesture) trên toàn ứng dụng:
    // - Ở trang Hồ sơ người bán -> Back về trang Chi tiết phòng trước đó (hoặc Trang chính)
    // - Ở trang Chi tiết phòng -> Back về Trang chính
    // - Ở các tab phụ -> Back về tab Trang chính (Tab 0)
    // - Ở màn hình chính -> Hiện hộp thoại hỏi "Bạn có muốn thoát ứng dụng không?"
    BackHandler(enabled = true) {
        if (!repository.isLoggedIn) {
            showExitConfirmDialog = true
        } else {
            when (val screen = activeScreen) {
                is ActiveScreen.SellerProfile -> {
                    activeScreen = if (screen.fromRoomId != null) {
                        ActiveScreen.RoomDetail(screen.fromRoomId)
                    } else {
                        ActiveScreen.MainTabs
                    }
                }
                is ActiveScreen.RoomDetail -> {
                    activeScreen = ActiveScreen.MainTabs
                }
                ActiveScreen.MainTabs -> {
                    if (currentTab != 0) {
                        currentTab = 0
                    } else {
                        showExitConfirmDialog = true
                    }
                }
            }
        }
    }

    if (showExitConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
            title = {
                Text(
                    text = "Xác nhận thoát ứng dụng",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "Bạn có muốn thoát ứng dụng Tìm Trọ không?",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirmDialog = false
                        (context as? Activity)?.finish()
                    }
                ) {
                    Text("Thoát")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirmDialog = false }) {
                    Text("Ở lại")
                }
            }
        )
    }

    // 1. Chưa đăng nhập -> Hiển thị màn hình Đăng nhập / Đăng ký có logo-tro.png
    if (!repository.isLoggedIn) {
        Surface(modifier = Modifier.fillMaxSize()) {
            AuthLoginScreen(repository = repository)
        }
        return
    }

    // 2. Khi vào app lần đầu chưa chọn trường -> Yêu cầu chọn trường và lưu lại
    if (showUniversityDialog || repository.selectedUniversity == null) {
        UniversitySelectionDialog(
            universities = repository.universities,
            currentSelected = repository.selectedUniversity ?: repository.universities.first(),
            onSelectUniversity = { uni ->
                repository.selectUniversityAndSave(uni)
                showUniversityDialog = false
            }
        )
    }

    when (val screen = activeScreen) {
        is ActiveScreen.RoomDetail -> {
            val room = repository.rooms.find { it.id == screen.roomId }
            if (room != null) {
                RoomDetailScreen(
                    room = room,
                    repository = repository,
                    onBack = { activeScreen = ActiveScreen.MainTabs },
                    onSellerClick = { sellerId ->
                        activeScreen = ActiveScreen.SellerProfile(
                            sellerId = sellerId,
                            fromRoomId = room.id
                        )
                    }
                )
            } else {
                activeScreen = ActiveScreen.MainTabs
            }
        }

        is ActiveScreen.SellerProfile -> {
            SellerProfileScreen(
                sellerId = screen.sellerId,
                repository = repository,
                onBack = {
                    activeScreen = if (screen.fromRoomId != null) {
                        ActiveScreen.RoomDetail(screen.fromRoomId)
                    } else {
                        ActiveScreen.MainTabs
                    }
                },
                onRoomClick = { room ->
                    activeScreen = ActiveScreen.RoomDetail(room.id)
                }
            )
        }

        ActiveScreen.MainTabs -> {
            val isAdmin = repository.currentUser.role == UserRole.ADMIN

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.logo_tro),
                                    contentDescription = "Logo",
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (isAdmin) "Quản Trị Tìm Trọ" else "Tìm Trọ Sinh Viên",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        if (repository.currentUser.landlordVerified && !isAdmin) {
                                            Icon(
                                                imageVector = Icons.Filled.Verified,
                                                contentDescription = "Tích xanh",
                                                tint = VerifiedBlue,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${repository.currentUser.fullName} (${repository.currentUser.role.label})",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(onClick = { repository.toggleDarkTheme() }) {
                                Icon(
                                    imageVector = if (repository.isDarkTheme) {
                                        Icons.Filled.LightMode
                                    } else {
                                        Icons.Filled.DarkMode
                                    },
                                    contentDescription = if (repository.isDarkTheme) {
                                        "Chuyển sang giao diện Sáng"
                                    } else {
                                        "Chuyển sang giao diện Tối"
                                    }
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                },
                bottomBar = {
                    if (isAdmin) {
                        // Thanh điều hướng dành riêng cho tài khoản ADMIN (admin / 112233)
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentTab == 0,
                                onClick = { currentTab = 0 },
                                icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null) },
                                label = { Text("Duyệt & Admin", fontSize = 11.sp) }
                            )
                            NavigationBarItem(
                                selected = currentTab == 1,
                                onClick = { currentTab = 1 },
                                icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                                label = { Text("Danh sách Trọ", fontSize = 11.sp) }
                            )
                            NavigationBarItem(
                                selected = currentTab == 2,
                                onClick = { currentTab = 2 },
                                icon = { Icon(Icons.Filled.AccessTime, contentDescription = null) },
                                label = { Text("Đơn giữ chỗ", fontSize = 11.sp) }
                            )
                        }
                    } else {
                        // Thanh điều hướng dành riêng cho NGƯỜI DÙNG (Sinh viên / Chủ trọ)
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentTab == 0,
                                onClick = { currentTab = 0 },
                                icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                                label = { Text("Tìm trọ", fontSize = 11.sp) }
                            )
                            NavigationBarItem(
                                selected = currentTab == 1,
                                onClick = { currentTab = 1 },
                                icon = { Icon(Icons.Filled.AddBusiness, contentDescription = null) },
                                label = {
                                    Text(
                                        text = if (repository.currentUser.role == UserRole.STUDENT) "Pass trọ" else "Đăng trọ",
                                        fontSize = 11.sp
                                    )
                                }
                            )
                            NavigationBarItem(
                                selected = currentTab == 2,
                                onClick = { currentTab = 2 },
                                icon = { Icon(Icons.Filled.AccessTime, contentDescription = null) },
                                label = { Text("Giữ chỗ 24h", fontSize = 11.sp) }
                            )
                            NavigationBarItem(
                                selected = currentTab == 3,
                                onClick = { currentTab = 3 },
                                icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                label = { Text("Tôi", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                if (isAdmin) {
                    when (currentTab) {
                        0 -> Surface(modifier = Modifier.padding(innerPadding)) {
                            AdminDashboardScreen(repository = repository)
                        }
                        1 -> RoomListScreen(
                            repository = repository,
                            onChangeUniversityClick = { showUniversityDialog = true },
                            onRoomClick = { room ->
                                activeScreen = ActiveScreen.RoomDetail(room.id)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                        2 -> Surface(modifier = Modifier.padding(innerPadding)) {
                            BookingHold24hListScreen(
                                repository = repository,
                                onOpenRoom = { roomId ->
                                    activeScreen = ActiveScreen.RoomDetail(roomId)
                                }
                            )
                        }
                    }
                } else {
                    when (currentTab) {
                        0 -> RoomListScreen(
                            repository = repository,
                            onChangeUniversityClick = { showUniversityDialog = true },
                            onRoomClick = { room ->
                                activeScreen = ActiveScreen.RoomDetail(room.id)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                        1 -> Surface(modifier = Modifier.padding(innerPadding)) {
                            PostAndVerifyScreen(
                                repository = repository,
                                onRoomCreated = { currentTab = 0 }
                            )
                        }
                        2 -> Surface(modifier = Modifier.padding(innerPadding)) {
                            BookingHold24hListScreen(
                                repository = repository,
                                onOpenRoom = { roomId ->
                                    activeScreen = ActiveScreen.RoomDetail(roomId)
                                }
                            )
                        }
                        3 -> Surface(modifier = Modifier.padding(innerPadding)) {
                            UserAccountScreen(
                                repository = repository,
                                onRoomClick = { room ->
                                    activeScreen = ActiveScreen.RoomDetail(room.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Màn hình theo dõi các đơn thuê trọ giữ chỗ 24h (Phân quyền theo tài khoản đang đăng nhập)
 */
@Composable
fun BookingHold24hListScreen(
    repository: TimTroRepository,
    onOpenRoom: (String) -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val currentUser = repository.currentUser

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    // Phân quyền hiển thị: Sinh viên/Chủ trọ chỉ thấy đơn giữ chỗ liên quan tới mình; Admin thấy toàn bộ
    val visibleBookings = if (currentUser.role == UserRole.ADMIN) {
        repository.bookings
    } else {
        repository.bookings.filter {
            it.buyerId == currentUser.id || it.sellerId == currentUser.id
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Đơn Giữ chỗ Thuê Trọ (Xác nhận trong 24h)",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp
            )
            Text(
                text = "Người bán phải xác nhận trong vòng 24h kể từ lúc người thuê đặt giữ chỗ. Nếu quá 24h không xác nhận sẽ tự động coi như bỏ chỗ.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (visibleBookings.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Hiện chưa có đơn giữ chỗ nào của tài khoản ${currentUser.fullName}.",
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        items(visibleBookings, key = { it.id }) { booking ->
            val eff = booking.effectiveStatus(nowMillis)
            val isSellerOrAdmin = currentUser.id == booking.sellerId || currentUser.role == UserRole.ADMIN
            val isBuyer = currentUser.id == booking.buyerId

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when (eff) {
                        BookingStatus.CONFIRMED -> Color(0xFFDCFCE7)
                        BookingStatus.EXPIRED_24H -> Color(0xFFFEE2E2)
                        else -> Color(0xFFFEF3C7)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = booking.roomTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "Người bán: ${booking.sellerName} • Người thuê: ${booking.buyerName}",
                        fontSize = 12.sp,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "Trạng thái: ${eff.label}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = booking.remainingTimeText(nowMillis),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFB45309)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { onOpenRoom(booking.roomId) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Xem phòng", fontSize = 12.sp)
                        }
                        if (eff == BookingStatus.PENDING_24H && isSellerOrAdmin) {
                            Button(
                                onClick = {
                                    repository.confirmBookingWithin24h(booking.id)
                                    nowMillis = System.currentTimeMillis()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = PassStudentGreen)
                            ) {
                                Text("Xác nhận cho thuê", fontSize = 12.sp)
                            }
                        }
                        if (eff == BookingStatus.PENDING_24H && (isBuyer || isSellerOrAdmin)) {
                            OutlinedButton(
                                onClick = {
                                    repository.cancelOrRejectBooking(booking.id)
                                    nowMillis = System.currentTimeMillis()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isSellerOrAdmin) "Từ chối" else "Hủy giữ chỗ", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

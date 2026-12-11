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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.uhl.timtro.data.TimTroRepository
import io.uhl.timtro.data.UserRole
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ConversationThread(
    val conversationId: String,
    val title: String,
    val peerId: String,
    val peerName: String,
    val lastMessage: String,
    val lastTimeMillis: Long,
    val isSupport: Boolean = false
)

/**
 * MÀN HÌNH LỊCH SỬ CHAT & CHAT RIÊNG (Truy cập từ góc trên bên phải của màn hình chính)
 * - Ghim sẵn mục Chat với CSKH (gửi thẳng về tài khoản Admin)
 * - Cho phép chat riêng với bất kỳ chủ trọ / người dùng nào mà không cần vào trang phòng trọ
 * - Hiển thị lịch sử tất cả các cuộc trò chuyện đã nhắn
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatInboxScreen(
    repository: TimTroRepository,
    onBack: () -> Unit,
    onOpenConversation: (conversationId: String, title: String, peerId: String, peerName: String) -> Unit
) {
    val currentUser = repository.currentUser
    val isAdmin = currentUser.role == UserRole.ADMIN
    val timeFormat = remember { SimpleDateFormat("HH:mm dd/MM", Locale.getDefault()) }
    var userSearchQuery by remember { mutableStateOf("") }

    // Gom nhóm lịch sử tin nhắn liên quan đến tài khoản hiện tại (Admin thấy toàn bộ các luồng CSKH gửi về hệ thống)
    val myMessages = repository.messages.filter { msg ->
        msg.senderId == currentUser.id ||
            msg.receiverId == currentUser.id ||
            (isAdmin && (msg.roomId.startsWith("cskh_") || msg.receiverId == "admin_root"))
    }

    val threads = myMessages
        .groupBy { it.roomId }
        .map { (convId, msgs) ->
            val last = msgs.maxByOrNull { it.timestampMillis } ?: msgs.last()
            val isSupport = convId.startsWith("cskh_")
            val peerId: String
            val peerName: String
            val threadTitle: String
            if (isSupport && isAdmin) {
                val requesterId = convId.removePrefix("cskh_")
                val requesterUser = repository.getUserById(requesterId)
                peerId = requesterId
                peerName = requesterUser?.fullName
                    ?: msgs.firstOrNull { it.senderId == requesterId }?.senderName
                    ?: requesterId
                threadTitle = "Hỗ trợ CSKH từ thành viên"
            } else if (isSupport) {
                peerId = "admin_root"
                peerName = "CSKH - Quản Trị Viên (Admin)"
                threadTitle = "Hỗ trợ trực tuyến từ Admin"
            } else {
                peerId = if (last.senderId == currentUser.id) last.receiverId else last.senderId
                peerName = if (last.senderId == currentUser.id) last.receiverName else last.senderName
                threadTitle = last.roomTitle
            }
            ConversationThread(
                conversationId = convId,
                title = threadTitle,
                peerId = peerId,
                peerName = peerName,
                lastMessage = if (last.sendStatus == "FAILED_OFFLINE") {
                    "[Chưa gửi được - Offline] ${last.content}"
                } else {
                    last.content
                },
                lastTimeMillis = last.timestampMillis,
                isSupport = isSupport
            )
        }
        .sortedByDescending { it.lastTimeMillis }

    val otherUsers = repository.users
        .filter { it.id != currentUser.id && it.role != UserRole.ADMIN }
        .filter {
            userSearchQuery.isBlank() ||
                it.fullName.contains(userSearchQuery, ignoreCase = true) ||
                it.username.contains(userSearchQuery, ignoreCase = true) ||
                it.phone.contains(userSearchQuery, ignoreCase = true)
        }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Surface(tonalElevation = 4.dp, shadowElevation = 2.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAdmin) "Hộp thư CSKH & Tin nhắn (Admin)" else "Lịch sử Chat & CSKH",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Chat riêng không cần vào trang trọ • Hỗ trợ CSKH trực tiếp",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Mục Chat với CSKH (gửi thẳng về tài khoản Admin)
                if (!isAdmin) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onOpenConversation(
                                        "cskh_${currentUser.id}",
                                        "CSKH - Hỗ trợ Tìm Trọ (Admin)",
                                        "admin_root",
                                        "CSKH - Quản Trị Viên (Admin)"
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.SupportAgent,
                                            contentDescription = "CSKH",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Chat với CSKH (Admin Hệ Thống)",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Gửi thắc mắc, hỗ trợ duyệt thẻ SV, tích xanh hoặc khiếu nại trực tiếp tới Admin",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Bắt đầu chat riêng nhanh với Chủ trọ / Sinh viên (không cần vào trang trọ)
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Nhắn tin riêng nhanh (Không cần vào trang phòng trọ):",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            OutlinedTextField(
                                value = userSearchQuery,
                                onValueChange = { userSearchQuery = it },
                                placeholder = { Text("Tìm tên, @username, SĐT...", fontSize = 12.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                otherUsers.forEach { target ->
                                    val pairIds = listOf(currentUser.id, target.id).sorted()
                                    val dmId = "dm_${pairIds[0]}_${pairIds[1]}"
                                    AssistChip(
                                        onClick = {
                                            onOpenConversation(
                                                dmId,
                                                "Chat riêng: ${target.fullName}",
                                                target.id,
                                                target.fullName
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Filled.Person,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = "${target.fullName} (@${target.username})",
                                                fontSize = 12.sp,
                                                maxLines = 1
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Lịch sử các cuộc trò chuyện
                item {
                    Text(
                        text = "Lịch sử cuộc trò chuyện (${threads.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                if (threads.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Bạn chưa có cuộc trò chuyện nào. Hãy chọn CSKH hoặc một người dùng ở trên để nhắn tin ngay!",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(threads, key = { it.conversationId }) { thread ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onOpenConversation(
                                        thread.conversationId,
                                        thread.title,
                                        thread.peerId,
                                        thread.peerName
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (thread.isSupport) PassStudentGreen else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (thread.isSupport) Icons.Filled.SupportAgent else Icons.AutoMirrored.Filled.Chat,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = thread.peerName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = timeFormat.format(Date(thread.lastTimeMillis)),
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = thread.title,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = thread.lastMessage,
                                        fontSize = 13.sp,
                                        color = if (thread.lastMessage.startsWith("[Chưa gửi")) PriceRed
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * MÀN HÌNH NHẮN TIN CHUNG (Dùng cho Chat phòng trọ, Chat riêng và Chat với CSKH Admin)
 * - Tự kiểm tra trạng thái mạng theo thời gian thực
 * - Khi Offline: hiển thị thanh cảnh báo đỏ & gắn trạng thái "Không gửi được (Ngoại tuyến)" kèm nút Thử lại
 */
@Composable
fun ConversationChatScreen(
    conversationId: String,
    conversationTitle: String,
    peerId: String,
    peerName: String,
    repository: TimTroRepository,
    onBack: () -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    var isOnline by remember { mutableStateOf(repository.isNetworkAvailable()) }
    var offlineAlertText by remember { mutableStateOf<String?>(null) }

    val convMessages = repository.messages.filter { it.roomId == conversationId }
    val listState = rememberLazyListState()
    val timeFormat = remember { SimpleDateFormat("HH:mm dd/MM", Locale.getDefault()) }

    // Kiểm tra trạng thái mạng định kỳ mỗi 2 giây
    LaunchedEffect(Unit) {
        while (true) {
            isOnline = repository.isNetworkAvailable()
            if (isOnline && offlineAlertText != null) {
                offlineAlertText = null
            }
            delay(2000L)
        }
    }

    LaunchedEffect(convMessages.size) {
        if (convMessages.isNotEmpty()) {
            listState.animateScrollToItem(convMessages.lastIndex)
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
                .imePadding()
        ) {
            // Thanh tiêu đề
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
                        Text(
                            text = peerName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = conversationTitle,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Thanh cảnh báo khi mất mạng (Offline)
            if (!isOnline || offlineAlertText != null) {
                Surface(
                    color = Color(0xFFFEE2E2),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WifiOff,
                            contentDescription = null,
                            tint = PriceRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = offlineAlertText
                                ?: "Không có kết nối mạng (Offline) — Không thể gửi tin nhắn lúc này!",
                            color = PriceRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Danh sách tin nhắn
            if (convMessages.isEmpty()) {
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
                            text = "Bắt đầu trò chuyện với $peerName.\nNhập nội dung bên dưới và bấm Gửi.",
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
                    items(convMessages, key = { it.id }) { msg ->
                        val isMe = msg.senderId == repository.currentUser.id
                        val isFailed = msg.sendStatus == "FAILED_OFFLINE"
                        Column(
                            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = when {
                                    isFailed -> Color(0xFFFEE2E2)
                                    isMe -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.surfaceVariant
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
                                        color = when {
                                            isFailed -> PriceRed
                                            isMe -> Color.White.copy(alpha = 0.85f)
                                            else -> MaterialTheme.colorScheme.primary
                                        }
                                    )
                                    Text(
                                        text = msg.content,
                                        fontSize = 14.sp,
                                        color = when {
                                            isFailed -> Color(0xFF7F1D1D)
                                            isMe -> Color.White
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    if (isFailed) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ErrorOutline,
                                                contentDescription = null,
                                                tint = PriceRed,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Không gửi được (Ngoại tuyến)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PriceRed
                                            )
                                            TextButton(
                                                onClick = {
                                                    val ok = repository.retryFailedMessage(msg.id)
                                                    if (!ok) {
                                                        offlineAlertText = "Vẫn đang mất mạng — Chưa thể gửi lại tin nhắn!"
                                                    } else {
                                                        offlineAlertText = null
                                                    }
                                                },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                            ) {
                                                Icon(
                                                    Icons.Filled.Refresh,
                                                    contentDescription = null,
                                                    tint = PriceRed,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("Thử lại", fontSize = 11.sp, color = PriceRed, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Khung nhập tin nhắn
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
                        placeholder = { Text("Nhập tin nhắn...", fontSize = 14.sp) },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f),
                        maxLines = 3
                    )
                    Button(
                        onClick = {
                            if (messageInput.isNotBlank()) {
                                val sentOnline = repository.sendConversationMessage(
                                    conversationId = conversationId,
                                    conversationTitle = conversationTitle,
                                    receiverId = peerId,
                                    receiverName = peerName,
                                    content = messageInput
                                )
                                if (!sentOnline) {
                                    isOnline = false
                                    offlineAlertText = "Không gửi được tin nhắn do thiết bị đang Offline!"
                                } else {
                                    isOnline = true
                                    offlineAlertText = null
                                }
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

package io.uhl.timtro.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.uhl.timtro.data.ImageUtils
import io.uhl.timtro.data.ListingType
import io.uhl.timtro.data.RoomListing
import io.uhl.timtro.data.University

val VerifiedBlue = Color(0xFF1D9BF0)
val StarGold = Color(0xFFF59E0B)
val PriceRed = Color(0xFFD9381E)
val PassStudentGreen = Color(0xFF0D9488)

/**
 * Hiển thị tích xanh chủ trọ đã được Admin xác minh
 */
@Composable
fun VerifiedBlueBadge(text: String = "Chủ trọ tích xanh", modifier: Modifier = Modifier) {
    Surface(
        color = VerifiedBlue.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Tích xanh đã xác minh",
                tint = VerifiedBlue,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                color = VerifiedBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Hiển thị huy hiệu Sinh viên đã xác minh thẻ SV để pass trọ
 */
@Composable
fun VerifiedStudentBadge(modifier: Modifier = Modifier) {
    Surface(
        color = PassStudentGreen.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.School,
                contentDescription = "Đã duyệt thẻ SV",
                tint = PassStudentGreen,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "SV đã duyệt thẻ",
                color = PassStudentGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Hiển thị số sao tiện ích (Mỗi tiêu chí tiện ích = 1 sao)
 */
@Composable
fun AmenityStarsBadge(starCount: Int, compact: Boolean = true, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        if (compact) {
            // Hiển thị dãy sao gọn + số sao trên màn hình danh sách
            val visibleStars = starCount.coerceIn(1, 5)
            repeat(visibleStars) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = StarGold,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "${starCount}★",
                color = Color(0xFFB45309),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            repeat(starCount.coerceAtLeast(1)) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = StarGold,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "($starCount sao tiện ích - mỗi tiện ích 1 sao)",
                color = Color(0xFFB45309),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Hiển thị ảnh phòng trọ hoặc ảnh thẻ sinh viên từ chuỗi Base64
 */
@Composable
fun Base64OrFallbackImage(
    base64: String?,
    fallbackTitle: String,
    paletteIndex: Int = 0,
    contentScale: ContentScale = ContentScale.Crop,
    modifier: Modifier = Modifier
) {
    val imageBitmap = remember(base64) {
        if (!base64.isNullOrBlank()) ImageUtils.base64ToImageBitmap(base64) else null
    }
    if (imageBitmap != null) {
        Image(
            bitmap = imageBitmap,
            contentDescription = fallbackTitle,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        val gradients = listOf(
            listOf(Color(0xFF1B4F72), Color(0xFF2E86C1)),
            listOf(Color(0xFF145A32), Color(0xFF27AE60)),
            listOf(Color(0xFF6E2C00), Color(0xFFD35400)),
            listOf(Color(0xFF4A235A), Color(0xFF8E44AD))
        )
        val brush = Brush.linearGradient(gradients[paletteIndex.mod(gradients.size)])
        Box(
            modifier = modifier.background(brush),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Apartment,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = fallbackTitle.take(12),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Item hiển thị phòng trọ ngoài danh sách theo đúng yêu cầu:
 * - Bên trái: Ảnh trọ
 * - Bên phải: Tên trọ, dưới tên trọ là Giá cả + cạnh giá là khoảng cách đến trường chỉ ghi số km
 *   trong ngoặc ví dụ (7km) + bên cạnh là tiện ích hiển thị theo sao (mỗi tiêu chí = 1 sao)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomListItemCard(
    room: RoomListing,
    selectedUniversityId: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // BÊN TRÁI: Ảnh trọ
            Box(
                modifier = Modifier
                    .size(width = 112.dp, height = 108.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                Base64OrFallbackImage(
                    base64 = room.imagesBase64.firstOrNull(),
                    fallbackTitle = room.title,
                    paletteIndex = room.visualPaletteIndex,
                    modifier = Modifier.fillMaxSize()
                )
                // Nhãn góc ảnh: Pass trọ hoặc Chủ trọ
                Surface(
                    color = if (room.listingType == ListingType.STUDENT_PASS) {
                        PassStudentGreen.copy(alpha = 0.92f)
                    } else {
                        Color(0xCC1E293B)
                    },
                    shape = RoundedCornerShape(bottomEnd = 8.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = if (room.listingType == ListingType.STUDENT_PASS) "SV Pass trọ" else "Chủ trọ",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // BÊN PHẢI: Tên trọ -> Giá cả + (7km) + Sao tiện ích
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Dòng 1: Tên trọ
                Text(
                    text = room.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Dòng 2 (Ngay dưới tên trọ): Giá cả | cạnh giá là khoảng cách (7km) | cạnh đó là tiện ích theo sao
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = room.formattedPrice(),
                        color = PriceRed,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = room.formattedDistanceCompact(selectedUniversityId),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    AmenityStarsBadge(
                        starCount = room.amenityStarCount,
                        compact = true
                    )
                }

                // Dòng 3: Người đăng + Tích xanh chủ trọ / SV đã xác minh
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = room.sellerName,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (room.sellerIsVerifiedLandlord) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Chủ trọ tích xanh",
                            tint = VerifiedBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    } else if (room.sellerIsVerifiedStudent) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "SV đã duyệt thẻ",
                            tint = PassStudentGreen,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Dòng 4: Loại chung chủ / không chung chủ & số người tối đa
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (room.withLandlord) "Chung chủ" else "Không chung chủ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "• Tối đa ${room.maxOccupants}ng • Còn ${room.availableRooms}p • HĐ≥${room.minContractMonths}th",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Hộp thoại bắt buộc chọn Trường Đại học khi mới vào ứng dụng (hoặc khi muốn đổi trường)
 * để tính khoảng cách từ trọ đến trường.
 */
@Composable
fun UniversitySelectionDialog(
    universities: List<University>,
    currentSelected: University?,
    onSelectUniversity: (University) -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (currentSelected != null) {
                onSelectUniversity(currentSelected)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Chọn trường của bạn",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ứng dụng sẽ hiển thị chính xác khoảng cách (km) từ từng phòng trọ đến trường bạn chọn:",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                universities.forEach { uni ->
                    val isSelected = currentSelected?.id == uni.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectUniversity(uni) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uni.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = uni.address,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (currentSelected != null) {
                Button(onClick = { onSelectUniversity(currentSelected) }) {
                    Text("Xác nhận trường")
                }
            }
        }
    )
}

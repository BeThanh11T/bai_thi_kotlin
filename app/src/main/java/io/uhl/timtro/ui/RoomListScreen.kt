package io.uhl.timtro.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.uhl.timtro.data.Amenity
import io.uhl.timtro.data.BalconyFilter
import io.uhl.timtro.data.DistanceFilter
import io.uhl.timtro.data.LandlordShareFilter
import io.uhl.timtro.data.PriceSortOrder
import io.uhl.timtro.data.RoomListing
import io.uhl.timtro.data.TimTroRepository

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomListScreen(
    repository: TimTroRepository,
    onChangeUniversityClick: () -> Unit,
    onRoomClick: (RoomListing) -> Unit,
    onOpenFirebaseSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedUni = repository.selectedUniversity ?: repository.universities.first()
    var searchQuery by remember { mutableStateOf("") }
    var showAdvancedFilters by remember { mutableStateOf(false) }

    var distanceFilter by remember { mutableStateOf(DistanceFilter.ALL) }
    var priceSortOrder by remember { mutableStateOf(PriceSortOrder.NONE) }
    var landlordShareFilter by remember { mutableStateOf(LandlordShareFilter.ALL) }
    var balconyFilter by remember { mutableStateOf(BalconyFilter.ALL) }
    val selectedAmenities = remember { mutableStateListOf<Amenity>() }

    val filteredRooms = repository.rooms
        .filter { room ->
            val matchesQuery = searchQuery.isBlank() ||
                room.title.contains(searchQuery, ignoreCase = true) ||
                room.address.contains(searchQuery, ignoreCase = true) ||
                room.sellerName.contains(searchQuery, ignoreCase = true)

            val dist = room.distanceTo(selectedUni.id)
            val matchesDistance = distanceFilter.matches(dist)

            val matchesLandlord = when (landlordShareFilter) {
                LandlordShareFilter.ALL -> true
                LandlordShareFilter.WITH_LANDLORD -> room.withLandlord
                LandlordShareFilter.NOT_WITH_LANDLORD -> !room.withLandlord
            }

            val matchesBalcony = when (balconyFilter) {
                BalconyFilter.ALL -> true
                BalconyFilter.PRIVATE_ONLY -> room.amenities.contains(Amenity.PRIVATE_BALCONY)
                BalconyFilter.SHARED_ONLY -> room.amenities.contains(Amenity.SHARED_BALCONY)
            }

            val matchesAmenities = selectedAmenities.all { req ->
                room.amenities.contains(req)
            }

            matchesQuery && matchesDistance && matchesLandlord && matchesBalcony && matchesAmenities
        }
        .let { list ->
            when (priceSortOrder) {
                PriceSortOrder.NONE -> list
                PriceSortOrder.LOW_TO_HIGH -> list.sortedBy { it.priceMillion }
                PriceSortOrder.HIGH_TO_LOW -> list.sortedByDescending { it.priceMillion }
            }
        }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Thanh hiển thị Trường đang chọn & Trạng thái Firebase
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Khoảng cách tính tới trường:",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = selectedUni.shortName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onChangeUniversityClick,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Đổi trường", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Ô tìm kiếm + Nút bật/tắt bộ lọc (Mặc định ẩn, chỉ hiện khi ấn Bộ lọc)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Tìm tên trọ, địa chỉ, người bán...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    AssistChip(
                        onClick = { showAdvancedFilters = !showAdvancedFilters },
                        label = { Text(if (showAdvancedFilters) "Ẩn lọc" else "Bộ lọc") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }

                // BỘ LỌC TÌM KIẾM CHI TIẾT
                AnimatedVisibility(visible = showAdvancedFilters) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Bộ lọc tìm kiếm (Mỗi tiện ích = 1★)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            TextButton(
                                onClick = {
                                    distanceFilter = DistanceFilter.ALL
                                    priceSortOrder = PriceSortOrder.NONE
                                    landlordShareFilter = LandlordShareFilter.ALL
                                    balconyFilter = BalconyFilter.ALL
                                    selectedAmenities.clear()
                                    searchQuery = ""
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Đặt lại", fontSize = 12.sp)
                            }
                        }

                        // 1. Khoảng cách đến trường (<1km, 1-5km, 5-10km, >10km)
                        Text(
                            text = "1. Khoảng cách đến ${selectedUni.shortName}:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            DistanceFilter.entries.forEach { filter ->
                                FilterChip(
                                    selected = distanceFilter == filter,
                                    onClick = { distanceFilter = filter },
                                    label = { Text(filter.label, fontSize = 12.sp) }
                                )
                            }
                        }

                        // 2. Giá cả (Thấp đến cao, Cao đến thấp) & Loại chung chủ
                        Text(
                            text = "2. Sắp xếp giá & Loại chung chủ:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            PriceSortOrder.entries.forEach { order ->
                                FilterChip(
                                    selected = priceSortOrder == order,
                                    onClick = { priceSortOrder = order },
                                    label = { Text(order.label, fontSize = 12.sp) }
                                )
                            }
                            LandlordShareFilter.entries.forEach { share ->
                                FilterChip(
                                    selected = landlordShareFilter == share,
                                    onClick = { landlordShareFilter = share },
                                    label = { Text(share.label, fontSize = 12.sp) }
                                )
                            }
                        }

                        // 3. Ban công chung hay riêng + Các tiện ích (Wifi, máy giặt, nấu ăn...)
                        Text(
                            text = "3. Tiện ích yêu cầu (Wifi, máy giặt, nấu ăn, ban công chung/riêng...):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Amenity.entries.forEach { amenity ->
                                val isSelected = selectedAmenities.contains(amenity)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        if (isSelected) selectedAmenities.remove(amenity)
                                        else selectedAmenities.add(amenity)
                                    },
                                    label = { Text("${amenity.shortLabel} (1★)", fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
                }
            }
        }

        // Thống kê số lượng kết quả
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = "Danh sách phòng trọ (${filteredRooms.size} phòng)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Ấn vào phòng để xem chi tiết",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Danh sách phòng trọ
        items(filteredRooms, key = { it.id }) { room ->
            RoomListItemCard(
                room = room,
                selectedUniversityId = selectedUni.id,
                onClick = { onRoomClick(room) }
            )
        }
    }
}

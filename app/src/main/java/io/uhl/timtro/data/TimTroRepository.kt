package io.uhl.timtro.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.Calendar
import java.util.UUID

class TimTroRepository(private val context: Context) {

    val sqlDb = TimTroSqlDatabase(context)
    private val prefs = context.getSharedPreferences("timtro_session_prefs", Context.MODE_PRIVATE)

    val universities = listOf(
        University(
            id = "uhl_cs1",
            name = "Trường Đại học Hạ Long - Cơ sở 1 (Uông Bí)",
            shortName = "ĐH Hạ Long (CS1 - Uông Bí)",
            address = "258 Bạch Đằng, Nam Khê, TP. Uông Bí, Quảng Ninh"
        ),
        University(
            id = "uhl_cs2",
            name = "Trường Đại học Hạ Long - Cơ sở 2 (Hạ Long)",
            shortName = "ĐH Hạ Long (CS2 - Hạ Long)",
            address = "Số 58 Nguyễn Văn Cừ, Hồng Hải, TP. Hạ Long, Quảng Ninh"
        ),
        University(
            id = "qui_qn",
            name = "Trường Đại học Công nghiệp Quảng Ninh",
            shortName = "ĐH Công nghiệp Quảng Ninh",
            address = "Yên Thọ, TX. Đông Triều, Quảng Ninh"
        ),
        University(
            id = "ftu_qn",
            name = "Trường Đại học Ngoại thương - Cơ sở Quảng Ninh",
            shortName = "ĐH Ngoại thương (CS Quảng Ninh)",
            address = "260 Bạch Đằng, Nam Khê, TP. Uông Bí, Quảng Ninh"
        ),
        University(
            id = "hust_hn",
            name = "Đại học Bách Khoa Hà Nội",
            shortName = "ĐH Bách Khoa Hà Nội",
            address = "Số 1 Đại Cồ Việt, Hai Bà Trưng, Hà Nội"
        )
    )

    // Trường được người dùng chọn ngay khi vào app
    var selectedUniversity by mutableStateOf<University?>(null)

    // Trạng thái đăng nhập phân quyền theo tài khoản
    var isLoggedIn by mutableStateOf(false)
        private set

    // Trạng thái kết nối Firebase & SQL
    var isFirebaseConnected by mutableStateOf(false)
        private set
    var firebaseStatusMessage by mutableStateOf("Đang kiểm tra kết nối Firebase (bethanh11t-22e50)...")
        private set
    var sqlStatusMessage by mutableStateOf("")
        private set

    val users = mutableStateListOf<UserProfile>()
    val rooms = mutableStateListOf<RoomListing>()
    val bookings = mutableStateListOf<BookingHold>()
    val reviews = mutableStateListOf<SellerReview>()
    val messages = mutableStateListOf<ChatMessage>()
    val reports = mutableStateListOf<RoomReport>()

    var currentUser by mutableStateOf(UserProfile())
        private set

    init {
        val savedUsers = sqlDb.loadAllUsers()
        if (savedUsers.isNotEmpty()) {
            users.clear()
            users.addAll(savedUsers)
            rooms.clear()
            rooms.addAll(sqlDb.loadAllRooms())
            bookings.clear()
            bookings.addAll(sqlDb.loadAllBookings())
            reviews.clear()
            reviews.addAll(sqlDb.loadAllReviews())
            reports.clear()
            reports.addAll(sqlDb.loadAllReports())
            val savedMsgs = sqlDb.loadAllMessages()
            if (savedMsgs.isNotEmpty()) {
                messages.clear()
                messages.addAll(savedMsgs)
            } else {
                messages.clear()
                messages.add(
                    ChatMessage(
                        id = "msg_1",
                        roomId = "room_1",
                        roomTitle = "Trọ Xanh Khép Kín Cổng Trường CS1",
                        senderId = "landlord_hung",
                        senderName = "Chú Hùng - Chủ chuỗi Trọ Xanh UHL",
                        receiverId = "student_current",
                        receiverName = "Nguyễn Văn An (Sinh viên)",
                        content = "Chào cháu, phòng Trọ Xanh CS1 hiện vẫn còn trống 1 phòng tầng 2, cháu qua xem phòng lúc nào cũng được nhé!",
                        timestampMillis = System.currentTimeMillis() - 3600000L
                    )
                )
            }
            sqlStatusMessage = sqlDb.getSqlTableSummary()
            tryConnectFirebase()
        } else {
            seedInitialData()
            pushAllDemoDataToSqlAndFirebase()
        }

        // Khôi phục trường đã chọn và phiên đăng nhập khi xoá đa nhiệm mở lại app
        val savedUniId = prefs.getString("selected_uni_id", null)
        if (savedUniId != null) {
            selectedUniversity = universities.find { it.id == savedUniId }
        }
        val savedLoggedIn = prefs.getBoolean("is_logged_in", false)
        val savedUserId = prefs.getString("logged_in_user_id", null)
        if (savedLoggedIn && savedUserId != null) {
            val found = users.find { it.id == savedUserId }
            if (found != null) {
                currentUser = found
                isLoggedIn = true
            }
        }
    }

    fun selectUniversityAndSave(uni: University) {
        selectedUniversity = uni
        prefs.edit().putString("selected_uni_id", uni.id).apply()
    }

    private fun seedInitialData() {
        val sampleCardApproved = ImageUtils.generateSampleStudentCardBase64(
            studentName = "Trần Minh Ngọc",
            studentCode = "UHL2104512",
            universityName = "Trường Đại học Hạ Long"
        )
        val sampleCardPending = ImageUtils.generateSampleStudentCardBase64(
            studentName = "Lê Hoàng Nam",
            studentCode = "UHL2201198",
            universityName = "Trường Đại học Hạ Long"
        )

        val initialUsers = listOf(
            // TÀI KHOẢN ADMIN GỐC: admin / 112233
            UserProfile(
                id = "admin_root",
                username = "admin",
                password = "112233",
                fullName = "Quản Trị Viên Hệ Thống (Admin)",
                email = "admin@timtro.uhl.io",
                phone = "0900111222",
                role = UserRole.ADMIN,
                landlordVerified = true,
                studentCardVerified = true,
                verificationStatus = VerificationStatus.APPROVED,
                createdByAdmin = "System"
            ),
            // TÀI KHOẢN SINH VIÊN CHƯA DUYỆT THẺ: sinhvien / 123456
            UserProfile(
                id = "student_current",
                username = "sinhvien",
                password = "123456",
                fullName = "Nguyễn Văn An (Sinh viên)",
                email = "an.nguyen@daihochalong.edu.vn",
                phone = "0396199056",
                role = UserRole.STUDENT,
                landlordVerified = false,
                studentCardVerified = false,
                verificationStatus = VerificationStatus.NONE,
                studentIdCode = "UHL2024089",
                studentUniversityName = "Trường Đại học Hạ Long"
            ),
            // TÀI KHOẢN SINH VIÊN ĐÃ DUYỆT THẺ SV (ĐƯỢC PASS TRỌ): ngocsv / 123456
            UserProfile(
                id = "student_ngoc_verified",
                username = "ngocsv",
                password = "123456",
                fullName = "Trần Minh Ngọc (SV năm 4 Pass trọ)",
                email = "ngoc.tran@daihochalong.edu.vn",
                phone = "0355889900",
                role = UserRole.STUDENT,
                landlordVerified = false,
                studentCardVerified = true,
                verificationStatus = VerificationStatus.APPROVED,
                studentIdCode = "UHL2104512",
                studentUniversityName = "Trường Đại học Hạ Long",
                studentCardImageBase64 = sampleCardApproved
            ),
            // TÀI KHOẢN SINH VIÊN ĐANG CHỜ ADMIN DUYỆT THẺ: namsv / 123456
            UserProfile(
                id = "student_nam_pending",
                username = "namsv",
                password = "123456",
                fullName = "Lê Hoàng Nam (SV chờ duyệt thẻ)",
                email = "nam.le@daihochalong.edu.vn",
                phone = "0344556677",
                role = UserRole.STUDENT,
                landlordVerified = false,
                studentCardVerified = false,
                verificationStatus = VerificationStatus.PENDING,
                studentIdCode = "UHL2201198",
                studentUniversityName = "Trường Đại học Hạ Long",
                studentCardImageBase64 = sampleCardPending
            ),
            // TÀI KHOẢN CHỦ TRỌ ĐÃ CÓ TÍCH XANH: chuhung / 123456
            UserProfile(
                id = "landlord_hung",
                username = "chuhung",
                password = "123456",
                fullName = "Chú Hùng - Chủ chuỗi Trọ Xanh UHL",
                email = "hung.chutro@gmail.com",
                phone = "0912345678",
                role = UserRole.LANDLORD,
                landlordVerified = true, // Đã được Admin xác minh -> Có tích xanh
                studentCardVerified = false,
                verificationStatus = VerificationStatus.APPROVED,
                landlordAddressProof = "Giấy chứng nhận ĐKKD nhà trọ số 258/UB-QN, CCCD đã đối chiếu"
            ),
            // TÀI KHOẢN CHỦ TRỌ TÍCH XANH 2: colan / 123456
            UserProfile(
                id = "landlord_lan",
                username = "colan",
                password = "123456",
                fullName = "Cô Lan - Nhà Trọ Hồng Hải",
                email = "lan.honghai@gmail.com",
                phone = "0988776655",
                role = UserRole.LANDLORD,
                landlordVerified = true,
                studentCardVerified = false,
                verificationStatus = VerificationStatus.APPROVED,
                landlordAddressProof = "Sổ đỏ chính chủ Số 42 Nguyễn Văn Cừ, Hồng Hải, Hạ Long"
            ),
            // TÀI KHOẢN CHỦ TRỌ ĐANG CHỜ DUYỆT TÍCH XANH: anhtuan / 123456
            UserProfile(
                id = "landlord_pending",
                username = "anhtuan",
                password = "123456",
                fullName = "Anh Tuấn - Khu Trọ Sinh Viên Mới",
                email = "tuan.nhatro@gmail.com",
                phone = "0977112233",
                role = UserRole.LANDLORD,
                landlordVerified = false,
                studentCardVerified = false,
                verificationStatus = VerificationStatus.PENDING,
                landlordAddressProof = "CCCD 022091004512 - Địa chỉ: Ngõ 18 Nam Khê, Uông Bí"
            )
        )
        users.clear()
        users.addAll(initialUsers)
        currentUser = initialUsers[1] // Mặc định là sinh viên Nguyễn Văn An khi đăng nhập SV

        val initialRooms = listOf(
            RoomListing(
                id = "room_1",
                title = "Trọ Xanh Khép Kín Cổng Trường CS1",
                sellerId = "landlord_hung",
                sellerName = "Chú Hùng - Chủ chuỗi Trọ Xanh UHL",
                sellerPhone = "0912345678",
                sellerIsVerifiedLandlord = true,
                sellerIsVerifiedStudent = false,
                listingType = ListingType.LANDLORD_RENTAL,
                priceMillion = 1.8,
                distancesByUniversity = mapOf(
                    "uhl_cs1" to 0.5,
                    "uhl_cs2" to 12.0,
                    "qui_qn" to 8.0,
                    "ftu_qn" to 0.6,
                    "hust_hn" to 15.0
                ),
                withLandlord = false,
                maxOccupants = 3,
                areaM2 = 25,
                address = "Ngõ 256 Bạch Đằng, P. Nam Khê, TP. Uông Bí (Cách cổng trường 500m)",
                description = "Phòng khép kín mới xây, thoáng mát, có gác xép rộng, khóa vân tay an ninh 24/7, giờ giấc tự do không chung chủ.",
                amenities = listOf(
                    Amenity.WIFI,
                    Amenity.WASHING_MACHINE,
                    Amenity.COOKING_SPACE,
                    Amenity.PRIVATE_BALCONY,
                    Amenity.AIR_CONDITIONER,
                    Amenity.WATER_HEATER,
                    Amenity.PARKING
                ), // 7 tiêu chí = 7 sao
                electricityCost = "3.500đ / kWh (theo công tơ riêng)",
                waterCost = "60.000đ / người/tháng",
                trashCost = "15.000đ / phòng/tháng",
                internetCost = "50.000đ / phòng/tháng (Wifi cáp quang)",
                otherCosts = "Miễn phí gửi 2 xe máy, camera an ninh",
                imagesBase64 = listOf(
                    ImageUtils.generateSampleRoomPhotoBase64("Trọ Xanh Khép Kín - Mặt tiền", 0),
                    ImageUtils.generateSampleRoomPhotoBase64("Không gian bếp & Ban công riêng", 1)
                ),
                visualPaletteIndex = 0
            ),
            RoomListing(
                id = "room_2",
                title = "Pass Gấp Phòng Studio Đủ Đồ (SV Ra Trường)",
                sellerId = "student_ngoc_verified",
                sellerName = "Trần Minh Ngọc (SV năm 4 Pass trọ)",
                sellerPhone = "0355889900",
                sellerIsVerifiedLandlord = false,
                sellerIsVerifiedStudent = true,
                listingType = ListingType.STUDENT_PASS,
                priceMillion = 1.5,
                distancesByUniversity = mapOf(
                    "uhl_cs1" to 0.8,
                    "uhl_cs2" to 11.0,
                    "qui_qn" to 7.0,
                    "ftu_qn" to 0.9,
                    "hust_hn" to 14.0
                ),
                withLandlord = false,
                maxOccupants = 2,
                areaM2 = 20,
                address = "Số 14 Ngõ Sinh Viên, Nam Khê, Uông Bí",
                description = "Mình tốt nghiệp sớm nên pass lại hợp đồng phòng trọ giá sinh viên, tặng lại bàn học và kệ bếp. Đã xác minh thẻ sinh viên chính chủ.",
                amenities = listOf(
                    Amenity.WIFI,
                    Amenity.COOKING_SPACE,
                    Amenity.SHARED_BALCONY,
                    Amenity.WATER_HEATER,
                    Amenity.PARKING
                ), // 5 tiêu chí = 5 sao
                electricityCost = "3.500đ / kWh",
                waterCost = "50.000đ / người/tháng",
                trashCost = "10.000đ / phòng/tháng",
                internetCost = "Miễn phí Wifi",
                otherCosts = "Cọc 1 tháng, vào ở ngay",
                imagesBase64 = listOf(
                    ImageUtils.generateSampleRoomPhotoBase64("Pass Phòng Studio SV - Góc học tập", 2)
                ),
                visualPaletteIndex = 2
            ),
            RoomListing(
                id = "room_3",
                title = "Nhà Trọ Hồng Hải View Biển Đủ Nội Thất",
                sellerId = "landlord_lan",
                sellerName = "Cô Lan - Nhà Trọ Hồng Hải",
                sellerPhone = "0988776655",
                sellerIsVerifiedLandlord = true,
                sellerIsVerifiedStudent = false,
                listingType = ListingType.LANDLORD_RENTAL,
                priceMillion = 2.6,
                distancesByUniversity = mapOf(
                    "uhl_cs1" to 7.0,
                    "uhl_cs2" to 0.9,
                    "qui_qn" to 14.0,
                    "ftu_qn" to 7.0,
                    "hust_hn" to 18.0
                ),
                withLandlord = false,
                maxOccupants = 3,
                areaM2 = 28,
                address = "Ngõ 62 Nguyễn Văn Cừ, P. Hồng Hải, TP. Hạ Long",
                description = "Phòng rộng 28m2, ban công riêng phơi đồ nắng thoáng, máy giặt riêng từng tầng, khu bếp nấu ăn tách biệt không ám mùi.",
                amenities = listOf(
                    Amenity.WIFI,
                    Amenity.WASHING_MACHINE,
                    Amenity.COOKING_SPACE,
                    Amenity.PRIVATE_BALCONY,
                    Amenity.AIR_CONDITIONER,
                    Amenity.WATER_HEATER
                ), // 6 tiêu chí = 6 sao
                electricityCost = "3.800đ / kWh",
                waterCost = "25.000đ / khối",
                trashCost = "20.000đ / tháng",
                internetCost = "60.000đ / phòng/tháng",
                otherCosts = "Thang máy + để xe miễn phí",
                imagesBase64 = listOf(
                    ImageUtils.generateSampleRoomPhotoBase64("Nhà Trọ Hồng Hải - Ban công riêng", 1)
                ),
                visualPaletteIndex = 1
            ),
            RoomListing(
                id = "room_4",
                title = "Phòng Trọ Gia Đình An Ninh (Chung Chủ)",
                sellerId = "landlord_hung",
                sellerName = "Chú Hùng - Chủ chuỗi Trọ Xanh UHL",
                sellerPhone = "0912345678",
                sellerIsVerifiedLandlord = true,
                sellerIsVerifiedStudent = false,
                listingType = ListingType.LANDLORD_RENTAL,
                priceMillion = 1.2,
                distancesByUniversity = mapOf(
                    "uhl_cs1" to 2.5,
                    "uhl_cs2" to 4.0,
                    "qui_qn" to 3.0,
                    "ftu_qn" to 2.5,
                    "hust_hn" to 4.0
                ),
                withLandlord = true,
                maxOccupants = 2,
                areaM2 = 18,
                address = "Khu 4 Quang Trung, TP. Uông Bí, Quảng Ninh",
                description = "Phòng tầng 2 trong nhà nguyên căn chung chủ cực kỳ an ninh, yên tĩnh học tập, có sân thượng và ban công chung rộng rãi.",
                amenities = listOf(
                    Amenity.WIFI,
                    Amenity.WASHING_MACHINE,
                    Amenity.SHARED_BALCONY,
                    Amenity.PARKING
                ), // 4 tiêu chí = 4 sao
                electricityCost = "3.000đ / kWh (giá nhà nước)",
                waterCost = "40.000đ / người/tháng",
                trashCost = "Miễn phí",
                internetCost = "30.000đ / tháng",
                otherCosts = "Đóng cổng lúc 23h30",
                imagesBase64 = listOf(
                    ImageUtils.generateSampleRoomPhotoBase64("Phòng Trọ Gia Đình - Tầng 2", 3)
                ),
                visualPaletteIndex = 3
            ),
            RoomListing(
                id = "room_5",
                title = "Căn Hộ Mini Sinh Viên Ghép Nhóm 4 Người",
                sellerId = "landlord_lan",
                sellerName = "Cô Lan - Nhà Trọ Hồng Hải",
                sellerPhone = "0988776655",
                sellerIsVerifiedLandlord = true,
                sellerIsVerifiedStudent = false,
                listingType = ListingType.LANDLORD_RENTAL,
                priceMillion = 3.2,
                distancesByUniversity = mapOf(
                    "uhl_cs1" to 12.0,
                    "uhl_cs2" to 6.0,
                    "qui_qn" to 11.0,
                    "ftu_qn" to 12.0,
                    "hust_hn" to 9.0
                ),
                withLandlord = false,
                maxOccupants = 4,
                areaM2 = 35,
                address = "Khu đô thị Cột 5, P. Hồng Hà, TP. Hạ Long",
                description = "Phòng lớn ở tối đa 4 bạn sinh viên, chia đầu người chỉ 800k/tháng. Đầy đủ máy giặt, tủ lạnh, bếp nấu ăn và ban công riêng.",
                amenities = listOf(
                    Amenity.WIFI,
                    Amenity.WASHING_MACHINE,
                    Amenity.COOKING_SPACE,
                    Amenity.PRIVATE_BALCONY,
                    Amenity.AIR_CONDITIONER,
                    Amenity.WATER_HEATER,
                    Amenity.PARKING
                ), // 7 tiêu chí = 7 sao
                electricityCost = "3.500đ / kWh",
                waterCost = "60.000đ / người/tháng",
                trashCost = "20.000đ / phòng/tháng",
                internetCost = "70.000đ / phòng/tháng",
                otherCosts = "Miễn phí quản lý",
                imagesBase64 = listOf(
                    ImageUtils.generateSampleRoomPhotoBase64("Căn Hộ Mini 35m2 Nhóm 4 SV", 0)
                ),
                visualPaletteIndex = 0
            )
        )
        rooms.clear()
        rooms.addAll(initialRooms)

        bookings.clear()
        bookings.add(
            BookingHold(
                id = "booking_completed_sample",
                roomId = "room_4",
                roomTitle = "Phòng Trọ Gia Đình An Ninh (Chung Chủ)",
                buyerId = "student_current",
                buyerName = "Nguyễn Văn An (Sinh viên)",
                buyerPhone = "0396199056",
                sellerId = "landlord_hung",
                sellerName = "Chú Hùng - Chủ chuỗi Trọ Xanh UHL",
                createdAtMillis = System.currentTimeMillis() - 48L * 3600L * 1000L,
                expiresAtMillis = System.currentTimeMillis() - 24L * 3600L * 1000L,
                status = BookingStatus.CONFIRMED
            )
        )

        reviews.clear()
        reviews.addAll(
            listOf(
                SellerReview(
                    id = "rev_1",
                    sellerId = "landlord_hung",
                    reviewerId = "student_ngoc_verified",
                    reviewerName = "Trần Minh Ngọc",
                    isAnonymous = false,
                    rating = 5,
                    comment = "Chú Hùng rất nhiệt tình, phòng sạch giống hệt ảnh, điện nước minh bạch đúng giá.",
                    roomTitle = "Trọ Xanh Khép Kín Cổng Trường CS1",
                    createdAtMillis = System.currentTimeMillis() - 86400000L * 5
                ),
                SellerReview(
                    id = "rev_2",
                    sellerId = "landlord_hung",
                    reviewerId = "student_current",
                    reviewerName = "Nguyễn Văn An (Sinh viên)",
                    isAnonymous = true,
                    rating = 4,
                    comment = "An ninh tốt, wifi mạnh, khu để xe rộng rãi. Mình đánh giá ở chế độ ẩn danh.",
                    roomTitle = "Phòng Trọ Gia Đình An Ninh (Chung Chủ)",
                    createdAtMillis = System.currentTimeMillis() - 86400000L * 2
                ),
                SellerReview(
                    id = "rev_3",
                    sellerId = "landlord_lan",
                    reviewerId = "student_ngoc_verified",
                    reviewerName = "Trần Minh Ngọc",
                    isAnonymous = false,
                    rating = 5,
                    comment = "Phòng gần cơ sở Hạ Long, ban công thoáng mát, cô chủ dễ tính.",
                    roomTitle = "Nhà Trọ Hồng Hải View Biển Đủ Nội Thất",
                    createdAtMillis = System.currentTimeMillis() - 86400000L * 3
                )
            )
        )

        messages.clear()
        messages.add(
            ChatMessage(
                id = "msg_1",
                roomId = "room_1",
                roomTitle = "Trọ Xanh Khép Kín Cổng Trường CS1",
                senderId = "landlord_hung",
                senderName = "Chú Hùng - Chủ chuỗi Trọ Xanh UHL",
                receiverId = "student_current",
                receiverName = "Nguyễn Văn An (Sinh viên)",
                content = "Chào cháu, phòng Trọ Xanh CS1 hiện vẫn còn trống 1 phòng tầng 2, cháu qua xem phòng lúc nào cũng được nhé!",
                timestampMillis = System.currentTimeMillis() - 3600000L
            )
        )
    }

    /**
     * Đẩy toàn bộ dữ liệu hiện tại vào SQLite (timtro_sql.db) và Google Firebase Firestore
     */
    fun pushAllDemoDataToSqlAndFirebase(): Int {
        val insertedCount = sqlDb.saveAllDataToSql(users, rooms, bookings, reviews, messages, reports)
        sqlStatusMessage = sqlDb.getSqlTableSummary()
        tryConnectFirebase()
        return insertedCount
    }

    /**
     * Kiểm tra kết nối mạng thực tế trên thiết bị (Wi-Fi / 4G / 5G)
     */
    fun isNetworkAvailable(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Đăng nhập hỗ trợ cả tài khoản trong SQL (admin/112233, sinhvien/123456...)
     * LẪN tài khoản Email/Password tạo trực tiếp trên Firebase Authentication (ví dụ admin@bethanh11t.shop)
     */
    fun loginWithFirebaseOrLocal(
        usernameOrEmail: String,
        passwordInput: String,
        onResult: (UserProfile?, String?) -> Unit
    ) {
        val cleanUser = usernameOrEmail.trim()
        val cleanPass = passwordInput.trim()
        val matched = users.find {
            (it.username.equals(cleanUser, ignoreCase = true) ||
                it.email.equals(cleanUser, ignoreCase = true)) &&
                it.password == cleanPass
        }
        if (matched != null) {
            currentUser = matched
            isLoggedIn = true
            prefs.edit()
                .putBoolean("is_logged_in", true)
                .putString("logged_in_user_id", matched.id)
                .apply()
            onResult(matched, null)
            return
        }

        // Nếu nhập email đã tạo trên Firebase Console -> Authentication -> Users (VD: admin@bethanh11t.shop)
        if (cleanUser.contains("@") && isFirebaseConnected) {
            try {
                FirebaseAuth.getInstance()
                    .signInWithEmailAndPassword(cleanUser, cleanPass)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val fbUser = task.result?.user
                            val isEmailAdmin = cleanUser.startsWith("admin", ignoreCase = true)
                            val role = if (isEmailAdmin) UserRole.ADMIN else UserRole.STUDENT
                            val existingByEmail = users.find { it.email.equals(cleanUser, ignoreCase = true) }
                            val profile = existingByEmail?.copy(password = cleanPass) ?: UserProfile(
                                id = fbUser?.uid ?: "fb_${UUID.randomUUID().toString().take(8)}",
                                username = cleanUser.substringBefore("@"),
                                password = cleanPass,
                                fullName = if (isEmailAdmin) "Admin Firebase ($cleanUser)" else cleanUser.substringBefore("@"),
                                email = cleanUser,
                                phone = "0900112233",
                                role = role,
                                landlordVerified = isEmailAdmin,
                                studentCardVerified = isEmailAdmin,
                                verificationStatus = if (isEmailAdmin) VerificationStatus.APPROVED else VerificationStatus.NONE,
                                createdByAdmin = "Firebase Auth"
                            )
                            updateUserInList(profile)
                            currentUser = profile
                            isLoggedIn = true
                            prefs.edit()
                                .putBoolean("is_logged_in", true)
                                .putString("logged_in_user_id", profile.id)
                                .apply()
                            pushAllDemoDataToSqlAndFirebase()
                            onResult(profile, null)
                        } else {
                            onResult(null, "Sai tài khoản hoặc mật khẩu Firebase Auth: ${task.exception?.localizedMessage ?: ""}")
                        }
                    }
                return
            } catch (_: Exception) {
            }
        }

        onResult(null, "Sai tên đăng nhập hoặc mật khẩu! (Admin: admin / 112233 hoặc email trên Firebase Auth)")
    }

    fun logout() {
        isLoggedIn = false
        prefs.edit()
            .putBoolean("is_logged_in", false)
            .remove("logged_in_user_id")
            .apply()
    }

    /**
     * Chỉ tài khoản Admin (role == ADMIN) mới có quyền thêm tài khoản Admin khác
     */
    fun createNewAdminByAdmin(
        newUsername: String,
        newPassword: String,
        fullName: String,
        phone: String
    ): Result<UserProfile> {
        if (currentUser.role != UserRole.ADMIN) {
            return Result.failure(IllegalAccessException("Chỉ tài khoản Admin mới được thêm Admin mới!"))
        }
        val uName = newUsername.trim()
        val uPass = newPassword.trim()
        if (uName.isBlank() || uPass.isBlank()) {
            return Result.failure(IllegalArgumentException("Tên đăng nhập và mật khẩu không được để trống"))
        }
        if (users.any { it.username.equals(uName, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Tên đăng nhập '$uName' đã tồn tại"))
        }
        val newAdmin = UserProfile(
            id = "admin_${UUID.randomUUID().toString().take(8)}",
            username = uName,
            password = uPass,
            fullName = fullName.trim().ifBlank { "Admin $uName" },
            email = "$uName@timtro.uhl.io",
            phone = phone.trim().ifBlank { "0900112233" },
            role = UserRole.ADMIN,
            landlordVerified = true,
            studentCardVerified = true,
            verificationStatus = VerificationStatus.APPROVED,
            createdByAdmin = currentUser.username
        )
        users.add(0, newAdmin)
        if (isFirebaseConnected && uPass.length >= 6) {
            try {
                val emailForFb = if (uName.contains("@")) uName else "$uName@bethanh11t.shop"
                FirebaseAuth.getInstance().createUserWithEmailAndPassword(emailForFb, uPass)
            } catch (_: Exception) {
            }
        }
        pushAllDemoDataToSqlAndFirebase()
        return Result.success(newAdmin)
    }

    /**
     * Đăng ký tài khoản Sinh viên hoặc Chủ trọ mới từ màn hình Đăng nhập
     */
    fun registerUserAccount(
        username: String,
        password: String,
        fullName: String,
        email: String,
        phone: String,
        role: UserRole
    ): Result<UserProfile> {
        // Không cho phép tự đăng ký quyền ADMIN từ màn hình người dùng thường
        val safeRole = if (role == UserRole.ADMIN) UserRole.STUDENT else role
        val uName = username.trim()
        if (uName.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Vui lòng nhập tên đăng nhập và mật khẩu"))
        }
        if (users.any { it.username.equals(uName, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Tên đăng nhập '$uName' đã tồn tại"))
        }
        val newUser = UserProfile(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            username = uName,
            password = password.trim(),
            fullName = fullName.trim().ifBlank { uName },
            email = email.trim().ifBlank { "$uName@daihochalong.edu.vn" },
            phone = phone.trim().ifBlank { "0901234567" },
            role = safeRole,
            landlordVerified = false,
            studentCardVerified = false,
            verificationStatus = VerificationStatus.NONE
        )
        users.add(0, newUser)
        currentUser = newUser
        isLoggedIn = true
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("logged_in_user_id", newUser.id)
            .apply()
        if (isFirebaseConnected && newUser.password.length >= 6) {
            try {
                FirebaseAuth.getInstance().createUserWithEmailAndPassword(newUser.email, newUser.password)
            } catch (_: Exception) {
            }
        }
        pushAllDemoDataToSqlAndFirebase()
        return Result.success(newUser)
    }

    fun tryConnectFirebase() {
        try {
            val apps = FirebaseApp.getApps(context)
            if (apps.isNotEmpty()) {
                isFirebaseConnected = true
                firebaseStatusMessage = "Đã kết nối Google Firebase (${FirebaseApp.getInstance().options.projectId})"
                syncAllToFirestore()
            } else {
                isFirebaseConnected = false
                firebaseStatusMessage = "Đã lưu SQL cục bộ (${sqlDb.getSqlTableSummary()})"
            }
        } catch (e: Exception) {
            isFirebaseConnected = false
            firebaseStatusMessage = "Đã lưu SQL cục bộ (${sqlDb.getSqlTableSummary()})"
        }
    }

    fun connectFirebaseWithManualOptions(
        projectId: String,
        applicationId: String,
        apiKey: String,
        storageBucket: String
    ): Boolean {
        return try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setProjectId(projectId.trim())
                    .setApplicationId(applicationId.trim())
                    .setApiKey(apiKey.trim())
                    .setStorageBucket(storageBucket.trim().ifBlank { "${projectId.trim()}.firebasestorage.app" })
                    .build()
                FirebaseApp.initializeApp(context, options)
            }
            isFirebaseConnected = true
            firebaseStatusMessage = "Đã kết nối Firebase Firestore & SQL ($projectId)"
            syncAllToFirestore()
            true
        } catch (e: Exception) {
            firebaseStatusMessage = "Lỗi kết nối Firebase: ${e.message}"
            false
        }
    }

    /**
     * Đồng bộ toàn bộ dữ liệu các bảng (users, rooms, bookings, reviews, messages) lên Cloud Firestore
     */
    fun syncAllToFirestore() {
        if (!isFirebaseConnected) return
        try {
            val db = FirebaseFirestore.getInstance()
            users.forEach { user ->
                db.collection("users").document(user.id).set(
                    mapOf(
                        "id" to user.id,
                        "username" to user.username,
                        "password" to user.password,
                        "fullName" to user.fullName,
                        "email" to user.email,
                        "phone" to user.phone,
                        "role" to user.role.name,
                        "landlordVerified" to user.landlordVerified,
                        "studentCardVerified" to user.studentCardVerified,
                        "verificationStatus" to user.verificationStatus.name,
                        "studentIdCode" to user.studentIdCode,
                        "studentUniversityName" to user.studentUniversityName,
                        "studentCardImageBase64" to user.studentCardImageBase64,
                        "landlordAddressProof" to user.landlordAddressProof,
                        "createdByAdmin" to user.createdByAdmin
                    )
                )
            }
            rooms.forEach { room ->
                db.collection("rooms").document(room.id).set(
                    mapOf(
                        "id" to room.id,
                        "title" to room.title,
                        "sellerId" to room.sellerId,
                        "sellerName" to room.sellerName,
                        "sellerPhone" to room.sellerPhone,
                        "sellerIsVerifiedLandlord" to room.sellerIsVerifiedLandlord,
                        "sellerIsVerifiedStudent" to room.sellerIsVerifiedStudent,
                        "listingType" to room.listingType.name,
                        "priceMillion" to room.priceMillion,
                        "distancesByUniversity" to room.distancesByUniversity,
                        "withLandlord" to room.withLandlord,
                        "maxOccupants" to room.maxOccupants,
                        "areaM2" to room.areaM2,
                        "address" to room.address,
                        "description" to room.description,
                        "amenities" to room.amenities.map { it.name },
                        "amenityStarCount" to room.amenityStarCount,
                        "electricityCost" to room.electricityCost,
                        "waterCost" to room.waterCost,
                        "trashCost" to room.trashCost,
                        "internetCost" to room.internetCost,
                        "otherCosts" to room.otherCosts,
                        "imagesBase64" to room.imagesBase64,
                        "createdAtMillis" to room.createdAtMillis
                    )
                )
            }
            bookings.forEach { b ->
                db.collection("bookings").document(b.id).set(
                    mapOf(
                        "id" to b.id,
                        "roomId" to b.roomId,
                        "roomTitle" to b.roomTitle,
                        "buyerId" to b.buyerId,
                        "buyerName" to b.buyerName,
                        "buyerPhone" to b.buyerPhone,
                        "sellerId" to b.sellerId,
                        "sellerName" to b.sellerName,
                        "createdAtMillis" to b.createdAtMillis,
                        "expiresAtMillis" to b.expiresAtMillis,
                        "status" to b.status.name
                    )
                )
            }
            reviews.forEach { r ->
                db.collection("reviews").document(r.id).set(
                    mapOf(
                        "id" to r.id,
                        "sellerId" to r.sellerId,
                        "reviewerId" to r.reviewerId,
                        "reviewerName" to r.reviewerName,
                        "isAnonymous" to r.isAnonymous,
                        "rating" to r.rating,
                        "comment" to r.comment,
                        "roomTitle" to r.roomTitle,
                        "createdAtMillis" to r.createdAtMillis
                    )
                )
            }
        } catch (_: Exception) {
        }
    }

    private fun uploadImageToFirebaseStorageIfAvailable(path: String, base64Image: String) {
        if (!isFirebaseConnected || base64Image.isBlank()) return
        try {
            val bytes = Base64.decode(base64Image, Base64.DEFAULT)
            val storageRef = FirebaseStorage.getInstance().reference.child(path)
            storageRef.putBytes(bytes)
        } catch (_: Exception) {
        }
    }

    fun submitStudentCardForVerification(
        studentIdCode: String,
        universityName: String,
        cardImageBase64: String
    ) {
        val updated = currentUser.copy(
            role = UserRole.STUDENT,
            studentIdCode = studentIdCode.trim(),
            studentUniversityName = universityName.trim(),
            studentCardImageBase64 = cardImageBase64,
            verificationStatus = VerificationStatus.PENDING,
            studentCardVerified = false
        )
        updateUserInList(updated)
        uploadImageToFirebaseStorageIfAvailable("student_cards/${updated.id}.jpg", cardImageBase64)
        pushAllDemoDataToSqlAndFirebase()
    }

    fun submitLandlordVerification(addressProof: String) {
        val updated = currentUser.copy(
            role = UserRole.LANDLORD,
            landlordAddressProof = addressProof.trim(),
            verificationStatus = VerificationStatus.PENDING,
            landlordVerified = false
        )
        updateUserInList(updated)
        pushAllDemoDataToSqlAndFirebase()
    }

    /**
     * Chỉ tài khoản Admin mới được duyệt Tích xanh chủ trọ hoặc Thẻ sinh viên
     */
    fun adminApproveVerification(userId: String) {
        if (currentUser.role != UserRole.ADMIN) return
        val target = users.find { it.id == userId } ?: return
        val updated = when (target.role) {
            UserRole.LANDLORD -> target.copy(
                landlordVerified = true,
                verificationStatus = VerificationStatus.APPROVED
            )
            UserRole.STUDENT -> target.copy(
                studentCardVerified = true,
                verificationStatus = VerificationStatus.APPROVED
            )
            UserRole.ADMIN -> target
        }
        updateUserInList(updated)

        for (i in rooms.indices) {
            if (rooms[i].sellerId == userId) {
                rooms[i] = rooms[i].copy(
                    sellerIsVerifiedLandlord = updated.landlordVerified,
                    sellerIsVerifiedStudent = updated.studentCardVerified
                )
            }
        }
        pushAllDemoDataToSqlAndFirebase()
    }

    fun adminRejectVerification(userId: String) {
        if (currentUser.role != UserRole.ADMIN) return
        val target = users.find { it.id == userId } ?: return
        val updated = target.copy(
            landlordVerified = false,
            studentCardVerified = false,
            verificationStatus = VerificationStatus.REJECTED
        )
        updateUserInList(updated)
        pushAllDemoDataToSqlAndFirebase()
    }

    private fun updateUserInList(updated: UserProfile) {
        val idx = users.indexOfFirst { it.id == updated.id }
        if (idx >= 0) {
            users[idx] = updated
        } else {
            users.add(updated)
        }
        if (currentUser.id == updated.id) {
            currentUser = updated
        }
    }

    fun createRoomListing(
        title: String,
        listingType: ListingType,
        priceMillion: Double,
        distanceToCurrentUniKm: Double,
        withLandlord: Boolean,
        maxOccupants: Int,
        areaM2: Int,
        minContractMonths: Int = 6,
        availableRooms: Int = 1,
        address: String,
        description: String,
        amenities: List<Amenity>,
        electricityCost: String,
        waterCost: String,
        trashCost: String,
        internetCost: String,
        otherCosts: String,
        imagesBase64: List<String>
    ): RoomListing {
        val selectedUniId = selectedUniversity?.id ?: "uhl_cs1"
        val distancesMap = universities.associate { uni ->
            if (uni.id == selectedUniId) {
                uni.id to distanceToCurrentUniKm
            } else {
                uni.id to (distanceToCurrentUniKm + 3.0)
            }
        }
        val finalImages = if (imagesBase64.isEmpty()) {
            listOf(ImageUtils.generateSampleRoomPhotoBase64(title, rooms.size))
        } else {
            imagesBase64
        }
        val newRoom = RoomListing(
            id = "room_${UUID.randomUUID().toString().take(8)}",
            title = title.trim(),
            sellerId = currentUser.id,
            sellerName = currentUser.fullName,
            sellerPhone = currentUser.phone,
            sellerIsVerifiedLandlord = currentUser.landlordVerified,
            sellerIsVerifiedStudent = currentUser.studentCardVerified,
            listingType = listingType,
            priceMillion = priceMillion,
            distancesByUniversity = distancesMap,
            withLandlord = withLandlord,
            maxOccupants = maxOccupants,
            areaM2 = areaM2,
            minContractMonths = minContractMonths.coerceAtLeast(1),
            availableRooms = availableRooms.coerceAtLeast(0),
            address = address.trim(),
            description = description.trim(),
            amenities = amenities,
            electricityCost = electricityCost.trim(),
            waterCost = waterCost.trim(),
            trashCost = trashCost.trim(),
            internetCost = internetCost.trim(),
            otherCosts = otherCosts.trim(),
            imagesBase64 = finalImages,
            visualPaletteIndex = rooms.size % 4
        )
        rooms.add(0, newRoom)
        finalImages.firstOrNull()?.let { img ->
            uploadImageToFirebaseStorageIfAvailable("rooms/${newRoom.id}_0.jpg", img)
        }
        pushAllDemoDataToSqlAndFirebase()
        return newRoom
    }

    /**
     * Chỉnh sửa thông tin trọ (hình ảnh, tiêu chí, giá tiền, số lượng phòng trống, hợp đồng tối thiểu...)
     * Chỉ chủ trọ của phòng đó hoặc Admin mới được phép chỉnh sửa.
     */
    fun updateRoomListing(updated: RoomListing): Boolean {
        if (currentUser.id != updated.sellerId && currentUser.role != UserRole.ADMIN) {
            return false
        }
        val idx = rooms.indexOfFirst { it.id == updated.id }
        if (idx < 0) return false
        rooms[idx] = updated
        pushAllDemoDataToSqlAndFirebase()
        return true
    }

    /**
     * Xoá bài đăng phòng trọ (Chỉ chủ trọ của phòng đó hoặc Admin)
     */
    fun deleteRoomListing(roomId: String): Boolean {
        val target = rooms.find { it.id == roomId } ?: return false
        if (currentUser.id != target.sellerId && currentUser.role != UserRole.ADMIN) {
            return false
        }
        rooms.removeAll { it.id == roomId }
        sqlDb.deleteRoomFromSql(roomId)
        if (isFirebaseConnected) {
            try {
                FirebaseFirestore.getInstance().collection("rooms").document(roomId).delete()
            } catch (_: Exception) {
            }
        }
        sqlStatusMessage = sqlDb.getSqlTableSummary()
        return true
    }

    /**
     * Đặt thuê trọ để giữ chỗ 24h:
     * - Chủ trọ / Người đăng bài không được tự thuê trọ của chính mình
     * - Tài khoản có vai trò Chủ trọ (LANDLORD) không được đặt thuê trọ
     * - Giới hạn: 1 ngày chỉ được giữ chỗ tối đa 2 phòng trọ khác nhau!
     */
    fun createBookingHold24hResult(room: RoomListing): Result<BookingHold> {
        if (currentUser.id == room.sellerId || currentUser.role == UserRole.LANDLORD) {
            return Result.failure(IllegalAccessException("Chủ trọ không thể tự đặt thuê phòng trọ."))
        }
        if (room.availableRooms <= 0) {
            return Result.failure(IllegalStateException("Phòng trọ này hiện đã hết phòng trống!"))
        }

        // Kiểm tra giới hạn: trong cùng 1 ngày chỉ được giữ tối đa 2 trọ khác nhau
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startOfTodayMillis = cal.timeInMillis

        val todayDistinctRooms = bookings
            .filter {
                it.buyerId == currentUser.id &&
                    it.createdAtMillis >= startOfTodayMillis &&
                    it.status != BookingStatus.CANCELLED
            }
            .map { it.roomId }
            .distinct()

        if (todayDistinctRooms.size >= 2 && !todayDistinctRooms.contains(room.id)) {
            return Result.failure(
                IllegalStateException("Giới hạn giữ chỗ: Mỗi ngày bạn chỉ được giữ tối đa 2 phòng trọ khác nhau!")
            )
        }

        val now = System.currentTimeMillis()
        val booking = BookingHold(
            id = "hold_${UUID.randomUUID().toString().take(8)}",
            roomId = room.id,
            roomTitle = room.title,
            buyerId = currentUser.id,
            buyerName = currentUser.fullName,
            buyerPhone = currentUser.phone,
            sellerId = room.sellerId,
            sellerName = room.sellerName,
            createdAtMillis = now,
            expiresAtMillis = now + 24L * 3600L * 1000L,
            status = BookingStatus.PENDING_24H
        )
        bookings.add(0, booking)
        pushAllDemoDataToSqlAndFirebase()
        return Result.success(booking)
    }

    /**
     * Chỉ Người bán của phòng đó (hoặc Admin) mới có quyền xác nhận đơn giữ chỗ trong 24h
     */
    fun confirmBookingWithin24h(bookingId: String): Boolean {
        val idx = bookings.indexOfFirst { it.id == bookingId }
        if (idx < 0) return false
        val item = bookings[idx]
        if (currentUser.id != item.sellerId && currentUser.role != UserRole.ADMIN) {
            return false
        }
        if (item.effectiveStatus() == BookingStatus.EXPIRED_24H) {
            bookings[idx] = item.copy(status = BookingStatus.EXPIRED_24H)
            pushAllDemoDataToSqlAndFirebase()
            return false
        }
        bookings[idx] = item.copy(status = BookingStatus.CONFIRMED)
        pushAllDemoDataToSqlAndFirebase()
        return true
    }

    fun cancelOrRejectBooking(bookingId: String) {
        val idx = bookings.indexOfFirst { it.id == bookingId }
        if (idx < 0) return
        val item = bookings[idx]
        if (currentUser.id == item.buyerId || currentUser.id == item.sellerId || currentUser.role == UserRole.ADMIN) {
            bookings[idx] = item.copy(status = BookingStatus.CANCELLED)
            pushAllDemoDataToSqlAndFirebase()
        }
    }

    fun hasUserRentedFromSeller(userId: String, sellerId: String): Boolean {
        return bookings.any {
            it.buyerId == userId &&
                it.sellerId == sellerId &&
                it.effectiveStatus() == BookingStatus.CONFIRMED
        }
    }

    /**
     * Kiểm tra người dùng đã từng đặt lịch hẹn / giữ chỗ phòng trọ này chưa
     * (để mở khóa phần đánh giá nhận xét phòng)
     */
    fun hasUserBookedRoom(userId: String, roomId: String): Boolean {
        return bookings.any {
            it.buyerId == userId && it.roomId == roomId
        }
    }

    fun addRoomReview(
        room: RoomListing,
        rating: Int,
        comment: String,
        isAnonymous: Boolean
    ): SellerReview? {
        if (!hasUserBookedRoom(currentUser.id, room.id)) return null
        val review = SellerReview(
            id = "rev_${UUID.randomUUID().toString().take(8)}",
            sellerId = room.sellerId,
            roomId = room.id,
            reviewerId = currentUser.id,
            reviewerName = currentUser.fullName,
            isAnonymous = isAnonymous,
            rating = rating.coerceIn(1, 5),
            comment = comment.trim(),
            roomTitle = room.title
        )
        reviews.add(0, review)
        pushAllDemoDataToSqlAndFirebase()
        return review
    }

    fun addSellerReview(
        sellerId: String,
        rating: Int,
        comment: String,
        isAnonymous: Boolean
    ): SellerReview? {
        if (!hasUserRentedFromSeller(currentUser.id, sellerId)) return null
        val rentedBooking = bookings.firstOrNull {
            it.buyerId == currentUser.id &&
                it.sellerId == sellerId &&
                it.effectiveStatus() == BookingStatus.CONFIRMED
        }
        val review = SellerReview(
            id = "rev_${UUID.randomUUID().toString().take(8)}",
            sellerId = sellerId,
            roomId = rentedBooking?.roomId ?: "",
            reviewerId = currentUser.id,
            reviewerName = currentUser.fullName,
            isAnonymous = isAnonymous,
            rating = rating.coerceIn(1, 5),
            comment = comment.trim(),
            roomTitle = rentedBooking?.roomTitle ?: "Phòng đã thuê"
        )
        reviews.add(0, review)
        pushAllDemoDataToSqlAndFirebase()
        return review
    }

    /**
     * Gửi tố cáo phòng trọ kèm hình ảnh bằng chứng
     */
    fun submitRoomReport(
        room: RoomListing,
        reason: String,
        description: String,
        evidenceImageBase64: String
    ): RoomReport {
        val report = RoomReport(
            id = "rep_${UUID.randomUUID().toString().take(8)}",
            roomId = room.id,
            roomTitle = room.title,
            sellerId = room.sellerId,
            reporterId = currentUser.id,
            reporterName = currentUser.fullName,
            reason = reason.trim().ifBlank { "Thông tin sai sự thật / Dấu hiệu lừa đảo" },
            description = description.trim(),
            evidenceImageBase64 = evidenceImageBase64,
            status = "PENDING"
        )
        reports.add(0, report)
        pushAllDemoDataToSqlAndFirebase()
        if (isFirebaseConnected) {
            try {
                FirebaseFirestore.getInstance().collection("reports").document(report.id).set(report)
            } catch (_: Exception) {
            }
        }
        return report
    }

    fun adminResolveReport(reportId: String) {
        if (currentUser.role != UserRole.ADMIN) return
        val idx = reports.indexOfFirst { it.id == reportId }
        if (idx < 0) return
        reports[idx] = reports[idx].copy(status = "RESOLVED")
        pushAllDemoDataToSqlAndFirebase()
    }

    /**
     * Gửi tin nhắn (Hỗ trợ Chat phòng, Chat riêng và Chat với CSKH Admin).
     * Kiểm tra kết nối mạng: nếu offline -> đánh dấu FAILED_OFFLINE để UI báo lỗi rõ ràng.
     */
    fun sendConversationMessage(
        conversationId: String,
        conversationTitle: String,
        receiverId: String,
        receiverName: String,
        content: String
    ): Boolean {
        if (content.isBlank()) return false
        val online = isNetworkAvailable()
        val msg = ChatMessage(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            roomId = conversationId,
            roomTitle = conversationTitle,
            senderId = currentUser.id,
            senderName = currentUser.fullName,
            receiverId = receiverId,
            receiverName = receiverName,
            content = content.trim(),
            sendStatus = if (online) "SENT" else "FAILED_OFFLINE"
        )
        messages.add(msg)
        pushAllDemoDataToSqlAndFirebase()
        if (online && isFirebaseConnected) {
            try {
                FirebaseFirestore.getInstance()
                    .collection("messages")
                    .document(msg.id)
                    .set(msg)
            } catch (_: Exception) {
            }
        }
        return online
    }

    fun retryFailedMessage(messageId: String): Boolean {
        val idx = messages.indexOfFirst { it.id == messageId }
        if (idx < 0) return false
        if (!isNetworkAvailable()) return false
        val updated = messages[idx].copy(
            sendStatus = "SENT",
            timestampMillis = System.currentTimeMillis()
        )
        messages[idx] = updated
        pushAllDemoDataToSqlAndFirebase()
        if (isFirebaseConnected) {
            try {
                FirebaseFirestore.getInstance()
                    .collection("messages")
                    .document(updated.id)
                    .set(updated)
            } catch (_: Exception) {
            }
        }
        return true
    }

    fun sendChatMessage(room: RoomListing, receiverId: String, receiverName: String, content: String): Boolean {
        return sendConversationMessage(
            conversationId = room.id,
            conversationTitle = room.title,
            receiverId = receiverId,
            receiverName = receiverName,
            content = content
        )
    }

    fun getUserById(userId: String): UserProfile? = users.find { it.id == userId }
}

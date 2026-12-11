package io.uhl.timtro.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.uhl.timtro.R
import io.uhl.timtro.data.Amenity
import io.uhl.timtro.data.ImageUtils
import io.uhl.timtro.data.ListingType
import io.uhl.timtro.data.RoomReport
import io.uhl.timtro.data.TimTroRepository
import io.uhl.timtro.data.UserProfile
import io.uhl.timtro.data.UserRole
import io.uhl.timtro.data.VerificationStatus

/**
 * MÀN HÌNH ĐĂNG NHẬP & ĐĂNG KÝ PHÂN QUYỀN THEO TÀI KHOẢN
 * - Hiển thị logo app từ E:\Downloads\logo-tro.png (R.drawable.logo_tro)
 * - Tài khoản Admin mặc định: admin / 112233
 * - Phân cấp giao diện riêng biệt cho Sinh viên, Chủ trọ và Admin
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthLoginScreen(
    repository: TimTroRepository
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var fullNameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Logo ứng dụng từ logo-tro.png
        Image(
            painter = painterResource(id = R.drawable.logo_tro),
            contentDescription = "Logo Tìm Trọ",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(116.dp)
                .clip(RoundedCornerShape(24.dp))
        )

        Text(
            text = "Ứng Dụng Tìm Trọ Sinh Viên",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold
            )
        )
        Text(
            text = "Xác minh tích xanh Chủ trọ • Duyệt thẻ Sinh viên Pass trọ",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = !isRegisterMode,
                        onClick = {
                            isRegisterMode = false
                            errorMessage = null
                        },
                        label = { Text("Đăng nhập") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = isRegisterMode,
                        onClick = {
                            isRegisterMode = true
                            errorMessage = null
                        },
                        label = { Text("Đăng ký mới (SV / Chủ trọ)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it },
                    label = { Text("Tên đăng nhập (hoặc Email)") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("Mật khẩu") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isRegisterMode) {
                    OutlinedTextField(
                        value = fullNameInput,
                        onValueChange = { fullNameInput = it },
                        label = { Text("Họ và tên đầy đủ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Email") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("Số điện thoại") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "Chọn loại tài khoản đăng ký:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedRole == UserRole.STUDENT,
                            onClick = { selectedRole = UserRole.STUDENT },
                            label = { Text("Sinh viên") }
                        )
                        FilterChip(
                            selected = selectedRole == UserRole.LANDLORD,
                            onClick = { selectedRole = UserRole.LANDLORD },
                            label = { Text("Chủ trọ") }
                        )
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = PriceRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        if (!isRegisterMode) {
                            repository.loginWithFirebaseOrLocal(
                                usernameOrEmail = usernameInput,
                                passwordInput = passwordInput
                            ) { _, err ->
                                errorMessage = err
                            }
                        } else {
                            val res = repository.registerUserAccount(
                                username = usernameInput,
                                password = passwordInput,
                                fullName = fullNameInput,
                                email = emailInput,
                                phone = phoneInput,
                                role = selectedRole
                            )
                            res.onFailure { err ->
                                errorMessage = err.message
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (!isRegisterMode) "Đăng nhập vào hệ thống" else "Tạo tài khoản & Đăng nhập",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // Gợi ý điền nhanh tài khoản mẫu để thuận tiện kiểm thử phân quyền
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Tài khoản mẫu trong SQL để test phân quyền (Ấn để điền nhanh):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AssistChip(
                        onClick = {
                            isRegisterMode = false
                            usernameInput = "sinhvien"
                            passwordInput = "123456"
                        },
                        label = { Text("SV tìm trọ (sinhvien / 123456)", fontSize = 11.sp) }
                    )
                    AssistChip(
                        onClick = {
                            isRegisterMode = false
                            usernameInput = "ngocsv"
                            passwordInput = "123456"
                        },
                        label = { Text("SV đã duyệt thẻ (ngocsv / 123456)", fontSize = 11.sp) }
                    )
                    AssistChip(
                        onClick = {
                            isRegisterMode = false
                            usernameInput = "chuhung"
                            passwordInput = "123456"
                        },
                        label = { Text("Chủ trọ tích xanh (chuhung / 123456)", fontSize = 11.sp) }
                    )
                    AssistChip(
                        onClick = {
                            isRegisterMode = false
                            usernameInput = "admin"
                            passwordInput = "112233"
                        },
                        label = { Text("Admin duyệt (admin / 112233)", fontSize = 11.sp) }
                    )
                }
            }
        }
    }
}

/**
 * MÀN HÌNH ĐĂNG BÀI / XÁC MINH DÀNH CHO SINH VIÊN HOẶC CHỦ TRỌ
 * (Sinh viên chưa được Admin duyệt thẻ SV sẽ không thể tự duyệt mà phải chờ tài khoản Admin duyệt)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostAndVerifyScreen(
    repository: TimTroRepository,
    onRoomCreated: () -> Unit
) {
    val context = LocalContext.current
    val currentUser = repository.currentUser
    val selectedUni = repository.selectedUniversity ?: repository.universities.first()

    var studentCodeInput by remember(currentUser.id) {
        mutableStateOf(currentUser.studentIdCode.ifBlank { "UHL2024089" })
    }
    var studentUniInput by remember(currentUser.id) {
        mutableStateOf(currentUser.studentUniversityName.ifBlank { selectedUni.name })
    }
    var studentCardBase64 by remember(currentUser.id) {
        mutableStateOf(currentUser.studentCardImageBase64)
    }
    var verifyBanner by remember { mutableStateOf<String?>(null) }

    var landlordProofInput by remember(currentUser.id) {
        mutableStateOf(currentUser.landlordAddressProof.ifBlank { "CCCD & Giấy phép nhà trọ chính chủ tại Nam Khê, Uông Bí" })
    }

    val studentCardPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            ImageUtils.uriToCompressedBase64(context, uri)?.let {
                studentCardBase64 = it
            }
        }
    }

    var roomTitle by remember { mutableStateOf("") }
    var priceMillionText by remember { mutableStateOf("1.8") }
    var distanceKmText by remember { mutableStateOf("0.8") }
    var maxOccupantsText by remember { mutableStateOf("2") }
    var areaM2Text by remember { mutableStateOf("22") }
    var minContractMonthsText by remember { mutableStateOf("6") }
    var availableRoomsText by remember { mutableStateOf("2") }
    var withLandlord by remember { mutableStateOf(false) }
    var addressText by remember { mutableStateOf("Ngõ 258 Bạch Đằng, Nam Khê, Uông Bí") }
    var descriptionText by remember { mutableStateOf("Phòng thoáng mát, an ninh tốt, đầy đủ tiện nghi cho sinh viên.") }
    var electricityCost by remember { mutableStateOf("3.500đ / kWh") }
    var waterCost by remember { mutableStateOf("60.000đ / người/tháng") }
    var trashCost by remember { mutableStateOf("15.000đ / phòng/tháng") }
    var internetCost by remember { mutableStateOf("50.000đ / phòng/tháng") }
    var otherCosts by remember { mutableStateOf("Miễn phí để xe, giờ giấc tự do") }

    val selectedAmenities = remember {
        mutableStateListOf(
            Amenity.WIFI,
            Amenity.WASHING_MACHINE,
            Amenity.COOKING_SPACE,
            Amenity.PRIVATE_BALCONY
        )
    }
    val roomPhotosBase64 = remember { mutableStateListOf<String>() }

    val roomPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            ImageUtils.uriToCompressedBase64(context, uri)?.let {
                roomPhotosBase64.add(it)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. SINH VIÊN MUỐN ĐĂNG BÀI PASS LẠI TRỌ -> PHẢI UP ẢNH THẺ SV CHỜ ADMIN DUYỆT
        if (currentUser.role == UserRole.STUDENT) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (currentUser.studentCardVerified) {
                        PassStudentGreen.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Xác minh Thẻ Sinh Viên để đăng bài Pass lại trọ",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }

                    if (currentUser.studentCardVerified) {
                        Text(
                            text = "✓ Thẻ sinh viên của bạn (MSSV: ${currentUser.studentIdCode}) đã được Admin duyệt! Bạn có thể đăng bài pass lại trọ bên dưới.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PassStudentGreen
                        )
                    } else {
                        Text(
                            text = "Quy định: Sinh viên muốn đăng bài pass lại trọ phải tải lên ảnh Thẻ sinh viên. Sau khi gửi, tài khoản Admin sẽ kiểm tra và duyệt thẻ của bạn.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = studentCodeInput,
                            onValueChange = { studentCodeInput = it },
                            label = { Text("Mã số sinh viên (MSSV)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = studentUniInput,
                            onValueChange = { studentUniInput = it },
                            label = { Text("Trường Đại học trên thẻ") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (studentCardBase64.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.6f)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                Base64OrFallbackImage(
                                    base64 = studentCardBase64,
                                    fallbackTitle = "Thẻ sinh viên",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { studentCardPicker.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Chọn ảnh thẻ SV", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    studentCardBase64 = ImageUtils.generateSampleStudentCardBase64(
                                        studentName = currentUser.fullName,
                                        studentCode = studentCodeInput,
                                        universityName = studentUniInput
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Chụp thẻ SV mẫu", fontSize = 12.sp)
                            }
                        }

                        Button(
                            onClick = {
                                val finalCard = studentCardBase64.ifBlank {
                                    ImageUtils.generateSampleStudentCardBase64(
                                        studentName = currentUser.fullName,
                                        studentCode = studentCodeInput,
                                        universityName = studentUniInput
                                    )
                                }
                                studentCardBase64 = finalCard
                                repository.submitStudentCardForVerification(
                                    studentIdCode = studentCodeInput,
                                    universityName = studentUniInput,
                                    cardImageBase64 = finalCard
                                )
                                verifyBanner = "Đã gửi ảnh thẻ sinh viên thành công! Vui lòng chờ Quản trị viên (Admin) duyệt."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gửi ảnh Thẻ Sinh Viên chờ Admin duyệt")
                        }

                        if (verifyBanner != null || currentUser.verificationStatus == VerificationStatus.PENDING) {
                            Text(
                                text = verifyBanner ?: "Trạng thái hiện tại: Đang chờ Admin xét duyệt ảnh thẻ sinh viên.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                        }
                    }
                }
            }
        }

        // 2. CHỦ TRỌ GỬI HỒ SƠ CHỜ ADMIN XÁC MINH TÍCH XANH
        if (currentUser.role == UserRole.LANDLORD) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (currentUser.landlordVerified) {
                        VerifiedBlue.copy(alpha = 0.14f)
                    } else {
                        Color(0xFFFEF3C7)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = VerifiedBlue
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Xác minh Chủ Trọ (Nhận Tích Xanh từ Admin)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    if (currentUser.landlordVerified) {
                        Text(
                            text = "✓ Tài khoản Chủ trọ của bạn đã được Admin xác minh và gắn Tích Xanh!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VerifiedBlue
                        )
                    } else {
                        OutlinedTextField(
                            value = landlordProofInput,
                            onValueChange = { landlordProofInput = it },
                            label = { Text("Thông tin CCCD & Địa chỉ giấy phép nhà trọ") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                repository.submitLandlordVerification(landlordProofInput)
                                verifyBanner = "Đã gửi yêu cầu xác minh chủ trọ! Vui lòng chờ Admin duyệt cấp Tích Xanh."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Gửi hồ sơ chờ Admin cấp Tích Xanh")
                        }
                        if (verifyBanner != null || currentUser.verificationStatus == VerificationStatus.PENDING) {
                            Text(
                                text = verifyBanner ?: "Đang chờ Admin xác minh hồ sơ chủ trọ.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                        }
                    }
                }
            }
        }

        // 3. FORM ĐĂNG BÀI (Chỉ mở cho Chủ trọ hoặc Sinh viên đã được Admin duyệt ảnh thẻ SV)
        val canPostRoom = when (currentUser.role) {
            UserRole.STUDENT -> currentUser.studentCardVerified
            UserRole.LANDLORD -> true
            UserRole.ADMIN -> true
        }

        if (canPostRoom) {
            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val postType = if (currentUser.role == UserRole.STUDENT) {
                        ListingType.STUDENT_PASS
                    } else {
                        ListingType.LANDLORD_RENTAL
                    }

                    Text(
                        text = if (postType == ListingType.STUDENT_PASS) {
                            "Đăng bài Pass lại trọ (Sinh viên đã duyệt thẻ)"
                        } else {
                            "Đăng bài Cho thuê phòng trọ mới"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )

                    OutlinedTextField(
                        value = roomTitle,
                        onValueChange = { roomTitle = it },
                        label = { Text("Tên trọ / Tiêu đề bài đăng") },
                        placeholder = { Text("VD: Pass phòng khép kín đủ đồ cổng ĐH Hạ Long") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceMillionText,
                            onValueChange = { priceMillionText = it },
                            label = { Text("Giá (triệu/tháng)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = distanceKmText,
                            onValueChange = { distanceKmText = it },
                            label = { Text("Cách trường (km)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = maxOccupantsText,
                            onValueChange = { maxOccupantsText = it },
                            label = { Text("Số người ở tối đa") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = areaM2Text,
                            onValueChange = { areaM2Text = it },
                            label = { Text("Diện tích (m²)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minContractMonthsText,
                            onValueChange = { minContractMonthsText = it },
                            label = { Text("Hợp đồng tối thiểu (tháng)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = availableRoomsText,
                            onValueChange = { availableRoomsText = it },
                            label = { Text("Số lượng phòng trống") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Loại hình:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        FilterChip(
                            selected = !withLandlord,
                            onClick = { withLandlord = false },
                            label = { Text("Không chung chủ") }
                        )
                        FilterChip(
                            selected = withLandlord,
                            onClick = { withLandlord = true },
                            label = { Text("Chung chủ") }
                        )
                    }

                    Text(
                        text = "Chọn tiện ích phòng (Mỗi tiêu chí = 1★, hiện có ${selectedAmenities.size}★):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Amenity.entries.forEach { amenity ->
                            val selected = selectedAmenities.contains(amenity)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (selected) selectedAmenities.remove(amenity)
                                    else selectedAmenities.add(amenity)
                                },
                                label = { Text("${amenity.shortLabel} (+1★)", fontSize = 12.sp) }
                            )
                        }
                    }

                    Text(
                        text = "Chi phí dịch vụ (Điện, Nước, Rác, Mạng):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = electricityCost,
                            onValueChange = { electricityCost = it },
                            label = { Text("Tiền điện") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = waterCost,
                            onValueChange = { waterCost = it },
                            label = { Text("Tiền nước") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = trashCost,
                            onValueChange = { trashCost = it },
                            label = { Text("Tiền rác") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = internetCost,
                            onValueChange = { internetCost = it },
                            label = { Text("Tiền mạng / Wifi") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = addressText,
                        onValueChange = { addressText = it },
                        label = { Text("Địa chỉ chi tiết") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = descriptionText,
                        onValueChange = { descriptionText = it },
                        label = { Text("Mô tả chi tiết phòng trọ") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Hình ảnh phòng trọ (${roomPhotosBase64.size} ảnh đã chọn):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    if (roomPhotosBase64.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            roomPhotosBase64.forEachIndexed { idx, img ->
                                Box(
                                    modifier = Modifier
                                        .size(width = 110.dp, height = 78.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                ) {
                                    Base64OrFallbackImage(
                                        base64 = img,
                                        fallbackTitle = "Ảnh phòng",
                                        paletteIndex = idx,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { roomPhotoPicker.launch("image/*") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chọn ảnh trọ từ máy", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val sampleTitle = roomTitle.ifBlank { "Ảnh phòng trọ mới" }
                                roomPhotosBase64.add(
                                    ImageUtils.generateSampleRoomPhotoBase64(sampleTitle, roomPhotosBase64.size)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Thêm ảnh trọ mẫu", fontSize = 12.sp)
                        }
                    }

                    Button(
                        onClick = {
                            val titleFinal = roomTitle.ifBlank {
                                if (postType == ListingType.STUDENT_PASS) {
                                    "Pass phòng trọ sinh viên của ${currentUser.fullName}"
                                } else {
                                    "Phòng trọ mới của ${currentUser.fullName}"
                                }
                            }
                            repository.createRoomListing(
                                title = titleFinal,
                                listingType = postType,
                                priceMillion = priceMillionText.toDoubleOrNull() ?: 1.8,
                                distanceToCurrentUniKm = distanceKmText.toDoubleOrNull() ?: 1.0,
                                withLandlord = withLandlord,
                                maxOccupants = maxOccupantsText.toIntOrNull() ?: 2,
                                areaM2 = areaM2Text.toIntOrNull() ?: 22,
                                minContractMonths = minContractMonthsText.toIntOrNull() ?: 6,
                                availableRooms = availableRoomsText.toIntOrNull() ?: 1,
                                address = addressText,
                                description = descriptionText,
                                amenities = selectedAmenities.toList(),
                                electricityCost = electricityCost,
                                waterCost = waterCost,
                                trashCost = trashCost,
                                internetCost = internetCost,
                                otherCosts = otherCosts,
                                imagesBase64 = roomPhotosBase64.toList()
                            )
                            onRoomCreated()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Đăng bài ngay", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * MÀN HÌNH TÀI KHOẢN CÁ NHÂN DÀNH CHO SINH VIÊN & CHỦ TRỌ
 * (Hoàn toàn tách biệt với màn hình Quản trị viên Admin)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserAccountScreen(
    repository: TimTroRepository,
    onRoomClick: (io.uhl.timtro.data.RoomListing) -> Unit = {},
    onOpenSupportChat: () -> Unit = {}
) {
    val user = repository.currentUser
    val myRooms = repository.rooms.filter { it.sellerId == user.id }
    val selectedUni = repository.selectedUniversity ?: repository.universities.first()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_tro),
                            contentDescription = null,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = user.fullName,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                )
                                if (user.landlordVerified) {
                                    VerifiedBlueBadge()
                                } else if (user.studentCardVerified) {
                                    VerifiedStudentBadge()
                                }
                            }
                            Text(
                                text = "Tài khoản: @${user.username} • Vai trò: ${user.role.label}",
                                fontSize = 12.sp
                            )
                        }
                    }

                    HorizontalDivider()

                    Text(text = "Email: ${user.email}", fontSize = 13.sp)
                    Text(text = "Số điện thoại: ${user.phone}", fontSize = 13.sp)
                    Text(
                        text = "Trạng thái xác minh: ${user.verificationStatus.label}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    OutlinedButton(
                        onClick = onOpenSupportChat,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chat với CSKH (Admin)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "Bài đăng của tôi (${myRooms.size}) — Ấn vào để sửa/xoá",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        items(myRooms.size) { idx ->
            val room = myRooms[idx]
            RoomListItemCard(
                room = room,
                selectedUniversityId = selectedUni.id,
                onClick = { onRoomClick(room) }
            )
        }

        // Nút Đăng xuất đặt ở cuối tab Tôi
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { repository.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = PriceRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Đăng xuất tài khoản", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * MÀN HÌNH QUẢN TRỊ VIÊN (CHỈ HIỂN THỊ KHI ĐĂNG NHẬP TÀI KHOẢN ADMIN: admin / 112233)
 * 1. Ghim Đơn tố cáo vi phạm (kèm ảnh bằng chứng) lên ngay đầu tab
 * 2. Duyệt Chủ trọ (Tích xanh) & Thẻ Sinh Viên dạng danh sách ngắn gọn có ô Tìm kiếm & Bộ lọc
 * 3. Quản lý & Thêm tài khoản Admin mới + Đăng xuất ở cuối trang
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    repository: TimTroRepository
) {
    var verifySearchQuery by remember { mutableStateOf("") }
    var verifyFilterMode by remember { mutableStateOf("ALL") } // ALL, PENDING, LANDLORD, STUDENT
    var inspectingUserId by remember { mutableStateOf<String?>(null) }
    var inspectingReport by remember { mutableStateOf<RoomReport?>(null) }

    var showAddAdminSection by remember { mutableStateOf(false) }
    var newAdminUsername by remember { mutableStateOf("") }
    var newAdminPassword by remember { mutableStateOf("") }
    var newAdminFullName by remember { mutableStateOf("") }
    var newAdminPhone by remember { mutableStateOf("") }
    var adminActionBanner by remember { mutableStateOf<String?>(null) }

    val adminAccounts = repository.users.filter { it.role == UserRole.ADMIN }
    val pendingReportsCount = repository.reports.count { it.status != "RESOLVED" }
    val sortedReports = repository.reports.sortedWith(
        compareBy<RoomReport> { it.status == "RESOLVED" }.thenByDescending { it.createdAtMillis }
    )

    val allCandidates = repository.users.filter { it.role != UserRole.ADMIN }
    val pendingUsersCount = allCandidates.count { it.verificationStatus == VerificationStatus.PENDING }

    val filteredCandidates = allCandidates
        .filter { u ->
            val matchFilter = when (verifyFilterMode) {
                "PENDING" -> u.verificationStatus == VerificationStatus.PENDING
                "LANDLORD" -> u.role == UserRole.LANDLORD
                "STUDENT" -> u.role == UserRole.STUDENT
                else -> true
            }
            val q = verifySearchQuery.trim()
            val matchQuery = q.isBlank() ||
                u.fullName.contains(q, ignoreCase = true) ||
                u.username.contains(q, ignoreCase = true) ||
                u.phone.contains(q, ignoreCase = true) ||
                u.studentIdCode.contains(q, ignoreCase = true) ||
                u.email.contains(q, ignoreCase = true)
            matchFilter && matchQuery
        }
        .sortedByDescending { it.verificationStatus == VerificationStatus.PENDING }

    // Hộp thoại xem chi tiết hồ sơ & ảnh thẻ sinh viên để duyệt
    val inspectingUser = inspectingUserId?.let { id -> repository.users.find { it.id == id } }
    if (inspectingUser != null) {
        AdminVerifyDetailDialog(
            user = inspectingUser,
            onDismiss = { inspectingUserId = null },
            onApprove = {
                repository.adminApproveVerification(inspectingUser.id)
                inspectingUserId = null
            },
            onReject = {
                repository.adminRejectVerification(inspectingUser.id)
                inspectingUserId = null
            }
        )
    }

    // Hộp thoại xem chi tiết bằng chứng tố cáo
    if (inspectingReport != null) {
        val rep = inspectingReport!!
        AlertDialog(
            onDismissRequest = { inspectingReport = null },
            title = {
                Text("Chi tiết đơn tố cáo", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Phòng bị tố cáo: ${rep.roomTitle}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Người gửi: ${rep.reporterName}", fontSize = 13.sp)
                    Text("Lý do: ${rep.reason}", fontSize = 13.sp, color = PriceRed, fontWeight = FontWeight.SemiBold)
                    if (rep.description.isNotBlank()) {
                        Text("Mô tả: ${rep.description}", fontSize = 13.sp)
                    }
                    if (rep.evidenceImageBase64.isNotBlank()) {
                        Text("Hình ảnh bằng chứng:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            Base64OrFallbackImage(
                                base64 = rep.evidenceImageBase64,
                                fallbackTitle = "Bằng chứng",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            repository.deleteRoomListing(rep.roomId)
                            repository.adminResolveReport(rep.id)
                            inspectingReport = null
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PriceRed)
                    ) {
                        Text("Xoá bài trọ", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            repository.adminResolveReport(rep.id)
                            inspectingReport = null
                        }
                    ) {
                        Text("Đánh dấu đã xử lý", fontSize = 12.sp)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { inspectingReport = null }) {
                    Text("Đóng")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header trạng thái đồng bộ trực tuyến
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Admin: ${repository.currentUser.fullName} (@${repository.currentUser.username})",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = repository.firebaseStatusMessage,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // 1. GHIM LÊN ĐẦU TAB: ĐƠN TỐ CÁO VI PHẠM
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (pendingReportsCount > 0) {
                        PriceRed.copy(alpha = 0.09f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = null,
                                tint = PriceRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ghim: Đơn tố cáo vi phạm (${repository.reports.size})",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                        if (pendingReportsCount > 0) {
                            Surface(
                                color = PriceRed,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "$pendingReportsCount mới",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (sortedReports.isEmpty()) {
                        Text(
                            text = "Hiện chưa có đơn tố cáo nào từ thành viên.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        sortedReports.forEach { rep ->
                            val isResolved = rep.status == "RESOLVED"
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { inspectingReport = rep }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Flag,
                                        contentDescription = null,
                                        tint = if (isResolved) Color.Gray else PriceRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rep.roomTitle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${rep.reason} • Từ: ${rep.reporterName}",
                                            fontSize = 11.sp,
                                            color = if (isResolved) MaterialTheme.colorScheme.onSurfaceVariant else PriceRed,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { inspectingReport = rep },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isResolved) "Đã xử lý" else "Xem & Xử lý",
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. DUYỆT CHỦ TRỌ & THẺ SINH VIÊN (DANH SÁCH NGẮN GỌN + TÌM KIẾM)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Duyệt Tích Xanh & Thẻ SV (${filteredCandidates.size})",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }

                    // Ô tìm kiếm
                    OutlinedTextField(
                        value = verifySearchQuery,
                        onValueChange = { verifySearchQuery = it },
                        placeholder = { Text("Tìm tên, @username, MSSV, SĐT...", fontSize = 13.sp) },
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

                    // Chip lọc nhanh
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        FilterChip(
                            selected = verifyFilterMode == "ALL",
                            onClick = { verifyFilterMode = "ALL" },
                            label = { Text("Tất cả (${allCandidates.size})", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = verifyFilterMode == "PENDING",
                            onClick = { verifyFilterMode = "PENDING" },
                            label = { Text("Chờ duyệt ($pendingUsersCount)", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = verifyFilterMode == "LANDLORD",
                            onClick = { verifyFilterMode = "LANDLORD" },
                            label = { Text("Chủ trọ", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = verifyFilterMode == "STUDENT",
                            onClick = { verifyFilterMode = "STUDENT" },
                            label = { Text("Sinh viên", fontSize = 11.sp) }
                        )
                    }

                    if (filteredCandidates.isEmpty()) {
                        Text(
                            text = "Không tìm thấy tài khoản phù hợp.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    } else {
                        filteredCandidates.forEach { user ->
                            val isPending = user.verificationStatus == VerificationStatus.PENDING
                            val isApproved = user.landlordVerified || user.studentCardVerified

                            Surface(
                                color = if (isPending) {
                                    StarGold.copy(alpha = 0.13f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { inspectingUserId = user.id }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = user.fullName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (user.landlordVerified) {
                                                VerifiedBlueBadge(text = "Tích xanh")
                                            } else if (user.studentCardVerified) {
                                                VerifiedStudentBadge()
                                            } else if (isPending) {
                                                Surface(
                                                    color = StarGold.copy(alpha = 0.25f),
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        text = "Chờ duyệt",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFB45309),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        val subInfo = if (user.role == UserRole.STUDENT) {
                                            "@${user.username} • SV ${if (user.studentIdCode.isNotBlank()) "(${user.studentIdCode})" else ""}"
                                        } else {
                                            "@${user.username} • Chủ trọ • ${user.phone}"
                                        }
                                        Text(
                                            text = subInfo,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (isPending) {
                                        Button(
                                            onClick = { repository.adminApproveVerification(user.id) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (user.role == UserRole.LANDLORD) VerifiedBlue else PassStudentGreen
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("Duyệt", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { inspectingUserId = user.id },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(if (isApproved) "Hồ sơ" else "Xem", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. QUẢN LÝ & THÊM TÀI KHOẢN ADMIN MỚI (Thu gọn/Mở rộng gọn gàng)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAddAdminSection = !showAddAdminSection }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.PersonAdd,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Quản lý & Thêm Admin (${adminAccounts.size})",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = if (showAddAdminSection) "Thu gọn ▲" else "Mở rộng ▼",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (showAddAdminSection) {
                        adminAccounts.forEach { adm ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "• @${adm.username} - ${adm.fullName} (${adm.phone})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newAdminUsername,
                                onValueChange = { newAdminUsername = it },
                                label = { Text("Tên đăng nhập") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newAdminPassword,
                                onValueChange = { newAdminPassword = it },
                                label = { Text("Mật khẩu") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newAdminFullName,
                                onValueChange = { newAdminFullName = it },
                                label = { Text("Họ tên Admin") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newAdminPhone,
                                onValueChange = { newAdminPhone = it },
                                label = { Text("SĐT") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (adminActionBanner != null) {
                            Text(
                                text = adminActionBanner!!,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PassStudentGreen
                            )
                        }

                        Button(
                            onClick = {
                                val res = repository.createNewAdminByAdmin(
                                    newUsername = newAdminUsername,
                                    newPassword = newAdminPassword,
                                    fullName = newAdminFullName,
                                    phone = newAdminPhone
                                )
                                res.onSuccess { created ->
                                    adminActionBanner = "✓ Đã thêm Admin '@${created.username}' và đồng bộ lên hệ thống!"
                                    newAdminUsername = ""
                                    newAdminPassword = ""
                                    newAdminFullName = ""
                                    newAdminPhone = ""
                                }.onFailure { err ->
                                    adminActionBanner = "Lỗi: ${err.message}"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Thêm tài khoản Admin")
                        }
                    }
                }
            }
        }

        // 4. ĐĂNG XUẤT Ở CUỐI TAB ADMIN
        item {
            Button(
                onClick = { repository.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = PriceRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Đăng xuất tài khoản Admin", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AdminVerifyDetailDialog(
    user: UserProfile,
    onDismiss: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Hồ sơ: ${user.fullName}",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Tài khoản: @${user.username} • Vai trò: ${user.role.label}", fontSize = 13.sp)
                Text("SĐT: ${user.phone} • Email: ${user.email}", fontSize = 12.sp)
                Text(
                    text = "Trạng thái: ${user.verificationStatus.label}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )

                if (user.role == UserRole.STUDENT) {
                    Text(
                        text = "MSSV: ${user.studentIdCode.ifBlank { "Chưa nhập" }}\nTrường: ${user.studentUniversityName.ifBlank { "Chưa nhập" }}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (user.studentCardImageBase64.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.6f)
                                .clip(RoundedCornerShape(10.dp))
                        ) {
                            Base64OrFallbackImage(
                                base64 = user.studentCardImageBase64,
                                fallbackTitle = "Ảnh thẻ SV ${user.fullName}",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Text(
                            text = "Sinh viên này chưa tải ảnh thẻ sinh viên lên.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = "Giấy tờ / Địa chỉ nhà trọ:\n${user.landlordAddressProof.ifBlank { "Chưa cung cấp hồ sơ nhà trọ" }}",
                        fontSize = 13.sp
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onReject) {
                    Text("Thu hồi / Từ chối", fontSize = 12.sp)
                }
                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (user.role == UserRole.LANDLORD) VerifiedBlue else PassStudentGreen
                    )
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (user.role == UserRole.LANDLORD) "Cấp Tích Xanh" else "Duyệt Thẻ SV",
                        fontSize = 12.sp
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}

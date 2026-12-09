-- =====================================================================
-- CƠ SỞ DỮ LIỆU SQL MẪU DEMO: ỨNG DỤNG TÌM TRỌ SINH VIÊN (io.uhl.timtro)
-- Tài khoản Admin gốc: username = 'admin' | password = '112233'
-- =====================================================================

CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(64) PRIMARY KEY,
    username VARCHAR(64) UNIQUE NOT NULL,
    password VARCHAR(128) NOT NULL,
    full_name NVARCHAR(128) NOT NULL,
    email VARCHAR(128),
    phone VARCHAR(32),
    role VARCHAR(32) NOT NULL, -- 'STUDENT', 'LANDLORD', 'ADMIN'
    landlord_verified BOOLEAN DEFAULT FALSE,
    student_card_verified BOOLEAN DEFAULT FALSE,
    verification_status VARCHAR(32) DEFAULT 'NONE',
    student_id_code VARCHAR(32),
    student_university_name NVARCHAR(128),
    landlord_address_proof NVARCHAR(255)
);

CREATE TABLE IF NOT EXISTS rooms (
    id VARCHAR(64) PRIMARY KEY,
    title NVARCHAR(200) NOT NULL,
    seller_id VARCHAR(64) NOT NULL,
    seller_name NVARCHAR(128) NOT NULL,
    seller_phone VARCHAR(32),
    seller_verified_landlord BOOLEAN DEFAULT FALSE,
    seller_verified_student BOOLEAN DEFAULT FALSE,
    listing_type VARCHAR(32) NOT NULL, -- 'LANDLORD_RENTAL', 'STUDENT_PASS'
    price_million DECIMAL(5,2) NOT NULL,
    distance_uhl_cs1_km DECIMAL(5,2) DEFAULT 1.0,
    distance_uhl_cs2_km DECIMAL(5,2) DEFAULT 5.0,
    with_landlord BOOLEAN DEFAULT FALSE,
    max_occupants INT DEFAULT 2,
    area_m2 INT DEFAULT 22,
    address NVARCHAR(255),
    description NVARCHAR(500),
    amenities_csv VARCHAR(255),
    amenity_star_count INT DEFAULT 1,
    electricity_cost NVARCHAR(100),
    water_cost NVARCHAR(100),
    trash_cost NVARCHAR(100),
    internet_cost NVARCHAR(100),
    other_costs NVARCHAR(200),
    FOREIGN KEY (seller_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS bookings (
    id VARCHAR(64) PRIMARY KEY,
    room_id VARCHAR(64) NOT NULL,
    room_title NVARCHAR(200) NOT NULL,
    buyer_id VARCHAR(64) NOT NULL,
    buyer_name NVARCHAR(128) NOT NULL,
    seller_id VARCHAR(64) NOT NULL,
    seller_name NVARCHAR(128) NOT NULL,
    created_at_millis BIGINT NOT NULL,
    expires_at_millis BIGINT NOT NULL,
    status VARCHAR(32) NOT NULL, -- 'PENDING_24H', 'CONFIRMED', 'EXPIRED_24H', 'CANCELLED'
    FOREIGN KEY (room_id) REFERENCES rooms(id)
);

CREATE TABLE IF NOT EXISTS reviews (
    id VARCHAR(64) PRIMARY KEY,
    seller_id VARCHAR(64) NOT NULL,
    reviewer_id VARCHAR(64) NOT NULL,
    reviewer_name NVARCHAR(128) NOT NULL,
    is_anonymous BOOLEAN DEFAULT FALSE,
    rating INT NOT NULL,
    comment NVARCHAR(500) NOT NULL,
    room_title NVARCHAR(200),
    FOREIGN KEY (seller_id) REFERENCES users(id)
);

-- 1. THÊM DANH SÁCH TÀI KHOẢN MẪU (BAO GỒM ADMIN: admin / 112233)
INSERT INTO users VALUES
('admin_root', 'admin', '112233', 'Quản Trị Viên Hệ Thống (Admin)', 'admin@timtro.uhl.io', '0900111222', 'ADMIN', TRUE, TRUE, 'APPROVED', '', '', ''),
('student_current', 'sinhvien', '123456', 'Nguyễn Văn An (Sinh viên)', 'an.nguyen@daihochalong.edu.vn', '0396199056', 'STUDENT', FALSE, FALSE, 'NONE', 'UHL2024089', 'Trường Đại học Hạ Long', ''),
('student_ngoc_verified', 'ngocsv', '123456', 'Trần Minh Ngọc (SV năm 4 Pass trọ)', 'ngoc.tran@daihochalong.edu.vn', '0355889900', 'STUDENT', FALSE, TRUE, 'APPROVED', 'UHL2104512', 'Trường Đại học Hạ Long', ''),
('student_nam_pending', 'namsv', '123456', 'Lê Hoàng Nam (SV chờ duyệt thẻ)', 'nam.le@daihochalong.edu.vn', '0344556677', 'STUDENT', FALSE, FALSE, 'PENDING', 'UHL2201198', 'Trường Đại học Hạ Long', ''),
('landlord_hung', 'chuhung', '123456', 'Chú Hùng - Chủ chuỗi Trọ Xanh UHL', 'hung.chutro@gmail.com', '0912345678', 'LANDLORD', TRUE, FALSE, 'APPROVED', '', '', 'Giấy chứng nhận ĐKKD nhà trọ số 258/UB-QN, CCCD đã đối chiếu'),
('landlord_lan', 'colan', '123456', 'Cô Lan - Nhà Trọ Hồng Hải', 'lan.honghai@gmail.com', '0988776655', 'LANDLORD', TRUE, FALSE, 'APPROVED', '', '', 'Sổ đỏ chính chủ Số 42 Nguyễn Văn Cừ, Hồng Hải, Hạ Long'),
('landlord_pending', 'anhtuan', '123456', 'Anh Tuấn - Khu Trọ Sinh Viên Mới', 'tuan.nhatro@gmail.com', '0977112233', 'LANDLORD', FALSE, FALSE, 'PENDING', '', '', 'CCCD 022091004512 - Địa chỉ: Ngõ 18 Nam Khê, Uông Bí');

-- 2. THÊM DANH SÁCH PHÒNG TRỌ MẪU DEMO
INSERT INTO rooms VALUES
('room_1', 'Trọ Xanh Khép Kín Cổng Trường CS1', 'landlord_hung', 'Chú Hùng - Chủ chuỗi Trọ Xanh UHL', '0912345678', TRUE, FALSE, 'LANDLORD_RENTAL', 1.80, 0.5, 12.0, FALSE, 3, 25, 'Ngõ 256 Bạch Đằng, P. Nam Khê, TP. Uông Bí', 'Phòng khép kín mới xây, có gác xép rộng, khóa vân tay an ninh 24/7, giờ giấc tự do không chung chủ.', 'WIFI,WASHING_MACHINE,COOKING_SPACE,PRIVATE_BALCONY,AIR_CONDITIONER,WATER_HEATER,PARKING', 7, '3.500đ / kWh', '60.000đ / người/tháng', '15.000đ / phòng/tháng', '50.000đ / phòng/tháng', 'Miễn phí gửi 2 xe máy'),
('room_2', 'Pass Gấp Phòng Studio Đủ Đồ (SV Ra Trường)', 'student_ngoc_verified', 'Trần Minh Ngọc (SV năm 4 Pass trọ)', '0355889900', FALSE, TRUE, 'STUDENT_PASS', 1.50, 0.8, 11.0, FALSE, 2, 20, 'Số 14 Ngõ Sinh Viên, Nam Khê, Uông Bí', 'Tốt nghiệp sớm nên pass lại hợp đồng phòng trọ giá sinh viên, tặng lại bàn học và kệ bếp.', 'WIFI,COOKING_SPACE,SHARED_BALCONY,WATER_HEATER,PARKING', 5, '3.500đ / kWh', '50.000đ / người/tháng', '10.000đ / phòng/tháng', 'Miễn phí Wifi', 'Cọc 1 tháng, vào ở ngay'),
('room_3', 'Nhà Trọ Hồng Hải View Biển Đủ Nội Thất', 'landlord_lan', 'Cô Lan - Nhà Trọ Hồng Hải', '0988776655', TRUE, FALSE, 'LANDLORD_RENTAL', 2.60, 7.0, 0.9, FALSE, 3, 28, 'Ngõ 62 Nguyễn Văn Cừ, P. Hồng Hải, TP. Hạ Long', 'Phòng rộng 28m2, ban công riêng phơi đồ nắng thoáng, máy giặt riêng từng tầng.', 'WIFI,WASHING_MACHINE,COOKING_SPACE,PRIVATE_BALCONY,AIR_CONDITIONER,WATER_HEATER', 6, '3.800đ / kWh', '25.000đ / khối', '20.000đ / tháng', '60.000đ / phòng/tháng', 'Thang máy + để xe miễn phí'),
('room_4', 'Phòng Trọ Gia Đình An Ninh (Chung Chủ)', 'landlord_hung', 'Chú Hùng - Chủ chuỗi Trọ Xanh UHL', '0912345678', TRUE, FALSE, 'LANDLORD_RENTAL', 1.20, 2.5, 4.0, TRUE, 2, 18, 'Khu 4 Quang Trung, TP. Uông Bí, Quảng Ninh', 'Phòng tầng 2 trong nhà nguyên căn chung chủ cực kỳ an ninh, yên tĩnh học tập.', 'WIFI,WASHING_MACHINE,SHARED_BALCONY,PARKING', 4, '3.000đ / kWh', '40.000đ / người/tháng', 'Miễn phí', '30.000đ / tháng', 'Đóng cổng lúc 23h30'),
('room_5', 'Căn Hộ Mini Sinh Viên Ghép Nhóm 4 Người', 'landlord_lan', 'Cô Lan - Nhà Trọ Hồng Hải', '0988776655', TRUE, FALSE, 'LANDLORD_RENTAL', 3.20, 12.0, 6.0, FALSE, 4, 35, 'Khu đô thị Cột 5, P. Hồng Hà, TP. Hạ Long', 'Phòng lớn ở tối đa 4 bạn sinh viên, chia đầu người chỉ 800k/tháng.', 'WIFI,WASHING_MACHINE,COOKING_SPACE,PRIVATE_BALCONY,AIR_CONDITIONER,WATER_HEATER,PARKING', 7, '3.500đ / kWh', '60.000đ / người/tháng', '20.000đ / phòng/tháng', '70.000đ / phòng/tháng', 'Miễn phí quản lý');

-- 3. THÊM ĐÁNH GIÁ MẪU (CÔNG KHAI & ẨN DANH)
INSERT INTO reviews VALUES
('rev_1', 'landlord_hung', 'student_ngoc_verified', 'Trần Minh Ngọc', FALSE, 5, 'Chú Hùng rất nhiệt tình, phòng sạch giống hệt ảnh, điện nước minh bạch đúng giá.', 'Trọ Xanh Khép Kín Cổng Trường CS1'),
('rev_2', 'landlord_hung', 'student_current', 'Nguyễn Văn An (Sinh viên)', TRUE, 4, 'An ninh tốt, wifi mạnh, khu để xe rộng rãi. Mình đánh giá ở chế độ ẩn danh.', 'Phòng Trọ Gia Đình An Ninh (Chung Chủ)'),
('rev_3', 'landlord_lan', 'student_ngoc_verified', 'Trần Minh Ngọc', FALSE, 5, 'Phòng gần cơ sở Hạ Long, ban công thoáng mát, cô chủ dễ tính.', 'Nhà Trọ Hồng Hải View Biển Đủ Nội Thất');

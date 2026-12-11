<p align="center">
  <img src="app/src/main/res/drawable/logo_tro.png" alt="Logo Tìm Trọ Sinh Viên" width="140" />
</p>

<h1 align="center">Ứng Dụng Tìm Trọ Sinh Viên (TimTro)</h1>

<p align="center">
  <b>Bài thi môn Lập trình trên thiết bị di động (Android Kotlin & Jetpack Compose)</b><br/>
  Phiên bản hiện tại: <code>v1.4</code> • Package: <code>io.uhl.timtro</code>
</p>

---

## Thông tin nhóm thực hiện

| Vai trò | Họ và tên |
| :--- | :--- |
| **Giảng viên hướng dẫn (GVHD)** | **ThS. Nguyễn Duy Sơn** |
| **Thành viên 1** | **Phạm Kim Thành** |
| **Thành viên 2** | **Trần Minh Quang** |

---

## Giới thiệu dự án

**Tìm Trọ Sinh Viên (`TimTro`)** là ứng dụng di động Android xây dựng bằng **Kotlin** và **Jetpack Compose (Material 3)**, giúp sinh viên tìm kiếm phòng trọ uy tín xung quanh trường đại học, đồng thời hỗ trợ sinh viên **pass lại phòng trọ** an toàn và minh bạch.

Ứng dụng giải quyết bài toán chống lừa đảo thuê trọ nhờ cơ chế **xác minh 2 chiều bởi Quản trị viên (Admin)**:
- **Chủ trọ** được Admin kiểm duyệt hồ sơ và cấp **Tích xanh uy tín**.
- **Sinh viên** muốn đăng bài pass lại trọ bắt buộc tải lên **ảnh Thẻ sinh viên** và phải được Admin duyệt trước khi mở khóa tính năng đăng bài.

---

## Tính năng nổi bật

1. **Đăng ký / Đăng nhập & Phân quyền rõ ràng (Sinh viên • Chủ trọ • Admin)**
   - Giao diện và quyền hạn tách biệt hoàn toàn theo từng loại tài khoản.
   - Lưu phiên đăng nhập bền vững (không bị văng ra khi xóa đa nhiệm); tài khoản Admin có quyền tạo thêm các tài khoản Admin mới.
2. **Chọn trường đại học & Bộ lọc tìm kiếm thông minh**
   - Yêu cầu chọn trường khi vào app để tính khoảng cách chính xác từ từng phòng trọ đến trường (hiển thị gọn cạnh giá, ví dụ `(0.5km)`, `(7km)`).
   - Bộ lọc đầy đủ: khoảng cách (`<1km`, `1-5km`, `5-10km`, `>10km`), sắp xếp giá (thấp ➔ cao, cao ➔ thấp), loại hình (**Chung chủ / Không chung chủ**), và tiện ích (**Wifi, máy giặt, nấu ăn, ban công riêng/chung, điều hòa, nóng lạnh, chỗ để xe...** — mỗi tiêu chí = **1 sao ★**).
3. **Chi tiết phòng trọ minh bạch & Quản lý bài đăng**
   - Hiển thị đầy đủ tên người bán (kèm tích xanh/huy hiệu SV), bộ ảnh phòng, số người ở tối đa, **thời gian hợp đồng tối thiểu**, **số lượng phòng trống**, bảng chi phí (điện, nước, rác, mạng).
   - Chủ trọ và Admin có quyền **Chỉnh sửa thông tin** (ảnh, tiêu chí, giá, số phòng trống...) hoặc **Xoá bài trọ**.
4. **Thuê trọ giữ chỗ 24h (Giới hạn chống spam)**
   - Đồng hồ đếm ngược 24h chờ người bán xác nhận; quá 24h không xác nhận sẽ tự động chuyển trạng thái **Bỏ chỗ**.
   - Giới hạn mỗi tài khoản chỉ được giữ chỗ **tối đa 2 phòng trọ khác nhau trong 1 ngày**, và chặn chủ trọ tự thuê phòng của chính mình.
5. **Đánh giá phòng & Người bán (Hỗ trợ ẩn danh)**
   - Chỉ người đã từng đặt lịch hẹn / thuê trọ mới được viết đánh giá nhận xét, cho phép bật chế độ **Đánh giá ẩn danh**.
6. **Hệ thống Chat riêng, Chat CSKH & Báo trạng thái Offline**
   - Truy cập nhanh **Lịch sử Chat & Chat riêng** ngay góc trên bên phải màn hình mà không cần vào từng trang trọ.
   - Tích hợp **Chat với CSKH** gửi thẳng về tài khoản Admin.
   - Tự động kiểm tra kết nối mạng: báo lỗi đỏ **"Không gửi được (Ngoại tuyến)"** kèm nút **Thử lại** khi mất mạng.
7. **Tố cáo vi phạm kèm hình ảnh bằng chứng**
   - Người dùng có thể tố cáo bài đăng sai sự thật kèm ảnh bằng chứng để Admin kiểm tra và xử lý/xoá bài.

---

## Công nghệ & Kiến trúc

- **Ngôn ngữ & UI:** Kotlin, Jetpack Compose, Material Design 3
- **Cơ sở dữ liệu cục bộ:** SQLite (`timtro_sql.db` — kèm file script [`timtro_demo_database.sql`](timtro_demo_database.sql))
- **Cloud Backend:** Google Firebase (**Authentication**, **Cloud Firestore**, **Firebase Storage**)

---

## Tài khoản mẫu để kiểm thử (Demo)

| Vai trò | Tên đăng nhập | Mật khẩu | Ghi chú |
| :--- | :--- | :--- | :--- |
| **Admin (Quản trị viên)** | `admin` | `112233` | Duyệt tích xanh, duyệt thẻ SV, thêm Admin mới, xử lý tố cáo & CSKH |
| **Sinh viên (chưa duyệt thẻ)** | `sinhvien` | `123456` | Tìm trọ, giữ chỗ 24h, tải ảnh thẻ SV chờ Admin duyệt |
| **Sinh viên (đã duyệt thẻ)** | `ngocsv` | `123456` | Được phép đăng bài pass lại trọ ngay |
| **Chủ trọ (đã có tích xanh)** | `chuhung` | `123456` | Đăng phòng, sửa/xoá phòng, xác nhận đơn giữ chỗ 24h |

---

## Hướng dẫn cài đặt & chạy dự án

1. Clone repository về máy:
   ```bash
   git clone https://github.com/BeThanh11T/bai_thi_kotlin.git
   ```
2. Mở thư mục dự án bằng **Android Studio**.
3. Đợi Gradle đồng bộ xong, chọn thiết bị Android (API 24+) hoặc máy ảo và nhấn **Run** (`Shift + F10`), hoặc build APK bằng lệnh:
   ```bash
   ./gradlew assembleDebug
   ```

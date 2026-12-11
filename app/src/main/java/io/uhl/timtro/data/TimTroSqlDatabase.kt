package io.uhl.timtro.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Cơ sở dữ liệu SQL chuẩn (SQLite) lưu trữ bền vững toàn bộ dữ liệu:
 * - users (Tài khoản Sinh viên, Chủ trọ tích xanh, Admin — không bao giờ mất khi xoá đa nhiệm)
 * - rooms (Danh sách phòng trọ, khoảng cách, sao tiện ích, chi phí, ảnh)
 * - bookings (Đơn giữ chỗ 24h)
 * - reviews (Đánh giá người bán & ẩn danh)
 */
class TimTroSqlDatabase(context: Context) :
    SQLiteOpenHelper(context, "timtro_sql.db", null, 4) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS users (
                id TEXT PRIMARY KEY,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                full_name TEXT NOT NULL,
                email TEXT,
                phone TEXT,
                role TEXT NOT NULL,
                landlord_verified INTEGER DEFAULT 0,
                student_card_verified INTEGER DEFAULT 0,
                verification_status TEXT DEFAULT 'NONE',
                student_id_code TEXT,
                student_university_name TEXT,
                student_card_image_base64 TEXT,
                landlord_address_proof TEXT,
                created_by_admin TEXT
            );
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS rooms (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                seller_id TEXT NOT NULL,
                seller_name TEXT NOT NULL,
                seller_phone TEXT,
                seller_verified_landlord INTEGER DEFAULT 0,
                seller_verified_student INTEGER DEFAULT 0,
                listing_type TEXT NOT NULL,
                price_million REAL NOT NULL,
                distances_encoded TEXT,
                with_landlord INTEGER DEFAULT 0,
                max_occupants INTEGER DEFAULT 2,
                area_m2 INTEGER DEFAULT 20,
                min_contract_months INTEGER DEFAULT 6,
                available_rooms INTEGER DEFAULT 1,
                address TEXT,
                description TEXT,
                amenities_csv TEXT,
                amenity_star_count INTEGER DEFAULT 1,
                electricity_cost TEXT,
                water_cost TEXT,
                trash_cost TEXT,
                internet_cost TEXT,
                other_costs TEXT,
                images_encoded TEXT,
                visual_palette_index INTEGER DEFAULT 0,
                created_at_millis INTEGER DEFAULT 0,
                FOREIGN KEY(seller_id) REFERENCES users(id)
            );
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS bookings (
                id TEXT PRIMARY KEY,
                room_id TEXT NOT NULL,
                room_title TEXT NOT NULL,
                buyer_id TEXT NOT NULL,
                buyer_name TEXT NOT NULL,
                buyer_phone TEXT,
                seller_id TEXT NOT NULL,
                seller_name TEXT NOT NULL,
                created_at_millis INTEGER NOT NULL,
                expires_at_millis INTEGER NOT NULL,
                status TEXT NOT NULL,
                FOREIGN KEY(room_id) REFERENCES rooms(id)
            );
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS reviews (
                id TEXT PRIMARY KEY,
                seller_id TEXT NOT NULL,
                room_id TEXT DEFAULT '',
                reviewer_id TEXT NOT NULL,
                reviewer_name TEXT NOT NULL,
                is_anonymous INTEGER DEFAULT 0,
                rating INTEGER NOT NULL,
                comment TEXT NOT NULL,
                room_title TEXT,
                created_at_millis INTEGER DEFAULT 0,
                FOREIGN KEY(seller_id) REFERENCES users(id)
            );
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS messages (
                id TEXT PRIMARY KEY,
                room_id TEXT NOT NULL,
                room_title TEXT NOT NULL,
                sender_id TEXT NOT NULL,
                sender_name TEXT NOT NULL,
                receiver_id TEXT NOT NULL,
                receiver_name TEXT NOT NULL,
                content TEXT NOT NULL,
                timestamp_millis INTEGER DEFAULT 0,
                send_status TEXT DEFAULT 'SENT'
            );
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS reports (
                id TEXT PRIMARY KEY,
                room_id TEXT NOT NULL,
                room_title TEXT NOT NULL,
                seller_id TEXT NOT NULL,
                reporter_id TEXT NOT NULL,
                reporter_name TEXT NOT NULL,
                reason TEXT NOT NULL,
                description TEXT,
                evidence_image_base64 TEXT,
                status TEXT DEFAULT 'PENDING',
                created_at_millis INTEGER DEFAULT 0
            );
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS reports")
            db.execSQL("DROP TABLE IF EXISTS messages")
            db.execSQL("DROP TABLE IF EXISTS reviews")
            db.execSQL("DROP TABLE IF EXISTS bookings")
            db.execSQL("DROP TABLE IF EXISTS rooms")
            db.execSQL("DROP TABLE IF EXISTS users")
            onCreate(db)
        } else {
            if (oldVersion < 3) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS messages (
                        id TEXT PRIMARY KEY,
                        room_id TEXT NOT NULL,
                        room_title TEXT NOT NULL,
                        sender_id TEXT NOT NULL,
                        sender_name TEXT NOT NULL,
                        receiver_id TEXT NOT NULL,
                        receiver_name TEXT NOT NULL,
                        content TEXT NOT NULL,
                        timestamp_millis INTEGER DEFAULT 0,
                        send_status TEXT DEFAULT 'SENT'
                    );
                    """.trimIndent()
                )
            }
            if (oldVersion < 4) {
                runCatching { db.execSQL("ALTER TABLE rooms ADD COLUMN min_contract_months INTEGER DEFAULT 6") }
                runCatching { db.execSQL("ALTER TABLE rooms ADD COLUMN available_rooms INTEGER DEFAULT 1") }
                runCatching { db.execSQL("ALTER TABLE reviews ADD COLUMN room_id TEXT DEFAULT ''") }
                runCatching { db.execSQL("ALTER TABLE messages ADD COLUMN send_status TEXT DEFAULT 'SENT'") }
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reports (
                        id TEXT PRIMARY KEY,
                        room_id TEXT NOT NULL,
                        room_title TEXT NOT NULL,
                        seller_id TEXT NOT NULL,
                        reporter_id TEXT NOT NULL,
                        reporter_name TEXT NOT NULL,
                        reason TEXT NOT NULL,
                        description TEXT,
                        evidence_image_base64 TEXT,
                        status TEXT DEFAULT 'PENDING',
                        created_at_millis INTEGER DEFAULT 0
                    );
                    """.trimIndent()
                )
            }
        }
    }

    fun loadAllUsers(): List<UserProfile> {
        val list = mutableListOf<UserProfile>()
        val db = readableDatabase
        val c = db.rawQuery("SELECT * FROM users", null)
        while (c.moveToNext()) {
            val roleStr = c.getString(c.getColumnIndexOrThrow("role")) ?: "STUDENT"
            val statusStr = c.getString(c.getColumnIndexOrThrow("verification_status")) ?: "NONE"
            list.add(
                UserProfile(
                    id = c.getString(c.getColumnIndexOrThrow("id")) ?: "",
                    username = c.getString(c.getColumnIndexOrThrow("username")) ?: "",
                    password = c.getString(c.getColumnIndexOrThrow("password")) ?: "123456",
                    fullName = c.getString(c.getColumnIndexOrThrow("full_name")) ?: "",
                    email = c.getString(c.getColumnIndexOrThrow("email")) ?: "",
                    phone = c.getString(c.getColumnIndexOrThrow("phone")) ?: "",
                    role = runCatching { UserRole.valueOf(roleStr) }.getOrDefault(UserRole.STUDENT),
                    landlordVerified = c.getInt(c.getColumnIndexOrThrow("landlord_verified")) == 1,
                    studentCardVerified = c.getInt(c.getColumnIndexOrThrow("student_card_verified")) == 1,
                    verificationStatus = runCatching { VerificationStatus.valueOf(statusStr) }
                        .getOrDefault(VerificationStatus.NONE),
                    studentIdCode = c.getString(c.getColumnIndexOrThrow("student_id_code")) ?: "",
                    studentUniversityName = c.getString(c.getColumnIndexOrThrow("student_university_name")) ?: "",
                    studentCardImageBase64 = c.getString(c.getColumnIndexOrThrow("student_card_image_base64")) ?: "",
                    landlordAddressProof = c.getString(c.getColumnIndexOrThrow("landlord_address_proof")) ?: "",
                    createdByAdmin = c.getString(c.getColumnIndexOrThrow("created_by_admin")) ?: ""
                )
            )
        }
        c.close()
        return list
    }

    fun loadAllRooms(): List<RoomListing> {
        val list = mutableListOf<RoomListing>()
        val db = readableDatabase
        val c = db.rawQuery("SELECT * FROM rooms ORDER BY created_at_millis DESC", null)
        while (c.moveToNext()) {
            val typeStr = c.getString(c.getColumnIndexOrThrow("listing_type")) ?: "LANDLORD_RENTAL"
            val distEncoded = c.getString(c.getColumnIndexOrThrow("distances_encoded")) ?: ""
            val distMap = distEncoded.split(";").mapNotNull { pair ->
                val parts = pair.split("=")
                if (parts.size == 2) {
                    val d = parts[1].toDoubleOrNull()
                    if (d != null) parts[0] to d else null
                } else null
            }.toMap()

            val amenitiesCsv = c.getString(c.getColumnIndexOrThrow("amenities_csv")) ?: ""
            val amenities = amenitiesCsv.split(",").mapNotNull { name ->
                runCatching { Amenity.valueOf(name.trim()) }.getOrNull()
            }

            val imagesEncoded = c.getString(c.getColumnIndexOrThrow("images_encoded")) ?: ""
            val images = if (imagesEncoded.isBlank()) emptyList() else imagesEncoded.split("|||")

            list.add(
                RoomListing(
                    id = c.getString(c.getColumnIndexOrThrow("id")) ?: "",
                    title = c.getString(c.getColumnIndexOrThrow("title")) ?: "",
                    sellerId = c.getString(c.getColumnIndexOrThrow("seller_id")) ?: "",
                    sellerName = c.getString(c.getColumnIndexOrThrow("seller_name")) ?: "",
                    sellerPhone = c.getString(c.getColumnIndexOrThrow("seller_phone")) ?: "",
                    sellerIsVerifiedLandlord = c.getInt(c.getColumnIndexOrThrow("seller_verified_landlord")) == 1,
                    sellerIsVerifiedStudent = c.getInt(c.getColumnIndexOrThrow("seller_verified_student")) == 1,
                    listingType = runCatching { ListingType.valueOf(typeStr) }.getOrDefault(ListingType.LANDLORD_RENTAL),
                    priceMillion = c.getDouble(c.getColumnIndexOrThrow("price_million")),
                    distancesByUniversity = distMap,
                    withLandlord = c.getInt(c.getColumnIndexOrThrow("with_landlord")) == 1,
                    maxOccupants = c.getInt(c.getColumnIndexOrThrow("max_occupants")),
                    areaM2 = c.getInt(c.getColumnIndexOrThrow("area_m2")),
                    minContractMonths = c.getColumnIndex("min_contract_months").let { idx -> if (idx >= 0) c.getInt(idx) else 6 },
                    availableRooms = c.getColumnIndex("available_rooms").let { idx -> if (idx >= 0) c.getInt(idx) else 1 },
                    address = c.getString(c.getColumnIndexOrThrow("address")) ?: "",
                    description = c.getString(c.getColumnIndexOrThrow("description")) ?: "",
                    amenities = amenities,
                    electricityCost = c.getString(c.getColumnIndexOrThrow("electricity_cost")) ?: "",
                    waterCost = c.getString(c.getColumnIndexOrThrow("water_cost")) ?: "",
                    trashCost = c.getString(c.getColumnIndexOrThrow("trash_cost")) ?: "",
                    internetCost = c.getString(c.getColumnIndexOrThrow("internet_cost")) ?: "",
                    otherCosts = c.getString(c.getColumnIndexOrThrow("other_costs")) ?: "",
                    imagesBase64 = images,
                    visualPaletteIndex = c.getInt(c.getColumnIndexOrThrow("visual_palette_index")),
                    createdAtMillis = c.getLong(c.getColumnIndexOrThrow("created_at_millis"))
                )
            )
        }
        c.close()
        return list
    }

    fun loadAllBookings(): List<BookingHold> {
        val list = mutableListOf<BookingHold>()
        val db = readableDatabase
        val c = db.rawQuery("SELECT * FROM bookings ORDER BY created_at_millis DESC", null)
        while (c.moveToNext()) {
            val statusStr = c.getString(c.getColumnIndexOrThrow("status")) ?: "PENDING_24H"
            list.add(
                BookingHold(
                    id = c.getString(c.getColumnIndexOrThrow("id")) ?: "",
                    roomId = c.getString(c.getColumnIndexOrThrow("room_id")) ?: "",
                    roomTitle = c.getString(c.getColumnIndexOrThrow("room_title")) ?: "",
                    buyerId = c.getString(c.getColumnIndexOrThrow("buyer_id")) ?: "",
                    buyerName = c.getString(c.getColumnIndexOrThrow("buyer_name")) ?: "",
                    buyerPhone = c.getString(c.getColumnIndexOrThrow("buyer_phone")) ?: "",
                    sellerId = c.getString(c.getColumnIndexOrThrow("seller_id")) ?: "",
                    sellerName = c.getString(c.getColumnIndexOrThrow("seller_name")) ?: "",
                    createdAtMillis = c.getLong(c.getColumnIndexOrThrow("created_at_millis")),
                    expiresAtMillis = c.getLong(c.getColumnIndexOrThrow("expires_at_millis")),
                    status = runCatching { BookingStatus.valueOf(statusStr) }.getOrDefault(BookingStatus.PENDING_24H)
                )
            )
        }
        c.close()
        return list
    }

    fun loadAllReviews(): List<SellerReview> {
        val list = mutableListOf<SellerReview>()
        val db = readableDatabase
        val c = db.rawQuery("SELECT * FROM reviews ORDER BY created_at_millis DESC", null)
        while (c.moveToNext()) {
            list.add(
                SellerReview(
                    id = c.getString(c.getColumnIndexOrThrow("id")) ?: "",
                    sellerId = c.getString(c.getColumnIndexOrThrow("seller_id")) ?: "",
                    roomId = c.getColumnIndex("room_id").let { idx -> if (idx >= 0) c.getString(idx) ?: "" else "" },
                    reviewerId = c.getString(c.getColumnIndexOrThrow("reviewer_id")) ?: "",
                    reviewerName = c.getString(c.getColumnIndexOrThrow("reviewer_name")) ?: "",
                    isAnonymous = c.getInt(c.getColumnIndexOrThrow("is_anonymous")) == 1,
                    rating = c.getInt(c.getColumnIndexOrThrow("rating")),
                    comment = c.getString(c.getColumnIndexOrThrow("comment")) ?: "",
                    roomTitle = c.getString(c.getColumnIndexOrThrow("room_title")) ?: "",
                    createdAtMillis = c.getLong(c.getColumnIndexOrThrow("created_at_millis"))
                )
            )
        }
        c.close()
        return list
    }

    fun loadAllMessages(): List<ChatMessage> {
        val list = mutableListOf<ChatMessage>()
        val db = readableDatabase
        val c = db.rawQuery("SELECT * FROM messages ORDER BY timestamp_millis ASC", null)
        while (c.moveToNext()) {
            list.add(
                ChatMessage(
                    id = c.getString(c.getColumnIndexOrThrow("id")) ?: "",
                    roomId = c.getString(c.getColumnIndexOrThrow("room_id")) ?: "",
                    roomTitle = c.getString(c.getColumnIndexOrThrow("room_title")) ?: "",
                    senderId = c.getString(c.getColumnIndexOrThrow("sender_id")) ?: "",
                    senderName = c.getString(c.getColumnIndexOrThrow("sender_name")) ?: "",
                    receiverId = c.getString(c.getColumnIndexOrThrow("receiver_id")) ?: "",
                    receiverName = c.getString(c.getColumnIndexOrThrow("receiver_name")) ?: "",
                    content = c.getString(c.getColumnIndexOrThrow("content")) ?: "",
                    timestampMillis = c.getLong(c.getColumnIndexOrThrow("timestamp_millis")),
                    sendStatus = c.getColumnIndex("send_status").let { idx -> if (idx >= 0) c.getString(idx) ?: "SENT" else "SENT" }
                )
            )
        }
        c.close()
        return list
    }

    fun loadAllReports(): List<RoomReport> {
        val list = mutableListOf<RoomReport>()
        val db = readableDatabase
        val c = db.rawQuery("SELECT * FROM reports ORDER BY created_at_millis DESC", null)
        while (c.moveToNext()) {
            list.add(
                RoomReport(
                    id = c.getString(c.getColumnIndexOrThrow("id")) ?: "",
                    roomId = c.getString(c.getColumnIndexOrThrow("room_id")) ?: "",
                    roomTitle = c.getString(c.getColumnIndexOrThrow("room_title")) ?: "",
                    sellerId = c.getString(c.getColumnIndexOrThrow("seller_id")) ?: "",
                    reporterId = c.getString(c.getColumnIndexOrThrow("reporter_id")) ?: "",
                    reporterName = c.getString(c.getColumnIndexOrThrow("reporter_name")) ?: "",
                    reason = c.getString(c.getColumnIndexOrThrow("reason")) ?: "",
                    description = c.getString(c.getColumnIndexOrThrow("description")) ?: "",
                    evidenceImageBase64 = c.getString(c.getColumnIndexOrThrow("evidence_image_base64")) ?: "",
                    status = c.getString(c.getColumnIndexOrThrow("status")) ?: "PENDING",
                    createdAtMillis = c.getLong(c.getColumnIndexOrThrow("created_at_millis"))
                )
            )
        }
        c.close()
        return list
    }

    fun deleteRoomFromSql(roomId: String) {
        writableDatabase.delete("rooms", "id = ?", arrayOf(roomId))
    }

    fun saveAllDataToSql(
        users: List<UserProfile>,
        rooms: List<RoomListing>,
        bookings: List<BookingHold>,
        reviews: List<SellerReview>,
        messages: List<ChatMessage> = emptyList(),
        reports: List<RoomReport> = emptyList()
    ): Int {
        val db = writableDatabase
        var totalRows = 0
        db.beginTransaction()
        try {
            users.forEach { u ->
                val cv = ContentValues().apply {
                    put("id", u.id)
                    put("username", u.username)
                    put("password", u.password)
                    put("full_name", u.fullName)
                    put("email", u.email)
                    put("phone", u.phone)
                    put("role", u.role.name)
                    put("landlord_verified", if (u.landlordVerified) 1 else 0)
                    put("student_card_verified", if (u.studentCardVerified) 1 else 0)
                    put("verification_status", u.verificationStatus.name)
                    put("student_id_code", u.studentIdCode)
                    put("student_university_name", u.studentUniversityName)
                    put("student_card_image_base64", u.studentCardImageBase64)
                    put("landlord_address_proof", u.landlordAddressProof)
                    put("created_by_admin", u.createdByAdmin)
                }
                db.insertWithOnConflict("users", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
                totalRows++
            }

            db.delete("rooms", null, null)
            rooms.forEach { r ->
                val distEncoded = r.distancesByUniversity.entries.joinToString(";") { "${it.key}=${it.value}" }
                val imagesEncoded = r.imagesBase64.joinToString("|||")
                val cv = ContentValues().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("seller_id", r.sellerId)
                    put("seller_name", r.sellerName)
                    put("seller_phone", r.sellerPhone)
                    put("seller_verified_landlord", if (r.sellerIsVerifiedLandlord) 1 else 0)
                    put("seller_verified_student", if (r.sellerIsVerifiedStudent) 1 else 0)
                    put("listing_type", r.listingType.name)
                    put("price_million", r.priceMillion)
                    put("distances_encoded", distEncoded)
                    put("with_landlord", if (r.withLandlord) 1 else 0)
                    put("max_occupants", r.maxOccupants)
                    put("area_m2", r.areaM2)
                    put("min_contract_months", r.minContractMonths)
                    put("available_rooms", r.availableRooms)
                    put("address", r.address)
                    put("description", r.description)
                    put("amenities_csv", r.amenities.joinToString(",") { it.name })
                    put("amenity_star_count", r.amenityStarCount)
                    put("electricity_cost", r.electricityCost)
                    put("water_cost", r.waterCost)
                    put("trash_cost", r.trashCost)
                    put("internet_cost", r.internetCost)
                    put("other_costs", r.otherCosts)
                    put("images_encoded", imagesEncoded)
                    put("visual_palette_index", r.visualPaletteIndex)
                    put("created_at_millis", r.createdAtMillis)
                }
                db.insertWithOnConflict("rooms", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
                totalRows++
            }

            bookings.forEach { b ->
                val cv = ContentValues().apply {
                    put("id", b.id)
                    put("room_id", b.roomId)
                    put("room_title", b.roomTitle)
                    put("buyer_id", b.buyerId)
                    put("buyer_name", b.buyerName)
                    put("buyer_phone", b.buyerPhone)
                    put("seller_id", b.sellerId)
                    put("seller_name", b.sellerName)
                    put("created_at_millis", b.createdAtMillis)
                    put("expires_at_millis", b.expiresAtMillis)
                    put("status", b.status.name)
                }
                db.insertWithOnConflict("bookings", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
                totalRows++
            }

            reviews.forEach { rev ->
                val cv = ContentValues().apply {
                    put("id", rev.id)
                    put("seller_id", rev.sellerId)
                    put("room_id", rev.roomId)
                    put("reviewer_id", rev.reviewerId)
                    put("reviewer_name", rev.reviewerName)
                    put("is_anonymous", if (rev.isAnonymous) 1 else 0)
                    put("rating", rev.rating)
                    put("comment", rev.comment)
                    put("room_title", rev.roomTitle)
                    put("created_at_millis", rev.createdAtMillis)
                }
                db.insertWithOnConflict("reviews", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
                totalRows++
            }

            messages.forEach { msg ->
                val cv = ContentValues().apply {
                    put("id", msg.id)
                    put("room_id", msg.roomId)
                    put("room_title", msg.roomTitle)
                    put("sender_id", msg.senderId)
                    put("sender_name", msg.senderName)
                    put("receiver_id", msg.receiverId)
                    put("receiver_name", msg.receiverName)
                    put("content", msg.content)
                    put("timestamp_millis", msg.timestampMillis)
                    put("send_status", msg.sendStatus)
                }
                db.insertWithOnConflict("messages", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
                totalRows++
            }

            reports.forEach { rep ->
                val cv = ContentValues().apply {
                    put("id", rep.id)
                    put("room_id", rep.roomId)
                    put("room_title", rep.roomTitle)
                    put("seller_id", rep.sellerId)
                    put("reporter_id", rep.reporterId)
                    put("reporter_name", rep.reporterName)
                    put("reason", rep.reason)
                    put("description", rep.description)
                    put("evidence_image_base64", rep.evidenceImageBase64)
                    put("status", rep.status)
                    put("created_at_millis", rep.createdAtMillis)
                }
                db.insertWithOnConflict("reports", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
                totalRows++
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return totalRows
    }

    fun getSqlTableSummary(): String {
        val db = readableDatabase
        fun count(table: String): Int {
            val c = db.rawQuery("SELECT COUNT(*) FROM $table", null)
            val res = if (c.moveToFirst()) c.getInt(0) else 0
            c.close()
            return res
        }
        return "SQLite (timtro_sql.db): users=${count("users")}, rooms=${count("rooms")}, bookings=${count("bookings")}, reviews=${count("reviews")}"
    }
}

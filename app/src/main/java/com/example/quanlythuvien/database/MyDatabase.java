package com.example.quanlythuvien.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

/**
 * SQLiteOpenHelper for ThuVienNhom7, following the MyDatabase pattern from SQLiteDemo.
 */
public class MyDatabase extends SQLiteOpenHelper {

    public static final String DB_NAME = "ThuVienNhom7.db";
    public static final int DB_VERSION = 1;

    // Table names
    public static final String TABLE_NGUOI_DUNG = "NguoiDung";
    public static final String TABLE_THE_LOAI = "TheLoai";
    public static final String TABLE_SACH = "Sach";
    public static final String TABLE_PHIEU_MUON = "PhieuMuon";
    public static final String TABLE_CHI_TIET_PHIEU_MUON = "ChiTietPhieuMuon";
    public static final String TABLE_PHIEU_TRA = "PhieuTra";

    // NguoiDung columns
    public static final String COL_MA_NGUOI_DUNG = "maNguoiDung";
    public static final String COL_HO_TEN = "hoTen";
    public static final String COL_EMAIL = "email";
    public static final String COL_MAT_KHAU = "matKhau";
    public static final String COL_SO_DIEN_THOAI = "soDienThoai";
    public static final String COL_VAI_TRO = "vaiTro";
    public static final String COL_TRANG_THAI = "trangThai";

    // TheLoai columns
    public static final String COL_MA_THE_LOAI = "maTheLoai";
    public static final String COL_TEN_THE_LOAI = "tenTheLoai";
    public static final String COL_MO_TA = "moTa";

    // Sach columns
    public static final String COL_MA_SACH = "maSach";
    public static final String COL_MA_CODE = "maCode";
    public static final String COL_TEN_SACH = "tenSach";
    public static final String COL_TAC_GIA = "tacGia";
    public static final String COL_NHA_XUAT_BAN = "nhaXuatBan";
    public static final String COL_NAM_XUAT_BAN = "namXuatBan";
    public static final String COL_TONG_SO_LUONG = "tongSoLuong";
    public static final String COL_SO_LUONG_CON = "soLuongCon";
    public static final String COL_ANH_BIA = "anhBia";
    public static final String COL_NOI_BAT = "noiBat";

    // PhieuMuon columns
    public static final String COL_MA_PHIEU_MUON = "maPhieuMuon";
    public static final String COL_NGAY_MUON = "ngayMuon";
    public static final String COL_HAN_TRA = "hanTra";
    public static final String COL_GHI_CHU = "ghiChu";

    // ChiTietPhieuMuon columns
    public static final String COL_MA_CHI_TIET = "maChiTiet";
    public static final String COL_SO_LUONG = "soLuong";

    // PhieuTra columns
    public static final String COL_MA_PHIEU_TRA = "maPhieuTra";
    public static final String COL_NGAY_TRA = "ngayTra";

    public MyDatabase(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    public MyDatabase(@Nullable Context context, @Nullable String name,
                      @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    // Create, insert, update, delete via raw SQL
    public void ExecuteSQL(String sql) {
        SQLiteDatabase sqLiteDatabase = getWritableDatabase();
        sqLiteDatabase.execSQL(sql);
    }

    // Read data
    public Cursor SelectData(String sql, String... selectionArgs) {
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();
        return sqLiteDatabase.rawQuery(sql, selectionArgs.length == 0 ? null : selectionArgs);
    }

    public long Insert(String table, String nullColumnHack, ContentValues values) {
        SQLiteDatabase sqLiteDatabase = getWritableDatabase();
        return sqLiteDatabase.insert(table, nullColumnHack, values);
    }

    public int Update(String table, ContentValues values, String whereClause, String[] whereArgs) {
        SQLiteDatabase sqLiteDatabase = getWritableDatabase();
        return sqLiteDatabase.update(table, values, whereClause, whereArgs);
    }

    public int Delete(String table, String whereClause, String[] whereArgs) {
        SQLiteDatabase sqLiteDatabase = getWritableDatabase();
        return sqLiteDatabase.delete(table, whereClause, whereArgs);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // SQLite disables foreign key enforcement by default on each connection.
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NGUOI_DUNG + " ("
                + COL_MA_NGUOI_DUNG + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_HO_TEN + " TEXT NOT NULL, "
                + COL_EMAIL + " TEXT UNIQUE NOT NULL, "
                + COL_MAT_KHAU + " TEXT NOT NULL, "
                + COL_SO_DIEN_THOAI + " TEXT, "
                + COL_VAI_TRO + " TEXT NOT NULL DEFAULT 'DOC_GIA' "
                + "CHECK (" + COL_VAI_TRO + " IN ('ADMIN', 'DOC_GIA')), "
                + COL_TRANG_THAI + " INTEGER NOT NULL DEFAULT 1 "
                + "CHECK (" + COL_TRANG_THAI + " IN (0, 1))"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_THE_LOAI + " ("
                + COL_MA_THE_LOAI + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TEN_THE_LOAI + " TEXT UNIQUE NOT NULL, "
                + COL_MO_TA + " TEXT"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SACH + " ("
                + COL_MA_SACH + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MA_CODE + " TEXT UNIQUE NOT NULL, "
                + COL_TEN_SACH + " TEXT NOT NULL, "
                + COL_TAC_GIA + " TEXT NOT NULL, "
                + COL_NHA_XUAT_BAN + " TEXT, "
                + COL_NAM_XUAT_BAN + " INTEGER, "
                + COL_MA_THE_LOAI + " INTEGER, "
                + COL_TONG_SO_LUONG + " INTEGER NOT NULL DEFAULT 0 CHECK (" + COL_TONG_SO_LUONG + " >= 0), "
                + COL_SO_LUONG_CON + " INTEGER NOT NULL DEFAULT 0 "
                + "CHECK (" + COL_SO_LUONG_CON + " >= 0 AND " + COL_SO_LUONG_CON + " <= " + COL_TONG_SO_LUONG + "), "
                + COL_ANH_BIA + " TEXT, "
                + COL_MO_TA + " TEXT, "
                + COL_NOI_BAT + " INTEGER NOT NULL DEFAULT 0 CHECK (" + COL_NOI_BAT + " IN (0, 1)), "
                + "FOREIGN KEY (" + COL_MA_THE_LOAI + ") REFERENCES " + TABLE_THE_LOAI + "(" + COL_MA_THE_LOAI + ") "
                + "ON DELETE RESTRICT ON UPDATE CASCADE"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PHIEU_MUON + " ("
                + COL_MA_PHIEU_MUON + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MA_NGUOI_DUNG + " INTEGER NOT NULL, "
                + COL_NGAY_MUON + " TEXT NOT NULL, "
                + COL_HAN_TRA + " TEXT NOT NULL, "
                + COL_TRANG_THAI + " TEXT NOT NULL DEFAULT 'CHO_DUYET' "
                + "CHECK (" + COL_TRANG_THAI + " IN ('CHO_DUYET', 'DANG_MUON', 'DA_TRA', 'QUA_HAN', 'TU_CHOI')), "
                + COL_GHI_CHU + " TEXT, "
                + "CHECK (" + COL_HAN_TRA + " >= " + COL_NGAY_MUON + "), "
                + "FOREIGN KEY (" + COL_MA_NGUOI_DUNG + ") REFERENCES " + TABLE_NGUOI_DUNG + "(" + COL_MA_NGUOI_DUNG + ") "
                + "ON DELETE NO ACTION ON UPDATE CASCADE"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CHI_TIET_PHIEU_MUON + " ("
                + COL_MA_CHI_TIET + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MA_PHIEU_MUON + " INTEGER NOT NULL, "
                + COL_MA_SACH + " INTEGER NOT NULL, "
                + COL_SO_LUONG + " INTEGER NOT NULL CHECK (" + COL_SO_LUONG + " > 0), "
                + "UNIQUE (" + COL_MA_PHIEU_MUON + ", " + COL_MA_SACH + "), "
                + "FOREIGN KEY (" + COL_MA_PHIEU_MUON + ") REFERENCES " + TABLE_PHIEU_MUON + "(" + COL_MA_PHIEU_MUON + ") "
                + "ON DELETE CASCADE ON UPDATE CASCADE, "
                + "FOREIGN KEY (" + COL_MA_SACH + ") REFERENCES " + TABLE_SACH + "(" + COL_MA_SACH + ") "
                + "ON DELETE NO ACTION ON UPDATE CASCADE"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PHIEU_TRA + " ("
                + COL_MA_PHIEU_TRA + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MA_PHIEU_MUON + " INTEGER NOT NULL UNIQUE, "
                + COL_NGAY_TRA + " TEXT NOT NULL, "
                + COL_TRANG_THAI + " TEXT NOT NULL "
                + "CHECK (" + COL_TRANG_THAI + " IN ('DUNG_HAN', 'QUA_HAN')), "
                + COL_GHI_CHU + " TEXT, "
                + "FOREIGN KEY (" + COL_MA_PHIEU_MUON + ") REFERENCES " + TABLE_PHIEU_MUON + "(" + COL_MA_PHIEU_MUON + ") "
                + "ON DELETE NO ACTION ON UPDATE CASCADE"
                + ")");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PHIEU_TRA);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CHI_TIET_PHIEU_MUON);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PHIEU_MUON);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SACH);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_THE_LOAI);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NGUOI_DUNG);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        // 3 NguoiDung: 1 Admin + 2 Doc gia
        db.execSQL("INSERT INTO NguoiDung (hoTen, email, matKhau, soDienThoai, vaiTro, trangThai) VALUES "
                + "('Quản trị viên UTT', 'admin@utt.edu.vn', '123456', '02438544264', 'ADMIN', 1), "
                + "('Nguyễn Văn Long Thái', 'docgia@utt.edu.vn', '123456', '0912345678', 'DOC_GIA', 1), "
                + "('Bùi Tiến Thành', 'docgia2@utt.edu.vn', '123456', '0987654321', 'DOC_GIA', 1)");

        // 5 TheLoai
        db.execSQL("INSERT INTO TheLoai (tenTheLoai, moTa) VALUES "
                + "('Công nghệ thông tin', 'Giáo trình lập trình, CSDL và hệ thống thông tin'), "
                + "('Kinh tế - Quản trị', 'Sách quản trị kinh doanh, tài chính và marketing'), "
                + "('Văn học', 'Tiểu thuyết, truyện ngắn và tác phẩm kinh điển'), "
                + "('Kỹ năng sống', 'Phát triển bản thân và kỹ năng làm việc nhóm'), "
                + "('Ngoại ngữ', 'Tài liệu luyện thi và giao tiếp tiếng Anh, Nhật')");

        // 12 Sach (4 noiBat = 1, 1 het kho soLuongCon = 0; ton kho khop voi PhieuMuon DANG_MUON & QUA_HAN)
        db.execSQL("INSERT INTO Sach (maCode, tenSach, tacGia, nhaXuatBan, namXuatBan, maTheLoai, tongSoLuong, soLuongCon, anhBia, moTa, noiBat) VALUES "
                + "('CNTT-001', 'Lập trình Android cơ bản', 'TS. Nguyễn Văn A', 'NXB Giáo dục', 2025, 1, 8, 7, 'img_book_01', 'Giáo trình Java thuần, XML Views và SQLiteOpenHelper.', 1), "
                + "('CNTT-002', 'Hệ quản trị CSDL SQLite', 'ThS. Trần Thị B', 'NXB Thông tin', 2024, 1, 6, 5, 'img_book_02', 'Thiết kế CSDL quan hệ chuẩn 3NF và Transaction.', 1), "
                + "('CNTT-003', 'Cấu trúc dữ liệu & Giải thuật', 'PGS. Lê Văn C', 'NXB Khoa học', 2023, 1, 3, 0, 'img_book_03', 'Danh sách liên kết, cây, đồ thị và thuật toán sắp xếp.', 1), "
                + "('CNTT-004', 'Nhập môn Hệ thống thông tin', 'TS. Phạm Minh D', 'NXB ĐH QG', 2024, 1, 5, 5, 'img_book_04', 'Phân tích thiết kế hệ thống thông tin quản lý.', 0), "
                + "('KTQT-001', 'Quản trị dự án phần mềm', 'ThS. Hoàng Anh E', 'NXB Kinh tế', 2024, 2, 7, 7, 'img_book_05', 'Lập kế hoạch, ước lượng và quản lý rủi ro dự án.', 0), "
                + "('KTQT-002', 'Nguyên lý Marketing căn bản', 'Philip Kotler', 'NXB Lao động', 2022, 2, 6, 6, 'img_book_06', 'Chiến lược sản phẩm, giá và kênh phân phối.', 0), "
                + "('VH-001', 'Dế Mèn phiêu lưu ký', 'Tô Hoài', 'NXB Kim Đồng', 2021, 3, 10, 10, 'img_book_07', 'Tác phẩm văn học thiếu nhi kinh điển Việt Nam.', 0), "
                + "('VH-002', 'Nhà giả kim', 'Paulo Coelho', 'NXB Hội Nhà Văn', 2020, 3, 8, 8, 'img_book_08', 'Hành trình theo đuổi vận mệnh và ước mơ.', 1), "
                + "('KNS-001', 'Kỹ năng làm việc nhóm', 'John C. Maxwell', 'NXB Trẻ', 2023, 4, 9, 9, 'img_book_09', 'Phương pháp phối hợp hiệu quả trong nhóm.', 0), "
                + "('KNS-002', 'Đắc nhân tâm', 'Dale Carnegie', 'NXB Tổng hợp', 2022, 4, 12, 12, 'img_book_10', 'Nghệ thuật giao tiếp và ứng xử hàng ngày.', 0), "
                + "('NN-001', 'Tiếng Anh chuyên ngành CNTT', 'Oxford Press', 'NXB Từ điển', 2024, 5, 5, 5, 'img_book_11', 'Thuật ngữ và đọc hiểu tài liệu kỹ thuật.', 0), "
                + "('NN-002', 'Ngữ pháp Tiếng Anh thực hành', 'Raymond Murphy', 'Cambridge', 2023, 5, 7, 7, 'img_book_12', 'Hệ thống bài tập ngữ pháp từ cơ bản đến nâng cao.', 0)");

        // 5 PhieuMuon: 1 CHO_DUYET (2 dau sach), 1 DANG_MUON, 1 QUA_HAN, 1 DA_TRA, 1 TU_CHOI
        db.execSQL("INSERT INTO PhieuMuon (maNguoiDung, ngayMuon, hanTra, trangThai, ghiChu) VALUES "
                + "(2, '2026-12-20', '2026-12-27', 'CHO_DUYET', 'Đăng ký mượn ôn thi cuối kỳ'), "
                + "(2, '2026-12-18', '2026-12-28', 'DANG_MUON', 'Đã nhận sách tại quầy'), "
                + "(3, '2026-12-01', '2026-12-10', 'QUA_HAN', 'Quá hạn chưa trả'), "
                + "(2, '2026-12-05', '2026-12-12', 'DA_TRA', 'Đã hoàn thành trả đúng hạn'), "
                + "(3, '2026-12-19', '2026-12-26', 'TU_CHOI', 'Sách tạm thời đang bảo trì')");

        // ChiTietPhieuMuon (Phieu 1 co 2 dau sach; Phieu 2 -> Sach 1 (1), Phieu 3 -> Sach 2 (1) khop soLuongCon)
        db.execSQL("INSERT INTO ChiTietPhieuMuon (maPhieuMuon, maSach, soLuong) VALUES "
                + "(1, 4, 1), "
                + "(1, 5, 1), "
                + "(2, 1, 1), "
                + "(3, 2, 1), "
                + "(4, 6, 1), "
                + "(5, 7, 1)");

        // 1 PhieuTra cho PhieuMuon #4 (DA_TRA)
        db.execSQL("INSERT INTO PhieuTra (maPhieuMuon, ngayTra, trangThai, ghiChu) VALUES "
                + "(4, '2026-12-11', 'DUNG_HAN', 'Sách nguyên vẹn')");
    }
}

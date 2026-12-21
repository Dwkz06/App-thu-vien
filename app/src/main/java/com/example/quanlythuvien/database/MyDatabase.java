package com.example.quanlythuvien.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

/**
 * SQLiteOpenHelper for QuanLyThuVien, following the MyDatabase pattern from SQLiteDemo.
 */
public class MyDatabase extends SQLiteOpenHelper {

    public static final String DB_NAME = "QuanLyThuVien.sqlite";
    public static final int DB_VERSION = 1;

    // Table names
    public static final String TABLE_NGUOI_DUNG = "NguoiDung";
    public static final String TABLE_THE_LOAI = "TheLoai";
    public static final String TABLE_SACH = "Sach";
    public static final String TABLE_PHIEU_MUON = "PhieuMuon";
    public static final String TABLE_CHI_TIET_PHIEU_MUON = "ChiTietPhieuMuon";
    public static final String TABLE_PHIEU_TRA = "PhieuTra";

    // NguoiDung columns
    public static final String COL_MA_NGUOI_DUNG = "MaNguoiDung";
    public static final String COL_HO_TEN = "HoTen";
    public static final String COL_EMAIL = "Email";
    public static final String COL_MAT_KHAU = "MatKhau";
    public static final String COL_SO_DIEN_THOAI = "SoDienThoai";
    public static final String COL_VAI_TRO = "VaiTro";
    public static final String COL_TRANG_THAI = "TrangThai";
    public static final String COL_NGAY_TAO = "NgayTao";

    // TheLoai columns
    public static final String COL_MA_THE_LOAI = "MaTheLoai";
    public static final String COL_TEN_THE_LOAI = "TenTheLoai";
    public static final String COL_MO_TA = "MoTa";

    // Sach columns
    public static final String COL_MA_SACH = "MaSach";
    public static final String COL_TEN_SACH = "TenSach";
    public static final String COL_TAC_GIA = "TacGia";
    public static final String COL_NHA_XUAT_BAN = "NhaXuatBan";
    public static final String COL_NAM_XUAT_BAN = "NamXuatBan";
    public static final String COL_HINH_ANH = "HinhAnh";
    public static final String COL_SO_LUONG = "SoLuong";
    public static final String COL_SO_LUONG_CON = "SoLuongCon";

    // PhieuMuon columns
    public static final String COL_MA_PHIEU_MUON = "MaPhieuMuon";
    public static final String COL_NGAY_YEU_CAU = "NgayYeuCau";
    public static final String COL_NGAY_MUON = "NgayMuon";
    public static final String COL_HAN_TRA = "HanTra";
    public static final String COL_GHI_CHU = "GhiChu";

    // ChiTietPhieuMuon columns
    public static final String COL_MA_CHI_TIET = "MaChiTiet";
    public static final String COL_SO_LUONG_MUON = "SoLuongMuon";

    // PhieuTra columns
    public static final String COL_MA_PHIEU_TRA = "MaPhieuTra";
    public static final String COL_NGAY_TRA = "NgayTra";
    public static final String COL_TINH_TRANG_SACH = "TinhTrangSach";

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
                + COL_EMAIL + " TEXT NOT NULL UNIQUE, "
                + COL_MAT_KHAU + " TEXT NOT NULL, "
                + COL_SO_DIEN_THOAI + " TEXT, "
                + COL_VAI_TRO + " TEXT NOT NULL DEFAULT 'DOCGIA' "
                + "CHECK (" + COL_VAI_TRO + " IN ('ADMIN', 'DOCGIA')), "
                + COL_TRANG_THAI + " INTEGER NOT NULL DEFAULT 1 "
                + "CHECK (" + COL_TRANG_THAI + " IN (0, 1)), "
                + COL_NGAY_TAO + " TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_THE_LOAI + " ("
                + COL_MA_THE_LOAI + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TEN_THE_LOAI + " TEXT NOT NULL UNIQUE, "
                + COL_MO_TA + " TEXT"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SACH + " ("
                + COL_MA_SACH + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TEN_SACH + " TEXT NOT NULL, "
                + COL_TAC_GIA + " TEXT NOT NULL, "
                + COL_MA_THE_LOAI + " INTEGER, "
                + COL_NHA_XUAT_BAN + " TEXT, "
                + COL_NAM_XUAT_BAN + " INTEGER "
                + "CHECK (" + COL_NAM_XUAT_BAN + " IS NULL OR (" + COL_NAM_XUAT_BAN + " BETWEEN 1000 AND 9999)), "
                + COL_MO_TA + " TEXT, "
                + COL_HINH_ANH + " TEXT, "
                + COL_SO_LUONG + " INTEGER NOT NULL DEFAULT 0 CHECK (" + COL_SO_LUONG + " >= 0), "
                + COL_SO_LUONG_CON + " INTEGER NOT NULL DEFAULT 0 "
                + "CHECK (" + COL_SO_LUONG_CON + " >= 0 AND " + COL_SO_LUONG_CON + " <= " + COL_SO_LUONG + "), "
                + COL_NGAY_TAO + " TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), "
                + "FOREIGN KEY (" + COL_MA_THE_LOAI + ") REFERENCES " + TABLE_THE_LOAI + "(" + COL_MA_THE_LOAI + ") "
                + "ON DELETE SET NULL ON UPDATE CASCADE"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PHIEU_MUON + " ("
                + COL_MA_PHIEU_MUON + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MA_NGUOI_DUNG + " INTEGER NOT NULL, "
                + COL_NGAY_YEU_CAU + " TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), "
                + COL_NGAY_MUON + " TEXT, "
                + COL_HAN_TRA + " TEXT, "
                + COL_TRANG_THAI + " TEXT NOT NULL DEFAULT 'CHO_DUYET' "
                + "CHECK (" + COL_TRANG_THAI + " IN ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI', 'DANG_MUON', 'DA_HOAN_THANH', 'QUA_HAN')), "
                + COL_GHI_CHU + " TEXT, "
                + "CHECK (" + COL_NGAY_MUON + " IS NULL OR " + COL_HAN_TRA + " IS NULL OR " + COL_HAN_TRA + " >= " + COL_NGAY_MUON + "), "
                + "FOREIGN KEY (" + COL_MA_NGUOI_DUNG + ") REFERENCES " + TABLE_NGUOI_DUNG + "(" + COL_MA_NGUOI_DUNG + ") "
                + "ON DELETE NO ACTION ON UPDATE CASCADE"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CHI_TIET_PHIEU_MUON + " ("
                + COL_MA_CHI_TIET + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MA_PHIEU_MUON + " INTEGER NOT NULL, "
                + COL_MA_SACH + " INTEGER NOT NULL, "
                + COL_SO_LUONG_MUON + " INTEGER NOT NULL DEFAULT 1 CHECK (" + COL_SO_LUONG_MUON + " > 0), "
                + "UNIQUE (" + COL_MA_PHIEU_MUON + ", " + COL_MA_SACH + "), "
                + "FOREIGN KEY (" + COL_MA_PHIEU_MUON + ") REFERENCES " + TABLE_PHIEU_MUON + "(" + COL_MA_PHIEU_MUON + ") "
                + "ON DELETE CASCADE ON UPDATE CASCADE, "
                + "FOREIGN KEY (" + COL_MA_SACH + ") REFERENCES " + TABLE_SACH + "(" + COL_MA_SACH + ") "
                + "ON DELETE NO ACTION ON UPDATE CASCADE"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PHIEU_TRA + " ("
                + COL_MA_PHIEU_TRA + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MA_PHIEU_MUON + " INTEGER NOT NULL UNIQUE, "
                + COL_NGAY_TRA + " TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), "
                + COL_TINH_TRANG_SACH + " TEXT NOT NULL DEFAULT 'TOT' "
                + "CHECK (" + COL_TINH_TRANG_SACH + " IN ('TOT', 'HU_HONG', 'MAT')), "
                + COL_GHI_CHU + " TEXT, "
                + "FOREIGN KEY (" + COL_MA_PHIEU_MUON + ") REFERENCES " + TABLE_PHIEU_MUON + "(" + COL_MA_PHIEU_MUON + ") "
                + "ON DELETE NO ACTION ON UPDATE CASCADE"
                + ")");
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
}

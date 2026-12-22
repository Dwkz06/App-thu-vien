package com.example.quanlythuvien.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlythuvien.database.MyDatabase;
import com.example.quanlythuvien.model.PhieuTra;

public class PhieuTraDAO {

    private final MyDatabase db;

    public PhieuTraDAO(Context context) {
        this.db = new MyDatabase(context);
    }

    public PhieuTraDAO(MyDatabase db) {
        this.db = db;
    }

    public PhieuTra getByPhieuMuon(int maPhieuMuon) {
        String sql = "SELECT * FROM " + MyDatabase.TABLE_PHIEU_TRA
                + " WHERE " + MyDatabase.COL_MA_PHIEU_MUON + " = ?";
        try (Cursor c = db.SelectData(sql, String.valueOf(maPhieuMuon))) {
            if (!c.moveToFirst()) {
                return null;
            }
            return new PhieuTra(
                    c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_MA_PHIEU_TRA)),
                    c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_MA_PHIEU_MUON)),
                    c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_NGAY_TRA)),
                    c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_TRANG_THAI)),
                    c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_GHI_CHU))
            );
        }
    }

    // Tra tron phieu bang Transaction: chong tra trung, chen PhieuTra, doi DA_TRA va cong lai kho <= tongSoLuong.
    public boolean returnFullLoan(int maPhieuMuon, String ngayTraIso, String ghiChu) {
        SQLiteDatabase writable = db.getWritableDatabase();
        writable.beginTransaction();
        try {
            String hanTra;
            try (Cursor pm = writable.rawQuery(
                    "SELECT " + MyDatabase.COL_TRANG_THAI + ", " + MyDatabase.COL_HAN_TRA
                            + " FROM " + MyDatabase.TABLE_PHIEU_MUON
                            + " WHERE " + MyDatabase.COL_MA_PHIEU_MUON + " = ?",
                    new String[]{String.valueOf(maPhieuMuon)})) {
                if (!pm.moveToFirst()) {
                    return false;
                }
                String currentStatus = pm.getString(0);
                if (!"DANG_MUON".equals(currentStatus) && !"QUA_HAN".equals(currentStatus)) {
                    return false;
                }
                hanTra = pm.getString(1);
            }

            try (Cursor existing = writable.rawQuery(
                    "SELECT 1 FROM " + MyDatabase.TABLE_PHIEU_TRA
                            + " WHERE " + MyDatabase.COL_MA_PHIEU_MUON + " = ? LIMIT 1",
                    new String[]{String.valueOf(maPhieuMuon)})) {
                if (existing.moveToFirst()) {
                    return false;
                }
            }

            String trangThaiTra = (ngayTraIso.compareTo(hanTra) <= 0) ? "DUNG_HAN" : "QUA_HAN";
            ContentValues ptValues = new ContentValues();
            ptValues.put(MyDatabase.COL_MA_PHIEU_MUON, maPhieuMuon);
            ptValues.put(MyDatabase.COL_NGAY_TRA, ngayTraIso);
            ptValues.put(MyDatabase.COL_TRANG_THAI, trangThaiTra);
            ptValues.put(MyDatabase.COL_GHI_CHU, ghiChu);
            if (writable.insert(MyDatabase.TABLE_PHIEU_TRA, null, ptValues) <= 0) {
                return false;
            }

            ContentValues pmUpdate = new ContentValues();
            pmUpdate.put(MyDatabase.COL_TRANG_THAI, "DA_TRA");
            writable.update(MyDatabase.TABLE_PHIEU_MUON, pmUpdate,
                    MyDatabase.COL_MA_PHIEU_MUON + " = ?",
                    new String[]{String.valueOf(maPhieuMuon)});

            try (Cursor ct = writable.rawQuery(
                    "SELECT " + MyDatabase.COL_MA_SACH + ", " + MyDatabase.COL_SO_LUONG
                            + " FROM " + MyDatabase.TABLE_CHI_TIET_PHIEU_MUON
                            + " WHERE " + MyDatabase.COL_MA_PHIEU_MUON + " = ?",
                    new String[]{String.valueOf(maPhieuMuon)})) {
                while (ct.moveToNext()) {
                    int maSach = ct.getInt(0);
                    int soLuong = ct.getInt(1);
                    writable.execSQL(
                            "UPDATE " + MyDatabase.TABLE_SACH
                                    + " SET " + MyDatabase.COL_SO_LUONG_CON + " = MIN("
                                    + MyDatabase.COL_TONG_SO_LUONG + ", " + MyDatabase.COL_SO_LUONG_CON + " + ?)"
                                    + " WHERE " + MyDatabase.COL_MA_SACH + " = ?",
                            new Object[]{soLuong, maSach});
                }
            }

            writable.setTransactionSuccessful();
            return true;
        } finally {
            writable.endTransaction();
        }
    }
}

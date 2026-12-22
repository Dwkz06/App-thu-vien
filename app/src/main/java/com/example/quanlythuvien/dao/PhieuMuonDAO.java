package com.example.quanlythuvien.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlythuvien.database.MyDatabase;
import com.example.quanlythuvien.model.ChiTietPhieuMuon;
import com.example.quanlythuvien.model.PhieuMuon;

import java.util.ArrayList;
import java.util.List;

public class PhieuMuonDAO {

    private final MyDatabase db;

    public PhieuMuonDAO(Context context) {
        this.db = new MyDatabase(context);
    }

    public PhieuMuonDAO(MyDatabase db) {
        this.db = db;
    }

    public List<PhieuMuon> getAll() {
        return getByTrangThai(null);
    }

    public List<PhieuMuon> getByTrangThai(String trangThai) {
        List<PhieuMuon> list = new ArrayList<>();
        String sql = "SELECT * FROM " + MyDatabase.TABLE_PHIEU_MUON;
        Cursor c;
        if (trangThai != null && !trangThai.trim().isEmpty()) {
            sql += " WHERE " + MyDatabase.COL_TRANG_THAI + " = ?";
            sql += " ORDER BY " + MyDatabase.COL_MA_PHIEU_MUON + " DESC";
            c = db.SelectData(sql, trangThai);
        } else {
            sql += " ORDER BY " + MyDatabase.COL_MA_PHIEU_MUON + " DESC";
            c = db.SelectData(sql);
        }
        try {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    public List<PhieuMuon> getByNguoiDung(int maNguoiDung) {
        List<PhieuMuon> list = new ArrayList<>();
        String sql = "SELECT * FROM " + MyDatabase.TABLE_PHIEU_MUON
                + " WHERE " + MyDatabase.COL_MA_NGUOI_DUNG + " = ?"
                + " ORDER BY " + MyDatabase.COL_MA_PHIEU_MUON + " DESC";
        try (Cursor c = db.SelectData(sql, String.valueOf(maNguoiDung))) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    // Tao phieu CHO_DUYET va chi tiet trong 1 transaction, chua tru ton kho.
    public long createLoanRequest(PhieuMuon phieu, List<ChiTietPhieuMuon> items) {
        if (items == null || items.isEmpty()) {
            return -1;
        }
        SQLiteDatabase writable = db.getWritableDatabase();
        writable.beginTransaction();
        try {
            ContentValues pmValues = new ContentValues();
            pmValues.put(MyDatabase.COL_MA_NGUOI_DUNG, phieu.getMaNguoiDung());
            pmValues.put(MyDatabase.COL_NGAY_MUON, phieu.getNgayMuon());
            pmValues.put(MyDatabase.COL_HAN_TRA, phieu.getHanTra());
            pmValues.put(MyDatabase.COL_TRANG_THAI, "CHO_DUYET");
            pmValues.put(MyDatabase.COL_GHI_CHU, phieu.getGhiChu());

            long maPhieu = writable.insert(MyDatabase.TABLE_PHIEU_MUON, null, pmValues);
            if (maPhieu <= 0) {
                return -1;
            }
            for (ChiTietPhieuMuon item : items) {
                ContentValues ctValues = new ContentValues();
                ctValues.put(MyDatabase.COL_MA_PHIEU_MUON, maPhieu);
                ctValues.put(MyDatabase.COL_MA_SACH, item.getMaSach());
                ctValues.put(MyDatabase.COL_SO_LUONG, item.getSoLuong());
                if (writable.insert(MyDatabase.TABLE_CHI_TIET_PHIEU_MUON, null, ctValues) <= 0) {
                    return -1;
                }
            }
            writable.setTransactionSuccessful();
            return maPhieu;
        } finally {
            writable.endTransaction();
        }
    }

    // Admin duyet phieu: kiem tra va tru soLuongCon bang Transaction, thieu kho thi rollback.
    public boolean approveLoan(int maPhieuMuon) {
        SQLiteDatabase writable = db.getWritableDatabase();
        writable.beginTransaction();
        try {
            try (Cursor pm = writable.rawQuery(
                    "SELECT " + MyDatabase.COL_TRANG_THAI + " FROM " + MyDatabase.TABLE_PHIEU_MUON
                            + " WHERE " + MyDatabase.COL_MA_PHIEU_MUON + " = ?",
                    new String[]{String.valueOf(maPhieuMuon)})) {
                if (!pm.moveToFirst() || !"CHO_DUYET".equals(pm.getString(0))) {
                    return false;
                }
            }

            try (Cursor ct = writable.rawQuery(
                    "SELECT ct." + MyDatabase.COL_MA_SACH + ", ct." + MyDatabase.COL_SO_LUONG
                            + ", s." + MyDatabase.COL_SO_LUONG_CON
                            + " FROM " + MyDatabase.TABLE_CHI_TIET_PHIEU_MUON + " ct"
                            + " INNER JOIN " + MyDatabase.TABLE_SACH + " s ON ct." + MyDatabase.COL_MA_SACH
                            + " = s." + MyDatabase.COL_MA_SACH
                            + " WHERE ct." + MyDatabase.COL_MA_PHIEU_MUON + " = ?",
                    new String[]{String.valueOf(maPhieuMuon)})) {
                if (!ct.moveToFirst()) {
                    return false;
                }
                do {
                    int maSach = ct.getInt(0);
                    int soLuongMuon = ct.getInt(1);
                    int soLuongCon = ct.getInt(2);
                    if (soLuongCon < soLuongMuon) {
                        return false;
                    }
                    writable.execSQL(
                            "UPDATE " + MyDatabase.TABLE_SACH
                                    + " SET " + MyDatabase.COL_SO_LUONG_CON + " = " + MyDatabase.COL_SO_LUONG_CON + " - ?"
                                    + " WHERE " + MyDatabase.COL_MA_SACH + " = ?",
                            new Object[]{soLuongMuon, maSach});
                } while (ct.moveToNext());
            }

            ContentValues updatePm = new ContentValues();
            updatePm.put(MyDatabase.COL_TRANG_THAI, "DANG_MUON");
            writable.update(MyDatabase.TABLE_PHIEU_MUON, updatePm,
                    MyDatabase.COL_MA_PHIEU_MUON + " = ?",
                    new String[]{String.valueOf(maPhieuMuon)});

            writable.setTransactionSuccessful();
            return true;
        } finally {
            writable.endTransaction();
        }
    }

    public int rejectLoan(int maPhieuMuon, String lyDo) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_TRANG_THAI, "TU_CHOI");
        values.put(MyDatabase.COL_GHI_CHU, lyDo);
        return db.Update(MyDatabase.TABLE_PHIEU_MUON, values,
                MyDatabase.COL_MA_PHIEU_MUON + " = ? AND " + MyDatabase.COL_TRANG_THAI + " = 'CHO_DUYET'",
                new String[]{String.valueOf(maPhieuMuon)});
    }

    public int markOverdue(String todayIso) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_TRANG_THAI, "QUA_HAN");
        return db.Update(MyDatabase.TABLE_PHIEU_MUON, values,
                MyDatabase.COL_TRANG_THAI + " = 'DANG_MUON' AND " + MyDatabase.COL_HAN_TRA + " < ?",
                new String[]{todayIso});
    }

    public List<String> getTopBorrowedBooks(int limit) {
        List<String> result = new ArrayList<>();
        String sql = "SELECT s." + MyDatabase.COL_TEN_SACH + ", SUM(ct." + MyDatabase.COL_SO_LUONG + ") AS total "
                + "FROM " + MyDatabase.TABLE_CHI_TIET_PHIEU_MUON + " ct "
                + "INNER JOIN " + MyDatabase.TABLE_SACH + " s ON ct." + MyDatabase.COL_MA_SACH + " = s." + MyDatabase.COL_MA_SACH + " "
                + "INNER JOIN " + MyDatabase.TABLE_PHIEU_MUON + " pm ON ct." + MyDatabase.COL_MA_PHIEU_MUON + " = pm." + MyDatabase.COL_MA_PHIEU_MUON + " "
                + "WHERE pm." + MyDatabase.COL_TRANG_THAI + " IN ('DANG_MUON', 'DA_TRA', 'QUA_HAN') "
                + "GROUP BY s." + MyDatabase.COL_MA_SACH + " "
                + "ORDER BY total DESC LIMIT ?";
        try (Cursor c = db.SelectData(sql, String.valueOf(limit))) {
            while (c.moveToNext()) {
                result.add(c.getString(0) + " (" + c.getInt(1) + " lượt)");
            }
        }
        return result;
    }

    private PhieuMuon fromCursor(Cursor c) {
        return new PhieuMuon(
                c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_MA_PHIEU_MUON)),
                c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_MA_NGUOI_DUNG)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_NGAY_MUON)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_HAN_TRA)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_TRANG_THAI)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_GHI_CHU))
        );
    }
}

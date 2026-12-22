package com.example.quanlythuvien.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.quanlythuvien.database.MyDatabase;
import com.example.quanlythuvien.model.NguoiDung;

import java.util.ArrayList;
import java.util.List;

public class NguoiDungDAO {

    private final MyDatabase db;

    public NguoiDungDAO(Context context) {
        this.db = new MyDatabase(context);
    }

    public NguoiDungDAO(MyDatabase db) {
        this.db = db;
    }

    public NguoiDung login(String email, String matKhau) {
        String sql = "SELECT * FROM " + MyDatabase.TABLE_NGUOI_DUNG
                + " WHERE " + MyDatabase.COL_EMAIL + " = ? AND " + MyDatabase.COL_MAT_KHAU + " = ?";
        try (Cursor c = db.SelectData(sql, email, matKhau)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    public boolean isEmailExists(String email) {
        String sql = "SELECT 1 FROM " + MyDatabase.TABLE_NGUOI_DUNG
                + " WHERE " + MyDatabase.COL_EMAIL + " = ? LIMIT 1";
        try (Cursor c = db.SelectData(sql, email)) {
            return c.moveToFirst();
        }
    }

    public long insert(NguoiDung user) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_HO_TEN, user.getHoTen());
        values.put(MyDatabase.COL_EMAIL, user.getEmail());
        values.put(MyDatabase.COL_MAT_KHAU, user.getMatKhau());
        values.put(MyDatabase.COL_SO_DIEN_THOAI, user.getSoDienThoai());
        values.put(MyDatabase.COL_VAI_TRO, user.getVaiTro() != null ? user.getVaiTro() : "DOC_GIA");
        values.put(MyDatabase.COL_TRANG_THAI, user.getTrangThai());
        return db.Insert(MyDatabase.TABLE_NGUOI_DUNG, null, values);
    }

    public List<NguoiDung> getAll() {
        return search(null);
    }

    public List<NguoiDung> search(String keyword) {
        List<NguoiDung> list = new ArrayList<>();
        String sql = "SELECT * FROM " + MyDatabase.TABLE_NGUOI_DUNG;
        Cursor c;
        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql += " WHERE " + MyDatabase.COL_HO_TEN + " LIKE ? OR "
                    + MyDatabase.COL_EMAIL + " LIKE ? OR "
                    + MyDatabase.COL_SO_DIEN_THOAI + " LIKE ?";
            c = db.SelectData(sql, pattern, pattern, pattern);
        } else {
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

    public int updatePassword(int maNguoiDung, String newPassword) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_MAT_KHAU, newPassword);
        return db.Update(MyDatabase.TABLE_NGUOI_DUNG, values,
                MyDatabase.COL_MA_NGUOI_DUNG + " = ?",
                new String[]{String.valueOf(maNguoiDung)});
    }

    public int updateTrangThai(int maNguoiDung, int trangThai) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_TRANG_THAI, trangThai);
        return db.Update(MyDatabase.TABLE_NGUOI_DUNG, values,
                MyDatabase.COL_MA_NGUOI_DUNG + " = ?",
                new String[]{String.valueOf(maNguoiDung)});
    }

    public boolean hasActiveLoans(int maNguoiDung) {
        String sql = "SELECT 1 FROM " + MyDatabase.TABLE_PHIEU_MUON
                + " WHERE " + MyDatabase.COL_MA_NGUOI_DUNG + " = ? AND "
                + MyDatabase.COL_TRANG_THAI + " IN ('CHO_DUYET', 'DANG_MUON', 'QUA_HAN') LIMIT 1";
        try (Cursor c = db.SelectData(sql, String.valueOf(maNguoiDung))) {
            return c.moveToFirst();
        }
    }

    public int delete(int maNguoiDung) {
        if (hasActiveLoans(maNguoiDung)) {
            return -1;
        }
        return db.Delete(MyDatabase.TABLE_NGUOI_DUNG,
                MyDatabase.COL_MA_NGUOI_DUNG + " = ?",
                new String[]{String.valueOf(maNguoiDung)});
    }

    private NguoiDung fromCursor(Cursor c) {
        return new NguoiDung(
                c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_MA_NGUOI_DUNG)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_HO_TEN)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_EMAIL)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_MAT_KHAU)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_SO_DIEN_THOAI)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_VAI_TRO)),
                c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_TRANG_THAI))
        );
    }
}

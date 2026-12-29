package com.example.quanlythuvien.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.quanlythuvien.database.MyDatabase;

import java.util.ArrayList;
import java.util.List;

public class ChiTietPhieuMuonDAO {
    private final MyDatabase dbHelper;

    public ChiTietPhieuMuonDAO(Context context) {
        this.dbHelper = new MyDatabase(context);
    }

    public long insertChiTiet(int maPhieuMuon, int maSach, int soLuong) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_MA_PHIEU_MUON, maPhieuMuon);
        values.put(MyDatabase.COL_MA_SACH, maSach);
        values.put(MyDatabase.COL_SO_LUONG, soLuong);
        return dbHelper.Insert(MyDatabase.TABLE_CHI_TIET_PHIEU_MUON, null, values);
    }

    public List<String> getDanhSachHienThi(int maPhieuMuon, boolean hienThiTonKho) {
        List<String> lines = new ArrayList<>();
        Cursor cursor = null;
        try {
            String sql = "SELECT s." + MyDatabase.COL_TEN_SACH + ", "
                    + "ct." + MyDatabase.COL_SO_LUONG + ", "
                    + "s." + MyDatabase.COL_SO_LUONG_CON + " "
                    + "FROM " + MyDatabase.TABLE_CHI_TIET_PHIEU_MUON + " ct "
                    + "INNER JOIN " + MyDatabase.TABLE_SACH + " s "
                    + "ON ct." + MyDatabase.COL_MA_SACH + " = s." + MyDatabase.COL_MA_SACH + " "
                    + "WHERE ct." + MyDatabase.COL_MA_PHIEU_MUON + " = ?";

            cursor = dbHelper.SelectData(sql, String.valueOf(maPhieuMuon));
            int stt = 1;
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String tenSach = cursor.getString(0);
                    int soLuongMuon = cursor.getInt(1);
                    int soLuongCon = cursor.getInt(2);
                    if (hienThiTonKho) {
                        lines.add(stt + ". " + tenSach + " (x" + soLuongMuon + ") — Kho: " + soLuongCon);
                    } else {
                        lines.add(stt + ". " + tenSach + " (x" + soLuongMuon + ")");
                    }
                    stt++;
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return lines;
    }

    public int deleteByMaPhieuMuon(int maPhieuMuon) {
        return dbHelper.Delete(
                MyDatabase.TABLE_CHI_TIET_PHIEU_MUON,
                MyDatabase.COL_MA_PHIEU_MUON + " = ?",
                new String[]{String.valueOf(maPhieuMuon)}
        );
    }
}
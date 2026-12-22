package com.example.quanlythuvien.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.quanlythuvien.database.MyDatabase;
import com.example.quanlythuvien.model.ChiTietPhieuMuon;

import java.util.ArrayList;
import java.util.List;

public class ChiTietPhieuMuonDAO {

    private final MyDatabase db;

    public ChiTietPhieuMuonDAO(Context context) {
        this.db = new MyDatabase(context);
    }

    public ChiTietPhieuMuonDAO(MyDatabase db) {
        this.db = db;
    }

    public List<ChiTietPhieuMuon> getByPhieuMuon(int maPhieuMuon) {
        List<ChiTietPhieuMuon> list = new ArrayList<>();
        String sql = "SELECT * FROM " + MyDatabase.TABLE_CHI_TIET_PHIEU_MUON
                + " WHERE " + MyDatabase.COL_MA_PHIEU_MUON + " = ?";
        try (Cursor c = db.SelectData(sql, String.valueOf(maPhieuMuon))) {
            while (c.moveToNext()) {
                list.add(new ChiTietPhieuMuon(
                        c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_MA_CHI_TIET)),
                        c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_MA_PHIEU_MUON)),
                        c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_MA_SACH)),
                        c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_SO_LUONG))
                ));
            }
        }
        return list;
    }

    public long insert(ChiTietPhieuMuon item) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_MA_PHIEU_MUON, item.getMaPhieuMuon());
        values.put(MyDatabase.COL_MA_SACH, item.getMaSach());
        values.put(MyDatabase.COL_SO_LUONG, item.getSoLuong());
        return db.Insert(MyDatabase.TABLE_CHI_TIET_PHIEU_MUON, null, values);
    }
}

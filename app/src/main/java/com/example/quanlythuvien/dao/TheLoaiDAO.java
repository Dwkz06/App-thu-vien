package com.example.quanlythuvien.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.quanlythuvien.database.MyDatabase;
import com.example.quanlythuvien.model.TheLoai;

import java.util.ArrayList;
import java.util.List;

public class TheLoaiDAO {

    private final MyDatabase db;

    public TheLoaiDAO(Context context) {
        this.db = new MyDatabase(context);
    }

    public TheLoaiDAO(MyDatabase db) {
        this.db = db;
    }

    public List<TheLoai> getAll() {
        List<TheLoai> list = new ArrayList<>();
        try (Cursor c = db.SelectData("SELECT * FROM " + MyDatabase.TABLE_THE_LOAI
                + " ORDER BY " + MyDatabase.COL_MA_THE_LOAI + " ASC")) {
            while (c.moveToNext()) {
                list.add(new TheLoai(
                        c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_MA_THE_LOAI)),
                        c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_TEN_THE_LOAI)),
                        c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_MO_TA))
                ));
            }
        }
        return list;
    }

    public long insert(TheLoai theLoai) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_TEN_THE_LOAI, theLoai.getTenTheLoai());
        values.put(MyDatabase.COL_MO_TA, theLoai.getMoTa());
        return db.Insert(MyDatabase.TABLE_THE_LOAI, null, values);
    }

    public int update(TheLoai theLoai) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_TEN_THE_LOAI, theLoai.getTenTheLoai());
        values.put(MyDatabase.COL_MO_TA, theLoai.getMoTa());
        return db.Update(MyDatabase.TABLE_THE_LOAI, values,
                MyDatabase.COL_MA_THE_LOAI + " = ?",
                new String[]{String.valueOf(theLoai.getMaTheLoai())});
    }

    public boolean hasBooks(int maTheLoai) {
        String sql = "SELECT 1 FROM " + MyDatabase.TABLE_SACH
                + " WHERE " + MyDatabase.COL_MA_THE_LOAI + " = ? LIMIT 1";
        try (Cursor c = db.SelectData(sql, String.valueOf(maTheLoai))) {
            return c.moveToFirst();
        }
    }

    public int delete(int maTheLoai) {
        if (hasBooks(maTheLoai)) {
            return -1;
        }
        return db.Delete(MyDatabase.TABLE_THE_LOAI,
                MyDatabase.COL_MA_THE_LOAI + " = ?",
                new String[]{String.valueOf(maTheLoai)});
    }
}

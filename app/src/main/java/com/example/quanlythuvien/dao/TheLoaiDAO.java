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

    // So sanh bang Java vi SQLite chi bo qua hoa/thuong voi chu cai ASCII, khong dung cho tieng Viet.
    public boolean isTenTheLoaiExists(String tenTheLoai, int excludeMaTheLoai) {
        for (TheLoai theLoai : getAll()) {
            if (theLoai.getMaTheLoai() != excludeMaTheLoai
                    && theLoai.getTenTheLoai().equalsIgnoreCase(tenTheLoai)) {
                return true;
            }
        }
        return false;
    }

    // Tra ve -1 neu trung ten the loai.
    public long insert(TheLoai theLoai) {
        if (isTenTheLoaiExists(theLoai.getTenTheLoai(), 0)) {
            return -1;
        }
        return db.Insert(MyDatabase.TABLE_THE_LOAI, null, toContentValues(theLoai));
    }

    // Tra ve -1 neu trung ten voi the loai khac.
    public int update(TheLoai theLoai) {
        if (isTenTheLoaiExists(theLoai.getTenTheLoai(), theLoai.getMaTheLoai())) {
            return -1;
        }
        return db.Update(MyDatabase.TABLE_THE_LOAI, toContentValues(theLoai),
                MyDatabase.COL_MA_THE_LOAI + " = ?",
                new String[]{String.valueOf(theLoai.getMaTheLoai())});
    }

    public int countBooks(int maTheLoai) {
        String sql = "SELECT COUNT(*) FROM " + MyDatabase.TABLE_SACH
                + " WHERE " + MyDatabase.COL_MA_THE_LOAI + " = ?";
        try (Cursor c = db.SelectData(sql, String.valueOf(maTheLoai))) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public boolean hasBooks(int maTheLoai) {
        return countBooks(maTheLoai) > 0;
    }

    // Tra ve -1 neu the loai con sach (khoa ngoai Sach.maTheLoai ON DELETE RESTRICT).
    public int delete(int maTheLoai) {
        if (hasBooks(maTheLoai)) {
            return -1;
        }
        return db.Delete(MyDatabase.TABLE_THE_LOAI,
                MyDatabase.COL_MA_THE_LOAI + " = ?",
                new String[]{String.valueOf(maTheLoai)});
    }

    private ContentValues toContentValues(TheLoai theLoai) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_TEN_THE_LOAI, theLoai.getTenTheLoai());
        values.put(MyDatabase.COL_MO_TA, theLoai.getMoTa());
        return values;
    }
}

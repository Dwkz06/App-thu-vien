package com.example.quanlythuvien.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.quanlythuvien.database.MyDatabase;
import com.example.quanlythuvien.model.Sach;

import java.util.ArrayList;
import java.util.List;

public class SachDAO {

    private final MyDatabase db;

    public SachDAO(Context context) {
        this.db = new MyDatabase(context);
    }

    public SachDAO(MyDatabase db) {
        this.db = db;
    }

    public List<Sach> getAll() {
        return filter(null, null);
    }

    public Sach getById(int maSach) {
        String sql = "SELECT * FROM " + MyDatabase.TABLE_SACH
                + " WHERE " + MyDatabase.COL_MA_SACH + " = ?";
        try (Cursor c = db.SelectData(sql, String.valueOf(maSach))) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    public List<Sach> getFeatured() {
        List<Sach> list = new ArrayList<>();
        String sql = "SELECT * FROM " + MyDatabase.TABLE_SACH
                + " WHERE " + MyDatabase.COL_NOI_BAT + " = 1 ORDER BY " + MyDatabase.COL_MA_SACH + " DESC";
        try (Cursor c = db.SelectData(sql)) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    public List<Sach> filter(String keyword, Integer maTheLoai) {
        List<Sach> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM " + MyDatabase.TABLE_SACH + " WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append(" AND (").append(MyDatabase.COL_TEN_SACH).append(" LIKE ? OR ")
                    .append(MyDatabase.COL_TAC_GIA).append(" LIKE ? OR ")
                    .append(MyDatabase.COL_MA_CODE).append(" LIKE ?)");
            args.add(pattern);
            args.add(pattern);
            args.add(pattern);
        }
        if (maTheLoai != null && maTheLoai > 0) {
            sql.append(" AND ").append(MyDatabase.COL_MA_THE_LOAI).append(" = ?");
            args.add(String.valueOf(maTheLoai));
        }
        sql.append(" ORDER BY ").append(MyDatabase.COL_MA_SACH).append(" DESC");

        try (Cursor c = db.SelectData(sql.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    public boolean isMaCodeExists(String maCode, int excludeMaSach) {
        String sql = "SELECT 1 FROM " + MyDatabase.TABLE_SACH
                + " WHERE " + MyDatabase.COL_MA_CODE + " = ? AND "
                + MyDatabase.COL_MA_SACH + " != ? LIMIT 1";
        try (Cursor c = db.SelectData(sql, maCode, String.valueOf(excludeMaSach))) {
            return c.moveToFirst();
        }
    }

    public long insert(Sach sach) {
        if (isMaCodeExists(sach.getMaCode(), 0)) {
            return -1;
        }
        return db.Insert(MyDatabase.TABLE_SACH, null, toContentValues(sach));
    }

    public int update(Sach sach) {
        if (isMaCodeExists(sach.getMaCode(), sach.getMaSach())) {
            return -1;
        }
        return db.Update(MyDatabase.TABLE_SACH, toContentValues(sach),
                MyDatabase.COL_MA_SACH + " = ?",
                new String[]{String.valueOf(sach.getMaSach())});
    }

    public boolean hasActiveLoans(int maSach) {
        String sql = "SELECT 1 FROM " + MyDatabase.TABLE_CHI_TIET_PHIEU_MUON + " ct "
                + "INNER JOIN " + MyDatabase.TABLE_PHIEU_MUON + " pm ON ct." + MyDatabase.COL_MA_PHIEU_MUON
                + " = pm." + MyDatabase.COL_MA_PHIEU_MUON
                + " WHERE ct." + MyDatabase.COL_MA_SACH + " = ? AND pm." + MyDatabase.COL_TRANG_THAI
                + " IN ('CHO_DUYET', 'DANG_MUON', 'QUA_HAN') LIMIT 1";
        try (Cursor c = db.SelectData(sql, String.valueOf(maSach))) {
            return c.moveToFirst();
        }
    }

    // Sach da tung nam trong bat ky phieu muon nao (ke ca DA_TRA, TU_CHOI) thi khoa ngoai
    // ChiTietPhieuMuon.maSach (ON DELETE NO ACTION) se chan xoa.
    public boolean hasLoanHistory(int maSach) {
        String sql = "SELECT 1 FROM " + MyDatabase.TABLE_CHI_TIET_PHIEU_MUON
                + " WHERE " + MyDatabase.COL_MA_SACH + " = ? LIMIT 1";
        try (Cursor c = db.SelectData(sql, String.valueOf(maSach))) {
            return c.moveToFirst();
        }
    }

    // Tra ve -1 neu sach con rang buoc voi phieu muon.
    public int delete(int maSach) {
        if (hasLoanHistory(maSach)) {
            return -1;
        }
        return db.Delete(MyDatabase.TABLE_SACH,
                MyDatabase.COL_MA_SACH + " = ?",
                new String[]{String.valueOf(maSach)});
    }

    private ContentValues toContentValues(Sach sach) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_MA_CODE, sach.getMaCode());
        values.put(MyDatabase.COL_TEN_SACH, sach.getTenSach());
        values.put(MyDatabase.COL_TAC_GIA, sach.getTacGia());
        values.put(MyDatabase.COL_NHA_XUAT_BAN, sach.getNhaXuatBan());
        if (sach.getNamXuatBan() != null) {
            values.put(MyDatabase.COL_NAM_XUAT_BAN, sach.getNamXuatBan());
        } else {
            values.putNull(MyDatabase.COL_NAM_XUAT_BAN);
        }
        if (sach.getMaTheLoai() != null) {
            values.put(MyDatabase.COL_MA_THE_LOAI, sach.getMaTheLoai());
        } else {
            values.putNull(MyDatabase.COL_MA_THE_LOAI);
        }
        values.put(MyDatabase.COL_TONG_SO_LUONG, sach.getTongSoLuong());
        values.put(MyDatabase.COL_SO_LUONG_CON, sach.getSoLuongCon());
        values.put(MyDatabase.COL_ANH_BIA, sach.getAnhBia());
        values.put(MyDatabase.COL_MO_TA, sach.getMoTa());
        values.put(MyDatabase.COL_NOI_BAT, sach.getNoiBat());
        return values;
    }

    private Sach fromCursor(Cursor c) {
        int idxTheLoai = c.getColumnIndexOrThrow(MyDatabase.COL_MA_THE_LOAI);
        int idxNam = c.getColumnIndexOrThrow(MyDatabase.COL_NAM_XUAT_BAN);
        return new Sach(
                c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_MA_SACH)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_MA_CODE)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_TEN_SACH)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_TAC_GIA)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_NHA_XUAT_BAN)),
                c.isNull(idxNam) ? null : c.getInt(idxNam),
                c.isNull(idxTheLoai) ? null : c.getInt(idxTheLoai),
                c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_TONG_SO_LUONG)),
                c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_SO_LUONG_CON)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_ANH_BIA)),
                c.getString(c.getColumnIndexOrThrow(MyDatabase.COL_MO_TA)),
                c.getInt(c.getColumnIndexOrThrow(MyDatabase.COL_NOI_BAT))
        );
    }
}

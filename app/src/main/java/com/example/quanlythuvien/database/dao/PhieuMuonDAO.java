package com.example.quanlythuvien.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlythuvien.database.MyDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PhieuMuonDAO {
    private final MyDatabase dbHelper;

    public PhieuMuonDAO(Context context) {
        this.dbHelper = new MyDatabase(context);
    }

    // Dữ liệu hiển thị 1 phiếu mượn
    public static class PhieuMuonRow {
        public int maPhieuMuon;
        public int maNguoiDung;
        public String ngayYeuCau;
        public String ngayMuon;
        public String hanTra;
        public String trangThai;
        public String ghiChu;

        public PhieuMuonRow(int maPhieuMuon, int maNguoiDung, String ngayYeuCau,
                            String ngayMuon, String hanTra, String trangThai, String ghiChu) {
            this.maPhieuMuon = maPhieuMuon;
            this.maNguoiDung = maNguoiDung;
            this.ngayYeuCau = ngayYeuCau;
            this.ngayMuon = ngayMuon;
            this.hanTra = hanTra;
            this.trangThai = trangThai;
            this.ghiChu = ghiChu;
        }
    }

    // Dữ liệu hiển thị 1 đầu sách trong màn chọn mượn
    public static class SachChonRow {
        public int maSach;
        public String tenSach;
        public String tacGia;
        public String nhaXuatBan;
        public int soLuong;
        public int soLuongCon;

        public SachChonRow(int maSach, String tenSach, String tacGia,
                           String nhaXuatBan, int soLuong, int soLuongCon) {
            this.maSach = maSach;
            this.tenSach = tenSach;
            this.tacGia = tacGia;
            this.nhaXuatBan = nhaXuatBan;
            this.soLuong = soLuong;
            this.soLuongCon = soLuongCon;
        }
    }

    /**
     * TC08: Độc giả gửi yêu cầu mượn nhiều đầu sách.
     * - Kiểm tra tài khoản TrangThai = 1 và từng sách SoLuongCon >= SoLuongMuon.
     * - Chèn PhieuMuon (TrangThai = 'CHO_DUYET', NgayYeuCau = hôm nay, HanTra = hanTra, NgayMuon = null).
     * - Chèn các dòng ChiTietPhieuMuon.
     * - CHƯA trừ Sach.SoLuongCon.
     */
    public String taoYeuCauMuon(int maNguoiDung, String ngayYeuCau, String hanTra,
                                String ghiChu, Map<Integer, Integer> mapSachSoLuong) {
        if (mapSachSoLuong == null || mapSachSoLuong.isEmpty()) {
            return "Vui lòng chọn ít nhất 1 đầu sách để mượn.";
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursorUser = null;
        Cursor cursorSach = null;

        db.beginTransaction();
        try {
            // 1. Kiểm tra tài khoản độc giả đang hoạt động
            cursorUser = db.rawQuery(
                    "SELECT " + MyDatabase.COL_TRANG_THAI + " FROM " + MyDatabase.TABLE_NGUOI_DUNG
                            + " WHERE " + MyDatabase.COL_MA_NGUOI_DUNG + " = ?",
                    new String[]{String.valueOf(maNguoiDung)}
            );
            if (cursorUser == null || !cursorUser.moveToFirst()) {
                return "Không tìm thấy tài khoản độc giả.";
            }
            if (cursorUser.getInt(0) == 0) {
                return "Tài khoản của bạn đang bị khóa, không thể gửi yêu cầu mượn.";
            }

            // 2. Kiểm tra tồn kho từng sách (CHƯA trừ kho)
            for (Map.Entry<Integer, Integer> entry : mapSachSoLuong.entrySet()) {
                int maSach = entry.getKey();
                int slMuon = entry.getValue();
                if (slMuon <= 0) {
                    return "Số lượng mượn phải lớn hơn 0.";
                }

                cursorSach = db.rawQuery(
                        "SELECT " + MyDatabase.COL_TEN_SACH + ", " + MyDatabase.COL_SO_LUONG_CON
                                + " FROM " + MyDatabase.TABLE_SACH
                                + " WHERE " + MyDatabase.COL_MA_SACH + " = ?",
                        new String[]{String.valueOf(maSach)}
                );
                if (cursorSach == null || !cursorSach.moveToFirst()) {
                    return "Đầu sách không tồn tại.";
                }
                String tenSach = cursorSach.getString(0);
                int soLuongCon = cursorSach.getInt(1);
                cursorSach.close();
                cursorSach = null;

                if (soLuongCon <= 0 || soLuongCon < slMuon) {
                    return "Sách \"" + tenSach + "\" không đủ tồn kho (hiện còn " + soLuongCon + " quyển).";
                }
            }

            // 3. Chèn PhieuMuon (TrangThai = 'CHO_DUYET')
            ContentValues pmValues = new ContentValues();
            pmValues.put(MyDatabase.COL_MA_NGUOI_DUNG, maNguoiDung);
            pmValues.put(MyDatabase.COL_NGAY_YEU_CAU, ngayYeuCau);
            pmValues.putNull(MyDatabase.COL_NGAY_MUON);
            pmValues.put(MyDatabase.COL_HAN_TRA, hanTra);
            pmValues.put(MyDatabase.COL_TRANG_THAI, "CHO_DUYET");
            pmValues.put(MyDatabase.COL_GHI_CHU, ghiChu != null ? ghiChu : "");

            long maPhieuMoi = db.insert(MyDatabase.TABLE_PHIEU_MUON, null, pmValues);
            if (maPhieuMoi == -1) {
                return "Lỗi khi tạo phiếu mượn.";
            }

            // 4. Chèn ChiTietPhieuMuon (UNIQUE(MaPhieuMuon, MaSach))
            for (Map.Entry<Integer, Integer> entry : mapSachSoLuong.entrySet()) {
                ContentValues ctValues = new ContentValues();
                ctValues.put(MyDatabase.COL_MA_PHIEU_MUON, (int) maPhieuMoi);
                ctValues.put(MyDatabase.COL_MA_SACH, entry.getKey());
                ctValues.put(MyDatabase.COL_SO_LUONG_MUON, entry.getValue());
                long ctId = db.insert(MyDatabase.TABLE_CHI_TIET_PHIEU_MUON, null, ctValues);
                if (ctId == -1) {
                    return "Lỗi khi lưu chi tiết phiếu mượn.";
                }
            }

            db.setTransactionSuccessful();
            return "OK";
        } catch (Exception e) {
            return "Lỗi hệ thống: " + e.getMessage();
        } finally {
            if (cursorUser != null) cursorUser.close();
            if (cursorSach != null) cursorSach.close();
            db.endTransaction();
        }
    }

    /**
     * TC09 & TC10: Admin Duyệt phiếu bằng SQLite Transaction.
     * - Kiểm tra TrangThai = 'CHO_DUYET'.
     * - Kiểm tra HanTra >= ngayHomNay (thỏa mãn CHECK của MyDatabase).
     * - Kiểm tra lại SoLuongCon >= SoLuongMuon cho từng đầu sách; nếu thiếu -> Rollback.
     * - Trừ Sach.SoLuongCon -= SoLuongMuon.
     * - Cập nhật PhieuMuon: TrangThai = 'DANG_MUON', NgayMuon = hôm nay.
     */
    public String duyetPhieuMuon(int maPhieuMuon) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursorPM = null;
        Cursor cursorCT = null;

        String ngayHomNay = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        db.beginTransaction();
        try {
            cursorPM = db.rawQuery(
                    "SELECT " + MyDatabase.COL_TRANG_THAI + ", " + MyDatabase.COL_HAN_TRA
                            + " FROM " + MyDatabase.TABLE_PHIEU_MUON
                            + " WHERE " + MyDatabase.COL_MA_PHIEU_MUON + " = ?",
                    new String[]{String.valueOf(maPhieuMuon)}
            );
            if (cursorPM == null || !cursorPM.moveToFirst()) {
                return "Không tìm thấy phiếu mượn #" + maPhieuMuon;
            }
            String trangThaiHienTai = cursorPM.getString(0);
            String hanTra = cursorPM.getString(1);

            if (!"CHO_DUYET".equals(trangThaiHienTai)) {
                return "Phiếu này không còn ở trạng thái Chờ duyệt.";
            }
            if (hanTra != null && hanTra.compareTo(ngayHomNay) < 0) {
                return "Hạn trả (" + hanTra + ") đã nhỏ hơn ngày duyệt hôm nay (" + ngayHomNay + "). Vui lòng từ chối phiếu này.";
            }

            String sqlCT = "SELECT ct." + MyDatabase.COL_MA_SACH + ", "
                    + "ct." + MyDatabase.COL_SO_LUONG_MUON + ", "
                    + "s." + MyDatabase.COL_TEN_SACH + ", "
                    + "s." + MyDatabase.COL_SO_LUONG_CON + " "
                    + "FROM " + MyDatabase.TABLE_CHI_TIET_PHIEU_MUON + " ct "
                    + "INNER JOIN " + MyDatabase.TABLE_SACH + " s "
                    + "ON ct." + MyDatabase.COL_MA_SACH + " = s." + MyDatabase.COL_MA_SACH + " "
                    + "WHERE ct." + MyDatabase.COL_MA_PHIEU_MUON + " = ?";

            cursorCT = db.rawQuery(sqlCT, new String[]{String.valueOf(maPhieuMuon)});
            if (cursorCT == null || !cursorCT.moveToFirst()) {
                return "Phiếu mượn không có đầu sách nào.";
            }

            List<int[]> danhSachTruKho = new ArrayList<>();
            do {
                int maSach = cursorCT.getInt(0);
                int slMuon = cursorCT.getInt(1);
                String tenSach = cursorCT.getString(2);
                int slCon = cursorCT.getInt(3);

                if (slCon < slMuon) {
                    // Không gọi setTransactionSuccessful -> tự động Rollback
                    return "Không thể duyệt! Sách \"" + tenSach + "\" chỉ còn " + slCon
                            + " quyển (yêu cầu mượn " + slMuon + ").";
                }
                danhSachTruKho.add(new int[]{maSach, slCon - slMuon});
            } while (cursorCT.moveToNext());

            // Trừ tồn kho cho từng sách
            for (int[] item : danhSachTruKho) {
                ContentValues sachValues = new ContentValues();
                sachValues.put(MyDatabase.COL_SO_LUONG_CON, item[1]);
                int updated = db.update(
                        MyDatabase.TABLE_SACH,
                        sachValues,
                        MyDatabase.COL_MA_SACH + " = ?",
                        new String[]{String.valueOf(item[0])}
                );
                if (updated <= 0) {
                    return "Lỗi khi cập nhật tồn kho sách.";
                }
            }

            // Đổi trạng thái phiếu sang DANG_MUON & ghi NgayMuon
            ContentValues pmValues = new ContentValues();
            pmValues.put(MyDatabase.COL_TRANG_THAI, "DANG_MUON");
            pmValues.put(MyDatabase.COL_NGAY_MUON, ngayHomNay);
            int updatedPM = db.update(
                    MyDatabase.TABLE_PHIEU_MUON,
                    pmValues,
                    MyDatabase.COL_MA_PHIEU_MUON + " = ?",
                    new String[]{String.valueOf(maPhieuMuon)}
            );
            if (updatedPM <= 0) {
                return "Lỗi khi cập nhật trạng thái phiếu mượn.";
            }

            db.setTransactionSuccessful();
            return "OK";
        } catch (Exception e) {
            return "Lỗi giao dịch duyệt phiếu: " + e.getMessage();
        } finally {
            if (cursorPM != null) cursorPM.close();
            if (cursorCT != null) cursorCT.close();
            db.endTransaction();
        }
    }

    /**
     * TC11: Admin Từ chối phiếu -> đổi sang TU_CHOI, lưu GhiChu, KHÔNG trừ kho.
     */
    public boolean tuChoiPhieuMuon(int maPhieuMuon, String lyDo) {
        ContentValues values = new ContentValues();
        values.put(MyDatabase.COL_TRANG_THAI, "TU_CHOI");
        values.put(MyDatabase.COL_GHI_CHU, lyDo != null ? lyDo.trim() : "Không đạt điều kiện mượn");

        int rows = dbHelper.Update(
                MyDatabase.TABLE_PHIEU_MUON,
                values,
                MyDatabase.COL_MA_PHIEU_MUON + " = ? AND " + MyDatabase.COL_TRANG_THAI + " = 'CHO_DUYET'",
                new String[]{String.valueOf(maPhieuMuon)}
        );
        return rows > 0;
    }

    // Lấy danh sách phiếu theo trạng thái (Admin)
    public List<PhieuMuonRow> getByTrangThai(String trangThai) {
        List<PhieuMuonRow> list = new ArrayList<>();
        Cursor cursor = null;
        try {
            String baseSelect = "SELECT " + MyDatabase.COL_MA_PHIEU_MUON + ", "
                    + MyDatabase.COL_MA_NGUOI_DUNG + ", "
                    + MyDatabase.COL_NGAY_YEU_CAU + ", "
                    + MyDatabase.COL_NGAY_MUON + ", "
                    + MyDatabase.COL_HAN_TRA + ", "
                    + MyDatabase.COL_TRANG_THAI + ", "
                    + MyDatabase.COL_GHI_CHU
                    + " FROM " + MyDatabase.TABLE_PHIEU_MUON;

            if (trangThai == null || trangThai.isEmpty() || "ALL".equals(trangThai)) {
                cursor = dbHelper.SelectData(baseSelect + " ORDER BY " + MyDatabase.COL_MA_PHIEU_MUON + " DESC");
            } else {
                cursor = dbHelper.SelectData(
                        baseSelect + " WHERE " + MyDatabase.COL_TRANG_THAI + " = ? ORDER BY "
                                + MyDatabase.COL_MA_PHIEU_MUON + " DESC",
                        trangThai
                );
            }
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(readPhieuMuonRow(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    // Lấy danh sách phiếu của 1 độc giả theo trạng thái
    public List<PhieuMuonRow> getByNguoiDung(int maNguoiDung, String trangThai) {
        List<PhieuMuonRow> list = new ArrayList<>();
        Cursor cursor = null;
        try {
            String baseSelect = "SELECT " + MyDatabase.COL_MA_PHIEU_MUON + ", "
                    + MyDatabase.COL_MA_NGUOI_DUNG + ", "
                    + MyDatabase.COL_NGAY_YEU_CAU + ", "
                    + MyDatabase.COL_NGAY_MUON + ", "
                    + MyDatabase.COL_HAN_TRA + ", "
                    + MyDatabase.COL_TRANG_THAI + ", "
                    + MyDatabase.COL_GHI_CHU
                    + " FROM " + MyDatabase.TABLE_PHIEU_MUON;

            if (trangThai == null || trangThai.isEmpty() || "ALL".equals(trangThai)) {
                cursor = dbHelper.SelectData(
                        baseSelect + " WHERE " + MyDatabase.COL_MA_NGUOI_DUNG + " = ? ORDER BY "
                                + MyDatabase.COL_MA_PHIEU_MUON + " DESC",
                        String.valueOf(maNguoiDung)
                );
            } else {
                cursor = dbHelper.SelectData(
                        baseSelect + " WHERE " + MyDatabase.COL_MA_NGUOI_DUNG + " = ? AND "
                                + MyDatabase.COL_TRANG_THAI + " = ? ORDER BY "
                                + MyDatabase.COL_MA_PHIEU_MUON + " DESC",
                        String.valueOf(maNguoiDung), trangThai
                );
            }
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(readPhieuMuonRow(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    public String getTenNguoiDung(int maNguoiDung) {
        Cursor cursor = null;
        try {
            cursor = dbHelper.SelectData(
                    "SELECT " + MyDatabase.COL_HO_TEN + " FROM " + MyDatabase.TABLE_NGUOI_DUNG
                            + " WHERE " + MyDatabase.COL_MA_NGUOI_DUNG + " = ?",
                    String.valueOf(maNguoiDung)
            );
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return "Độc giả #" + maNguoiDung;
    }

    public int countByTrangThai(String trangThai) {
        Cursor cursor = null;
        try {
            cursor = dbHelper.SelectData(
                    "SELECT COUNT(*) FROM " + MyDatabase.TABLE_PHIEU_MUON
                            + " WHERE " + MyDatabase.COL_TRANG_THAI + " = ?",
                    trangThai
            );
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return 0;
    }

    public List<SachChonRow> getSachCoTheMuon() {
        List<SachChonRow> list = new ArrayList<>();
        Cursor cursor = null;
        try {
            String sql = "SELECT " + MyDatabase.COL_MA_SACH + ", "
                    + MyDatabase.COL_TEN_SACH + ", "
                    + MyDatabase.COL_TAC_GIA + ", "
                    + MyDatabase.COL_NHA_XUAT_BAN + ", "
                    + MyDatabase.COL_SO_LUONG + ", "
                    + MyDatabase.COL_SO_LUONG_CON
                    + " FROM " + MyDatabase.TABLE_SACH
                    + " ORDER BY " + MyDatabase.COL_SO_LUONG_CON + " DESC, "
                    + MyDatabase.COL_TEN_SACH + " ASC";

            cursor = dbHelper.SelectData(sql);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(new SachChonRow(
                            cursor.getInt(0),
                            cursor.getString(1),
                            cursor.getString(2),
                            cursor.getString(3),
                            cursor.getInt(4),
                            cursor.getInt(5)
                    ));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    private PhieuMuonRow readPhieuMuonRow(Cursor c) {
        return new PhieuMuonRow(
                c.getInt(0),
                c.getInt(1),
                c.getString(2),
                c.getString(3),
                c.getString(4),
                c.getString(5),
                c.getString(6)
        );
    }
}

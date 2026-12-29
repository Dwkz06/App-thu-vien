package com.example.quanlythuvien.utils;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Lop tien ich xuat va doc lai file bao cao thong ke trong bo nho trong (Internal Storage).
 */
public class ReportFileHelper {

    public static final String REPORT_FILE_NAME = "bao_cao_thuvien.txt";

    private ReportFileHelper() {
        // Ngan khoi tao doi tuong vi toan bo ham deu la static.
    }

    /**
     * Ghep noi dung bao cao thong ke thanh chuoi van ban tieng Viet de ghi ra file.
     */
    public static String buildReportContent(int tongDauSach,
                                            int phieuDangMuon,
                                            int phieuQuaHan,
                                            int docGiaHoatDong,
                                            List<String> topSachMuon) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        String thoiGianXuat = sdf.format(new Date());

        StringBuilder sb = new StringBuilder();
        sb.append("===== BÁO CÁO THỐNG KÊ THƯ VIỆN =====\n");
        sb.append("Thời gian xuất: ").append(thoiGianXuat).append("\n\n");

        sb.append("--- CHỈ SỐ TỔNG QUAN ---\n");
        sb.append("- Tổng đầu sách: ").append(tongDauSach).append("\n");
        sb.append("- Phiếu đang mượn: ").append(phieuDangMuon).append("\n");
        sb.append("- Phiếu quá hạn: ").append(phieuQuaHan).append("\n");
        sb.append("- Độc giả hoạt động: ").append(docGiaHoatDong).append("\n\n");

        sb.append("--- TOP 5 SÁCH MƯỢN NHIỀU NHẤT ---\n");
        if (topSachMuon == null || topSachMuon.isEmpty()) {
            sb.append("(Chưa có dữ liệu mượn sách)\n");
        } else {
            for (int i = 0; i < topSachMuon.size(); i++) {
                sb.append(i + 1).append(". ").append(topSachMuon.get(i)).append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * Ghi noi dung bao cao vao file bao_cao_thuvien.txt bang Internal Storage (MODE_PRIVATE).
     */
    public static boolean writeReport(Context context, String content) {
        if (context == null || content == null) {
            return false;
        }
        try (FileOutputStream fos = context.openFileOutput(REPORT_FILE_NAME, Context.MODE_PRIVATE)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            fos.flush();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Doc lai noi dung file bao_cao_thuvien.txt. Tra ve null neu chua co file hoac doc loi.
     */
    public static String readReport(Context context) {
        if (context == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        try (FileInputStream fis = context.openFileInput(REPORT_FILE_NAME);
             InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
             BufferedReader reader = new BufferedReader(isr)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() > 0) {
                    sb.append("\n");
                }
                sb.append(line);
            }
            return sb.toString();
        } catch (FileNotFoundException e) {
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Kiem tra file bao_cao_thuvien.txt da duoc xuat truoc do hay chua.
     */
    public static boolean hasReportFile(Context context) {
        if (context == null) {
            return false;
        }
        File file = context.getFileStreamPath(REPORT_FILE_NAME);
        return file != null && file.exists();
    }
}

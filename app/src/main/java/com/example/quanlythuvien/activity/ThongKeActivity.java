package com.example.quanlythuvien.activity;

import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.dao.NguoiDungDAO;
import com.example.quanlythuvien.dao.PhieuMuonDAO;
import com.example.quanlythuvien.dao.SachDAO;
import com.example.quanlythuvien.model.NguoiDung;
import com.example.quanlythuvien.model.PhieuMuon;
import com.example.quanlythuvien.model.Sach;
import com.example.quanlythuvien.utils.ReportFileHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Man hinh Thong ke & Xuat bao cao cua Goi 5.
 * Doc du lieu truc tiep tu cac DAO cua Goi 1 va luu/doc bao cao bang Internal Storage.
 */
public class ThongKeActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvTongDauSach;
    private TextView tvDangMuon;
    private TextView tvQuaHan;
    private TextView tvDocGiaHoatDong;
    private LinearLayout llTopSach;

    private Button btnBack;
    private Button btnXuatBaoCao;
    private Button btnDocBaoCao;

    private SachDAO sachDAO;
    private PhieuMuonDAO phieuMuonDAO;
    private NguoiDungDAO nguoiDungDAO;

    private int tongDauSach = 0;
    private int phieuDangMuon = 0;
    private int phieuQuaHan = 0;
    private int docGiaHoatDong = 0;
    private List<String> dsTopSach = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thong_ke);

        // Xu ly khoang trong thanh trang thai/dieu huong de Header khong bi che mat chu.
        View rootView = findViewById(R.id.main_thong_ke);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            }
        });

        anhXaView();

        sachDAO = new SachDAO(this);
        phieuMuonDAO = new PhieuMuonDAO(this);
        nguoiDungDAO = new NguoiDungDAO(this);

        btnBack.setOnClickListener(this);
        btnXuatBaoCao.setOnClickListener(this);
        btnDocBaoCao.setOnClickListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Nap lai so lieu moi nhat moi khi nguoi dung mo hoac quay lai man hinh nay.
        loadThongKe();
    }

    private void anhXaView() {
        tvTongDauSach = findViewById(R.id.tv_tong_dau_sach);
        tvDangMuon = findViewById(R.id.tv_dang_muon);
        tvQuaHan = findViewById(R.id.tv_qua_han);
        tvDocGiaHoatDong = findViewById(R.id.tv_doc_gia_hoat_dong);
        llTopSach = findViewById(R.id.ll_top_sach);

        btnBack = findViewById(R.id.btn_back_thong_ke);
        btnXuatBaoCao = findViewById(R.id.btn_xuat_bao_cao);
        btnDocBaoCao = findViewById(R.id.btn_doc_bao_cao);
    }

    private void loadThongKe() {
        // 1. Cap nhat cac phieu DANG_MUON da qua han truoc khi dem KPI.
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String todayIso = sdf.format(new Date());
        phieuMuonDAO.markOverdue(todayIso);

        // 2. Tong dau sach.
        // TODO: Co the toi uu bang ham SachDAO.countAll() neu Goi 1 bo sung sau.
        List<Sach> allBooks = sachDAO.getAll();
        tongDauSach = (allBooks != null) ? allBooks.size() : 0;

        // 3. Phieu dang muon va phieu qua han.
        // TODO: Co the toi uu bang ham PhieuMuonDAO.countByTrangThai(String) neu Goi 1 bo sung sau.
        List<PhieuMuon> listDangMuon = phieuMuonDAO.getByTrangThai("DANG_MUON");
        phieuDangMuon = (listDangMuon != null) ? listDangMuon.size() : 0;

        List<PhieuMuon> listQuaHan = phieuMuonDAO.getByTrangThai("QUA_HAN");
        phieuQuaHan = (listQuaHan != null) ? listQuaHan.size() : 0;

        // 4. Doc gia dang hoat dong (loc an toan chong null).
        List<NguoiDung> allUsers = nguoiDungDAO.getAll();
        int countDocGia = 0;
        if (allUsers != null) {
            for (int i = 0; i < allUsers.size(); i++) {
                NguoiDung user = allUsers.get(i);
                if (user != null
                        && "DOC_GIA".equalsIgnoreCase(user.getVaiTro())
                        && user.getTrangThai() == 1) {
                    countDocGia++;
                }
            }
        }
        docGiaHoatDong = countDocGia;

        // 5. Top 5 sach muon nhieu nhat.
        List<String> topBooks = phieuMuonDAO.getTopBorrowedBooks(5);
        dsTopSach = (topBooks != null) ? topBooks : new ArrayList<String>();

        // 6. Cap nhat giao dien.
        tvTongDauSach.setText(String.valueOf(tongDauSach));
        tvDangMuon.setText(String.valueOf(phieuDangMuon));
        tvQuaHan.setText(String.valueOf(phieuQuaHan));
        tvDocGiaHoatDong.setText(String.valueOf(docGiaHoatDong));

        hienThiTopSach(dsTopSach);
    }

    private void hienThiTopSach(List<String> topList) {
        llTopSach.removeAllViews();

        if (topList == null || topList.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText(R.string.goi5_top_sach_rong);
            tvEmpty.setTextColor(ContextCompat.getColor(this, R.color.goi5_text_secondary));
            tvEmpty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            llTopSach.addView(tvEmpty);
            return;
        }

        // Tim so luot lon nhat de tinh ty le cho ProgressBar ngang.
        int maxLuot = 0;
        for (int i = 0; i < topList.size(); i++) {
            int luot = tachSoLuotMuon(topList.get(i));
            if (luot > maxLuot) {
                maxLuot = luot;
            }
        }

        int textPrimary = ContextCompat.getColor(this, R.color.goi5_text_primary);
        int navyColor = ContextCompat.getColor(this, R.color.goi5_primary_navy);
        int orangeColor = ContextCompat.getColor(this, R.color.goi5_accent_orange);
        int dividerColor = ContextCompat.getColor(this, R.color.goi5_divider_light);

        for (int i = 0; i < topList.size(); i++) {
            String item = topList.get(i);
            if (item == null) {
                item = "";
            }

            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            rowLayout.setLayoutParams(rowParams);
            rowLayout.setPadding(0, dpToPx(8), 0, dpToPx(8));

            TextView tvBook = new TextView(this);
            tvBook.setText((i + 1) + ". " + item);
            tvBook.setTextColor(textPrimary);
            tvBook.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            if (i == 0) {
                tvBook.setTypeface(null, Typeface.BOLD);
            }
            rowLayout.addView(tvBook);

            int soLuot = tachSoLuotMuon(item);
            if (soLuot >= 0 && maxLuot > 0) {
                ProgressBar progressBar = new ProgressBar(
                        this, null, android.R.attr.progressBarStyleHorizontal);
                LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dpToPx(8)
                );
                pbParams.topMargin = dpToPx(6);
                progressBar.setLayoutParams(pbParams);
                progressBar.setMax(maxLuot);
                progressBar.setProgress(soLuot);
                int barColor = (i == 0) ? orangeColor : navyColor;
                progressBar.setProgressTintList(ColorStateList.valueOf(barColor));
                rowLayout.addView(progressBar);
            }

            llTopSach.addView(rowLayout);

            // Them duong ke ngan giua cac dong (bo qua dong cuoi).
            if (i < topList.size() - 1) {
                View divider = new View(this);
                LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dpToPx(1)
                );
                divider.setLayoutParams(divParams);
                divider.setBackgroundColor(dividerColor);
                llTopSach.addView(divider);
            }
        }
    }

    /**
     * Tach so luot muon tu chuoi dang "Ten sach (X luot)".
     * Neu chuoi sai dinh dang thi tra ve -1 de khong bao gio gay crash.
     */
    private int tachSoLuotMuon(String item) {
        if (item == null) {
            return -1;
        }
        int openIdx = item.lastIndexOf('(');
        int closeIdx = item.lastIndexOf(')');
        if (openIdx < 0 || closeIdx <= openIdx) {
            return -1;
        }
        String inside = item.substring(openIdx + 1, closeIdx).trim();
        if (inside.isEmpty()) {
            return -1;
        }
        String[] parts = inside.split("\\s+");
        if (parts.length == 0) {
            return -1;
        }
        try {
            return Integer.parseInt(parts[0]);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_back_thong_ke) {
            finish();
        } else if (id == R.id.btn_xuat_bao_cao) {
            xuatBaoCao();
        } else if (id == R.id.btn_doc_bao_cao) {
            docLaiBaoCao();
        }
    }

    private void xuatBaoCao() {
        String noiDung = ReportFileHelper.buildReportContent(
                tongDauSach, phieuDangMuon, phieuQuaHan, docGiaHoatDong, dsTopSach);
        boolean thanhCong = ReportFileHelper.writeReport(this, noiDung);
        if (thanhCong) {
            Toast.makeText(this, R.string.goi5_toast_xuat_thanh_cong, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.goi5_toast_xuat_that_bai, Toast.LENGTH_SHORT).show();
        }
    }

    private void docLaiBaoCao() {
        String noiDung = ReportFileHelper.readReport(this);
        if (noiDung == null) {
            Toast.makeText(this, R.string.goi5_toast_chua_co_bao_cao, Toast.LENGTH_SHORT).show();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.goi5_dialog_bao_cao_title);
        builder.setMessage(noiDung);
        builder.setPositiveButton(R.string.goi5_btn_dong, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private int dpToPx(int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics()));
    }
}
